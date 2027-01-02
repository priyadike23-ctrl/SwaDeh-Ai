import express from 'express';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { GoogleGenAI } from '@google/genai';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT || 3000);
const isProd = process.env.NODE_ENV === 'production';

function getAiClient(): GoogleGenAI | null {
  const apiKey = process.env.GEMINI_API_KEY?.trim();
  if (!apiKey) return null;
  return new GoogleGenAI({
    apiKey,
    httpOptions: { headers: { 'User-Agent': 'aistudio-build' } },
  });
}

const VALID_ORGANS = new Set([
  'brain',
  'thyroid',
  'heart',
  'lungs',
  'liver',
  'stomach',
  'pancreas',
  'kidneys',
  'intestines',
  'bladder',
]);

function langInstruction(lang: string): string {
  if (lang === 'HI') {
    return 'Write EVERY user-facing word, sentence, bullet, precaution, glossary meaning, follow-up question, and disclaimer in natural everyday Hindi (Devanagari). Only ASCII IDs (relatedOrgans, sourceId) stay in English.';
  }
  if (lang === 'MR') {
    return 'Write EVERY user-facing word, sentence, bullet, precaution, glossary meaning, follow-up question, and disclaimer in natural everyday Marathi (Devanagari). Only ASCII IDs (relatedOrgans, sourceId) stay in English.';
  }
  return 'Write EVERY user-facing word in warm, plain, everyday English (India).';
}

function depthInstruction(depth: string): string {
  if (depth === 'DETAILED') {
    return 'DETAILED depth: keep plainSummary short and clear, and include helpful body-function context inside learnMoreText.';
  }
  if (depth === 'LEARNING') {
    return 'LEARNING depth: keep plainSummary easy first, then fill learnMoreText with deeper human anatomy and physiology suitable for learners while explaining medical terms simply.';
  }
  return 'BASIC depth: 2-3 short friendly sentences in plainSummary, 2-3 short bullet possibleExplanations, and leave learnMoreText empty.';
}

function parseDataUrlImage(dataUrl: unknown): { mime_type: string; data: string } | null {
  if (typeof dataUrl !== 'string' || !dataUrl.startsWith('data:image/')) return null;
  const commaIdx = dataUrl.indexOf(',');
  if (commaIdx === -1) return null;
  const header = dataUrl.slice(5, commaIdx); // e.g. image/jpeg;base64
  const mime = header.split(';')[0]?.trim() || 'image/jpeg';
  const base64 = dataUrl.slice(commaIdx + 1).trim();
  if (!base64 || base64.length > 10_000_000) return null;
  return { mime_type: mime, data: base64 };
}

function sanitizeJsonString(raw: string): string {
  const trimmed = raw.trim();
  if (trimmed.startsWith('```')) {
    return trimmed.replace(/^```(?:json)?\s*/i, '').replace(/\s*```$/, '').trim();
  }
  return trimmed;
}

async function runInteractionWithFallback(
  ai: GoogleGenAI,
  params: {
    input: string | Array<{ type: 'text'; text: string } | { type: 'image'; mime_type: string; data: string }>;
    system_instruction: string;
    schema?: Record<string, unknown>;
  }
): Promise<string> {
  const models = [
    { name: 'gemini-helium', thinking_level: 'low' as const },
    { name: 'gemini-3.5-flash-lite', thinking_level: 'minimal' as const },
  ];

  let lastErr: unknown = null;
  for (const m of models) {
    try {
      const interaction = await ai.interactions.create({
        model: m.name,
        input: params.input,
        system_instruction: params.system_instruction,
        generation_config: { thinking_level: m.thinking_level },
        store: false,
        response_format: params.schema
          ? {
              type: 'text',
              mime_type: 'application/json',
              schema: params.schema,
            }
          : undefined,
      });
      const out = interaction.output_text?.trim();
      if (out) return out;
      throw new Error('Model returned empty response.');
    } catch (err) {
      lastErr = err;
      const msg = err instanceof Error ? err.message.toLowerCase() : '';
      const isAuthError = msg.includes('401') || msg.includes('403') || msg.includes('api_key_invalid') || msg.includes('permission_denied');
      if (isAuthError) break;
    }
  }
  throw lastErr instanceof Error ? lastErr : new Error('Gemini request failed.');
}

function formatErrorStatus(err: unknown): { status: number; message: string } {
  const raw = err instanceof Error ? err.message : 'Unable to reach AI service.';
  const lower = raw.toLowerCase();
  if (lower.includes('429') || lower.includes('resource_exhausted') || lower.includes('quota')) {
    return { status: 429, message: 'AI quota reached. Please try again shortly.' };
  }
  if (lower.includes('403') || lower.includes('api_key_invalid') || lower.includes('permission_denied')) {
    return { status: 403, message: 'Gemini API key is invalid or unauthorized. Please check Settings > Secrets.' };
  }
  return { status: 502, message: 'AI service is temporarily unavailable. Please try again.' };
}

async function startServer() {
  const app = express();
  app.use(express.json({ limit: '12mb' }));

  app.post('/api/ai/health-guide', async (req, res) => {
    const ai = getAiClient();
    if (!ai) {
      res.status(503).json({
        error: 'Server Gemini API key is not configured. Check Settings > Secrets.',
        code: 'MISSING_API_KEY',
      });
      return;
    }

    const question = typeof req.body?.question === 'string' ? req.body.question.trim() : '';
    const lang = typeof req.body?.lang === 'string' ? req.body.lang : 'EN';
    const depth = typeof req.body?.depth === 'string' ? req.body.depth : 'BASIC';
    const contextBlock = typeof req.body?.contextBlock === 'string' ? req.body.contextBlock : '';
    const referenceFacts = Array.isArray(req.body?.referenceFacts) ? req.body.referenceFacts : [];

    if (!question || question.length > 2000) {
      res.status(400).json({ error: 'Please enter a valid health question.' });
      return;
    }

    const sysInstruction = `You are SwaDeh AI, a warm, patient health educator for ordinary Indian families and older adults.
${langInstruction(lang)}
${depthInstruction(depth)}
STRICT RULES:
- Never diagnose diseases, prescribe medicine, or give dosages.
- Never put [SRC-...] IDs or raw Markdown (** or ##) inside any text field.
- Immediately explain any medical term used inside glossaryTerms.
- Always explain clearly when to see a doctor, and mention India emergency numbers 112 / 108 for serious warning signs.
- Keep relatedOrgans strictly from: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder.`;

    const factsText = referenceFacts
      .slice(0, 6)
      .map((f: { organization?: string; verifiedSummary?: string }) => `- ${f?.organization || 'Guide'}: ${f?.verifiedSummary || ''}`)
      .join('\n');

    const userPrompt = `INTERNAL REFERENCE FACTS:\n${factsText || 'General evidence-based public health guidance.'}\n${
      contextBlock ? `\nUSER-AUTHORIZED CONTEXT:\n${contextBlock}\n` : ''
    }\nUSER QUESTION:\n${question}`;

    const schema = {
      type: 'object',
      properties: {
        plainSummary: { type: 'string', description: 'Main answer in 2-3 simple friendly sentences.' },
        possibleExplanations: {
          type: 'array',
          items: {
            type: 'object',
            properties: {
              title: { type: 'string' },
              explanation: { type: 'string' },
            },
            required: ['title', 'explanation'],
          },
        },
        selfCareSteps: { type: 'array', items: { type: 'string' } },
        whenToSeeDoctor: { type: 'string' },
        warningSigns: { type: 'array', items: { type: 'string' } },
        glossaryTerms: {
          type: 'array',
          items: {
            type: 'object',
            properties: {
              term: { type: 'string' },
              meaning: { type: 'string' },
            },
            required: ['term', 'meaning'],
          },
        },
        learnMoreText: { type: 'string' },
        doctorQuestions: { type: 'array', items: { type: 'string' } },
        followUpSuggestions: { type: 'array', items: { type: 'string' } },
        relatedOrgans: { type: 'array', items: { type: 'string' } },
        safetyBannerNote: { type: 'string' },
      },
      required: [
        'plainSummary',
        'possibleExplanations',
        'selfCareSteps',
        'whenToSeeDoctor',
        'warningSigns',
        'glossaryTerms',
        'learnMoreText',
        'doctorQuestions',
        'followUpSuggestions',
        'relatedOrgans',
        'safetyBannerNote',
      ],
    };

    try {
      const raw = await runInteractionWithFallback(ai, {
        input: userPrompt,
        system_instruction: sysInstruction,
        schema,
      });
      const parsed = JSON.parse(sanitizeJsonString(raw));
      if (Array.isArray(parsed.relatedOrgans)) {
        parsed.relatedOrgans = parsed.relatedOrgans
          .map((o: unknown) => String(o).toLowerCase())
          .filter((o: string) => VALID_ORGANS.has(o))
          .slice(0, 3);
      }
      res.json(parsed);
    } catch (err) {
      const { status, message } = formatErrorStatus(err);
      res.status(status).json({ error: message });
    }
  });

  app.post('/api/ai/medicine', async (req, res) => {
    const ai = getAiClient();
    if (!ai) {
      res.status(503).json({
        error: 'Server Gemini API key is not configured. Check Settings > Secrets.',
        code: 'MISSING_API_KEY',
      });
      return;
    }

    const query = typeof req.body?.query === 'string' ? req.body.query.trim() : '';
    const scannedCode = typeof req.body?.scannedCode === 'string' ? req.body.scannedCode.trim() : '';
    const lang = typeof req.body?.lang === 'string' ? req.body.lang : 'EN';
    const imageBlock = parseDataUrlImage(req.body?.imageDataUrl);

    if (!query && !scannedCode && !imageBlock) {
      res.status(400).json({ error: 'Provide a medicine name, QR/barcode, or pack photo.' });
      return;
    }

    const sysInstruction = `You are SwaDeh AI's educational Medicine & QR Awareness Assistant.
${langInstruction(lang)}
STRICT SAFETY RULES:
- ONLY provide general educational medicine information (uses, how it works, general label timing, expected results, side effects, precautions, warning signs, pharmacist questions).
- NEVER write a personal prescription, NEVER dictate a patient-specific mg dosage schedule, NEVER advise stopping prescribed treatment.
- If a photo or QR code is blurry or ambiguous, clearly ask the user to verify the printed strip with a pharmacist.
- Always mention India emergency numbers 112 / 108 for serious allergic reactions or warning signs.
- Keep relatedOrgans strictly from: brain, thyroid, heart, lungs, liver, stomach, pancreas, kidneys, intestines, bladder.`;

    const promptText = `Identify and explain this medicine in simple everyday words.\nMedicine text: ${query || 'none'}\nQR/Barcode: ${scannedCode || 'none'}${
      imageBlock ? '\nAn image of the medicine strip, box, label, or QR code is attached.' : ''
    }`;

    const inputBlocks: Array<{ type: 'text'; text: string } | { type: 'image'; mime_type: string; data: string }> = [];
    if (imageBlock) inputBlocks.push({ type: 'image', ...imageBlock });
    inputBlocks.push({ type: 'text', text: promptText });

    const schema = {
      type: 'object',
      properties: {
        medicineName: { type: 'string' },
        activeIngredient: { type: 'string' },
        category: { type: 'string' },
        usesAndSymptoms: { type: 'array', items: { type: 'string' } },
        howItWorks: { type: 'string' },
        whenToTake: { type: 'array', items: { type: 'string' } },
        expectedResults: { type: 'string' },
        sideEffects: { type: 'array', items: { type: 'string' } },
        precautionsAndAvoid: { type: 'array', items: { type: 'string' } },
        warningSigns: { type: 'array', items: { type: 'string' } },
        pharmacistQuestions: { type: 'array', items: { type: 'string' } },
        relatedOrgans: { type: 'array', items: { type: 'string' } },
        safetyNote: { type: 'string' },
      },
      required: [
        'medicineName',
        'activeIngredient',
        'category',
        'usesAndSymptoms',
        'howItWorks',
        'whenToTake',
        'expectedResults',
        'sideEffects',
        'precautionsAndAvoid',
        'warningSigns',
        'pharmacistQuestions',
        'relatedOrgans',
        'safetyNote',
      ],
    };

    try {
      const raw = await runInteractionWithFallback(ai, {
        input: imageBlock ? inputBlocks : promptText,
        system_instruction: sysInstruction,
        schema,
      });
      const parsed = JSON.parse(sanitizeJsonString(raw));
      if (Array.isArray(parsed.relatedOrgans)) {
        parsed.relatedOrgans = parsed.relatedOrgans
          .map((o: unknown) => String(o).toLowerCase())
          .filter((o: string) => VALID_ORGANS.has(o))
          .slice(0, 3);
      }
      res.json(parsed);
    } catch (err) {
      const { status, message } = formatErrorStatus(err);
      res.status(status).json({ error: message });
    }
  });

  app.post('/api/ai/meal', async (req, res) => {
    const ai = getAiClient();
    if (!ai) {
      res.status(503).json({
        error: 'Server Gemini API key is not configured. Check Settings > Secrets.',
        code: 'MISSING_API_KEY',
      });
      return;
    }

    const foodText = typeof req.body?.foodText === 'string' ? req.body.foodText.trim() : '';
    const mealType = typeof req.body?.mealType === 'string' ? req.body.mealType.trim() : 'Meal';
    const ageGroup = typeof req.body?.ageGroup === 'string' ? req.body.ageGroup.trim() : 'Adult';
    const dietPreference = typeof req.body?.dietPreference === 'string' ? req.body.dietPreference.trim() : 'Vegetarian';
    const lang = typeof req.body?.lang === 'string' ? req.body.lang : 'EN';
    const imageBlock = parseDataUrlImage(req.body?.imageDataUrl);

    if (!foodText && !imageBlock) {
      res.status(400).json({ error: 'Provide a meal description or meal photo.' });
      return;
    }

    const sysInstruction = `You are SwaDeh AI's practical, affordable Indian Family Food & Nutrition Educator.
${langInstruction(lang)}
STRICT RULES:
- Prioritize commonly available, affordable Indian foods: dal, chana, sprouts, seasonal vegetables, local fruits (banana, guava, papaya), ragi (nachni), milk, curd/chaas, and eggs (ONLY if diet preference allows).
- NEVER recommend expensive imported superfoods, protein powders, or supplements as defaults.
- NEVER diagnose a nutritional deficiency or disease from meal photos or logs. Use cautious wording ("looks light on", "may benefit from variety").
- Give rough approximate estimates only.`;

    const promptText = `Analyze this meal for educational nutrition understanding.\nMeal Type: ${mealType}\nAge Group: ${ageGroup}\nDiet Preference: ${dietPreference}\nFood Described: ${
      foodText || 'See attached photo'
    }`;

    const inputBlocks: Array<{ type: 'text'; text: string } | { type: 'image'; mime_type: string; data: string }> = [];
    if (imageBlock) inputBlocks.push({ type: 'image', ...imageBlock });
    inputBlocks.push({ type: 'text', text: promptText });

    const schema = {
      type: 'object',
      properties: {
        foodSummary: { type: 'string' },
        estimatedCalories: { type: 'integer' },
        estimatedProteinG: { type: 'integer' },
        estimatedCarbsG: { type: 'integer' },
        estimatedFiberG: { type: 'integer' },
        nutrientsContained: { type: 'array', items: { type: 'string' } },
        affordableVarietySuggestions: { type: 'array', items: { type: 'string' } },
        ageNote: { type: 'string' },
        safetyNote: { type: 'string' },
      },
      required: [
        'foodSummary',
        'estimatedCalories',
        'estimatedProteinG',
        'estimatedCarbsG',
        'estimatedFiberG',
        'nutrientsContained',
        'affordableVarietySuggestions',
        'ageNote',
        'safetyNote',
      ],
    };

    try {
      const raw = await runInteractionWithFallback(ai, {
        input: imageBlock ? inputBlocks : promptText,
        system_instruction: sysInstruction,
        schema,
      });
      res.json(JSON.parse(sanitizeJsonString(raw)));
    } catch (err) {
      const { status, message } = formatErrorStatus(err);
      res.status(status).json({ error: message });
    }
  });

  app.post('/api/ai/extract-report', async (req, res) => {
    const ai = getAiClient();
    if (!ai) {
      res.status(503).json({
        error: 'Server Gemini API key is not configured. Check Settings > Secrets.',
        code: 'MISSING_API_KEY',
      });
      return;
    }

    const imageBlock = parseDataUrlImage(req.body?.imageDataUrl);
    if (!imageBlock) {
      res.status(400).json({ error: 'Please attach a valid report image.' });
      return;
    }

    const lang = typeof req.body?.lang === 'string' ? req.body.lang : 'EN';
    const sysInstruction = `You extract visible laboratory test names, values, units, and printed reference ranges from medical report images, then provide a brief plain-language explanation (${langInstruction(lang)}). Do NOT invent values and do NOT diagnose. Append [VERIFY] to any blurry value.`;

    const schema = {
      type: 'object',
      properties: {
        testsText: { type: 'string', description: 'Extracted test values formatted clearly.' },
        aiExplanation: { type: 'string', description: 'Simple non-diagnostic educational overview and reminder to verify printed numbers with a doctor.' },
      },
      required: ['testsText', 'aiExplanation'],
    };

    try {
      const raw = await runInteractionWithFallback(ai, {
        input: [
          { type: 'image', ...imageBlock },
          { type: 'text', text: 'Extract the lab test names, numeric values, units, and reference ranges from this report photo.' },
        ],
        system_instruction: sysInstruction,
        schema,
      });
      res.json(JSON.parse(sanitizeJsonString(raw)));
    } catch (err) {
      const { status, message } = formatErrorStatus(err);
      res.status(status).json({ error: message });
    }
  });

  app.use(
    '/models',
    express.static(path.resolve(__dirname, 'public/models'), {
      maxAge: '7d',
      setHeaders: (res, filePath) => {
        if (filePath.endsWith('.glb')) res.setHeader('Content-Type', 'model/gltf-binary');
        else if (filePath.endsWith('.gltf')) res.setHeader('Content-Type', 'model/gltf+json');
      },
    })
  );

  if (!isProd) {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.resolve(__dirname, 'dist');
    app.use(express.static(distDir));
    app.get('/{*splat}', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`SwaDeh AI server listening on http://0.0.0.0:${PORT}`);
  });
}

startServer();
