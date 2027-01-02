import React, { useMemo, useRef, useState } from 'react';
import {
  Activity,
  AlertTriangle,
  ArrowRight,
  BookOpen,
  Box,
  CheckCircle2,
  ChevronDown,
  ChevronLeft,
  ChevronUp,
  Info,
  Layers,
  Lightbulb,
  MapPin,
  Maximize2,
  Minimize2,
  Pause,
  Phone,
  Play,
  RotateCcw,
  Search,
  SlidersHorizontal,
  Square,
  Stethoscope,
  Volume2,
  ZoomIn,
  ZoomOut,
} from 'lucide-react';
import { ANGLE_HOTSPOTS, BODY_ANGLE_IMAGES, findOrgan } from '../data/anatomyData';
import {
  ANATOMY_ATTRIBUTION,
  DETAIL_CLOSEUPS,
  FOUR_D_ANIMATIONS,
  FULL_ANATOMY_CATALOG,
  LAYER_DEFINITIONS,
  matchSymptomHighlights,
  REGION_DEFINITIONS,
  resolveStructure,
  searchAnatomyCatalog,
  StructureRecord,
  UNMODELED_COVERAGE_NOTES,
} from '../data/anatomyCatalog';
import {
  ASSOCIATED_SYMPTOMS,
  getMedicalLabel,
  PAIN_DURATIONS,
  PAIN_FEELINGS,
  SIMPLE_PAIN_REGIONS,
} from '../data/plainLanguageGuide';
import {
  AnatomyLayer,
  AnatomySex,
  AppLanguage,
  AppState,
  BodyAngle,
  BodyRegionId,
  FourDAnimationId,
  ScreenId,
  VisualStyleMode,
  t,
  tList,
} from '../data/types';
import { assessSafety } from '../services/safetyEngine';
import { Anatomy3DViewer, Anatomy3DViewerHandle } from '../components/Anatomy3DViewer';
import {
  BottomSheet,
  Card,
  DisclaimerBanner,
  EmergencyBanner,
  PrimaryBtn,
  SecondaryBtn,
} from '../components/Ui';

type MainPath = 'body' | 'pain' | 'learn';
type LearnTab = 'motion' | 'atlas';
type AtlasCategory = 'organ' | 'muscle' | 'bone' | 'joint' | 'vessel' | 'nerve' | 'regions';

const ALL_LAYERS: Array<Exclude<AnatomyLayer, 'organs'>> = [
  'skin',
  'muscular',
  'skeletal',
  'nervous',
  'circulatory',
  'respiratory',
  'digestive',
  'urinary',
  'reproductive',
];

const ORGAN_GROUP_LAYERS: Array<Exclude<AnatomyLayer, 'organs'>> = [
  'nervous',
  'circulatory',
  'respiratory',
  'digestive',
  'urinary',
  'reproductive',
];

const ANGLES: BodyAngle[] = ['FRONT', 'RIGHT_SIDE', 'BACK', 'LEFT_SIDE'];

function tr(lang: AppLanguage, en: string, hi: string, mr: string): string {
  return lang === 'HI' ? hi : lang === 'MR' ? mr : en;
}

function painWord(val: number, lang: AppLanguage): string {
  if (val <= 3) return tr(lang, 'Mild', 'हल्का', 'सौम्य');
  if (val <= 6) return tr(lang, 'Moderate', 'मध्यम', 'मध्यम');
  if (val <= 8) return tr(lang, 'Strong', 'तेज़', 'तीव्र');
  return tr(lang, 'Very severe', 'बहुत गंभीर', 'अत्यंत तीव्र');
}

export const AnatomyScreen: React.FC<{
  state: AppState;
  isSpeaking: boolean;
  onSelectOrgan: (id: string) => void;
  onSpeak: (text: string) => void;
  onStopSpeak: () => void;
  onSaveQuickSymptom: (organId: string, cat: string, desc: string, sev: number) => void;
  onNavigate: (screen: ScreenId, organId?: string) => void;
}> = ({
  state,
  isSpeaking,
  onSelectOrgan,
  onSpeak,
  onStopSpeak,
  onSaveQuickSymptom,
  onNavigate,
}) => {
  const { language: lang, symptoms, selectedOrganId } = state;

  // Primary 3-option simple experience
  const [mainPath, setMainPath] = useState<MainPath>('body');
  const [learnTab, setLearnTab] = useState<LearnTab>('motion');

  // 3D state (simple defaults: colorful translucent full body, head to toes)
  const [sex, setSex] = useState<AnatomySex>('female');
  const [visualStyle, setVisualStyle] = useState<VisualStyleMode>('translucent');
  const [angle, setAngle] = useState<BodyAngle>('FRONT');
  const [activeLayers, setActiveLayers] =
    useState<Array<Exclude<AnatomyLayer, 'organs'>>>(ALL_LAYERS);
  const [skinOpacity, setSkinOpacity] = useState(0.75);
  const [muscleOpacity, setMuscleOpacity] = useState(0.42);
  const [isolate, setIsolate] = useState(false);
  const [autoRotate, setAutoRotate] = useState(false);
  const [fullscreen, setFullscreen] = useState(false);
  const [showAdvanced, setShowAdvanced] = useState(false);
  const [showDetailedPart, setShowDetailedPart] = useState(false);

  const [selectedStructureId, setSelectedStructureId] = useState<string>(() =>
    resolveStructure(selectedOrganId || 'heart').id
  );

  // 4D Motion state
  const [activeAnim, setActiveAnim] = useState<FourDAnimationId>('heartbeat');
  const [animPlaying, setAnimPlaying] = useState(!state.reducedMotion);
  const [animSpeed, setAnimSpeed] = useState(1);
  const [showMotionOptions, setShowMotionOptions] = useState(false);

  // Guided Find My Pain wizard (4 gentle steps)
  const [painStep, setPainStep] = useState<1 | 2 | 3 | 4 | 5>(1);
  const [painRegionId, setPainRegionId] = useState<BodyRegionId>('abdomen');
  const [painFeelings, setPainFeelings] = useState<string[]>(['aching']);
  const [painNote, setPainNote] = useState('');
  const [painDuration, setPainDuration] = useState('today');
  const [painIntensity, setPainIntensity] = useState(4);
  const [associatedIds, setAssociatedIds] = useState<string[]>(['none']);
  const [painSaved, setPainSaved] = useState(false);

  // Atlas state (7 clear categories + optional 2D reference plates inside drawer)
  const [atlasCat, setAtlasCat] = useState<AtlasCategory>('organ');
  const [atlasRegion, setAtlasRegion] = useState<BodyRegionId | 'all'>('all');
  const [atlasQuery, setAtlasQuery] = useState('');
  const [expandedAtlasId, setExpandedAtlasId] = useState<string | null>('heart');
  const [detailedAtlasIds, setDetailedAtlasIds] = useState<Record<string, boolean>>({});
  const [showCoverageSheet, setShowCoverageSheet] = useState(false);
  const [showPlatesSheet, setShowPlatesSheet] = useState(false);
  const [showQuickSearch, setShowQuickSearch] = useState(false);
  const [quickSearchQuery, setQuickSearchQuery] = useState('');

  const viewerRef = useRef<Anatomy3DViewerHandle | null>(null);

  const structure = resolveStructure(selectedStructureId);
  const activeAnimMeta = FOUR_D_ANIMATIONS.find((a) => a.id === activeAnim) || FOUR_D_ANIMATIONS[0];
  const painRegion =
    SIMPLE_PAIN_REGIONS.find((r) => r.id === painRegionId) || SIMPLE_PAIN_REGIONS[4];

  const symptomMatch = useMemo(() => matchSymptomHighlights(symptoms), [symptoms]);

  const isFourDActive = mainPath === 'learn' && learnTab === 'motion';

  const speakToggle = (text: string) => {
    if (isSpeaking) onStopSpeak();
    else onSpeak(text);
  };

  const selectStructure = (id: string, focusIn3d = true) => {
    const resolved = resolveStructure(id);
    setSelectedStructureId(resolved.id);
    setShowDetailedPart(false);
    onSelectOrgan(resolved.linkedOrganId);
    if (focusIn3d) {
      setTimeout(() => viewerRef.current?.focusMeshKeys(resolved.meshKeys), 60);
    }
  };

  // Simple 4-chip toggles for ordinary people
  const skinOn = activeLayers.includes('skin') && skinOpacity > 0.05;
  const musclesOn = activeLayers.includes('muscular') && muscleOpacity > 0.05;
  const bonesOn = activeLayers.includes('skeletal');
  const organsOn = ORGAN_GROUP_LAYERS.some((l) => activeLayers.includes(l));

  const toggleSimpleLayer = (group: 'skin' | 'muscles' | 'bones' | 'organs') => {
    setIsolate(false);
    if (group === 'skin') {
      if (skinOn) {
        setActiveLayers((prev) => prev.filter((l) => l !== 'skin'));
      } else {
        setSkinOpacity(Math.max(0.65, skinOpacity));
        setActiveLayers((prev) => (prev.includes('skin') ? prev : [...prev, 'skin']));
      }
    } else if (group === 'muscles') {
      if (musclesOn) {
        setActiveLayers((prev) => prev.filter((l) => l !== 'muscular'));
      } else {
        setMuscleOpacity(Math.max(0.45, muscleOpacity));
        setActiveLayers((prev) => (prev.includes('muscular') ? prev : [...prev, 'muscular']));
      }
    } else if (group === 'bones') {
      setActiveLayers((prev) =>
        prev.includes('skeletal')
          ? prev.filter((l) => l !== 'skeletal')
          : [...prev, 'skeletal']
      );
    } else {
      setActiveLayers((prev) => {
        if (organsOn) return prev.filter((l) => !ORGAN_GROUP_LAYERS.includes(l));
        const next = new Set(prev);
        ORGAN_GROUP_LAYERS.forEach((l) => next.add(l));
        return Array.from(next);
      });
    }
  };

  const toggleAdvancedLayer = (layerId: Exclude<AnatomyLayer, 'organs'>) => {
    setIsolate(false);
    setActiveLayers((prev) =>
      prev.includes(layerId)
        ? prev.length > 1
          ? prev.filter((x) => x !== layerId)
          : prev
        : [...prev, layerId]
    );
  };

  const applyVisualStyle = (style: VisualStyleMode) => {
    setVisualStyle(style);
    setIsolate(false);
    if (style === 'cutaway') {
      setActiveLayers(ALL_LAYERS);
      setSkinOpacity(0.98);
      setMuscleOpacity(0.95);
    } else if (style === 'natural') {
      setActiveLayers(ALL_LAYERS);
      setSkinOpacity(0.96);
      setMuscleOpacity(0.9);
    } else if (style === 'xray') {
      setActiveLayers(['skin', 'skeletal', 'circulatory', 'nervous', 'respiratory', 'digestive', 'urinary']);
      setSkinOpacity(0.65);
    } else {
      setActiveLayers(ALL_LAYERS);
      setSkinOpacity(0.75);
      setMuscleOpacity(0.42);
    }
  };

  const handleSetView = (view: 'front' | 'back' | 'left' | 'right' | 'reset') => {
    if (view === 'front' || view === 'reset') setAngle('FRONT');
    else if (view === 'back') setAngle('BACK');
    else if (view === 'left') setAngle('LEFT_SIDE');
    else if (view === 'right') setAngle('RIGHT_SIDE');
    viewerRef.current?.setView(view);
  };

  const handlePickMotion = (animId: FourDAnimationId) => {
    setActiveAnim(animId);
    setAnimPlaying(!state.reducedMotion);
    setIsolate(false);
    const meta = FOUR_D_ANIMATIONS.find((a) => a.id === animId);
    if (meta) {
      setActiveLayers((prev) => Array.from(new Set([...prev, ...meta.requiredLayers, 'skin'])));
      setSkinOpacity(0.45);
      setTimeout(() => viewerRef.current?.focusRegion(meta.focusRegion), 80);
    }
  };

  const handleInspectIn3D = (item: StructureRecord) => {
    setMainPath('body');
    setIsolate(false);
    setActiveLayers((prev) =>
      prev.includes(item.systemLayer) ? prev : [...prev, item.systemLayer]
    );
    if (item.systemLayer === 'skin') setSkinOpacity(0.85);
    if (item.systemLayer === 'muscular') setMuscleOpacity(0.9);
    selectStructure(item.id, true);
  };

  const startPainCheckFor = (regionId: BodyRegionId) => {
    setPainRegionId(regionId);
    setPainStep(2);
    setPainSaved(false);
    setMainPath('pain');
  };

  // Safety assessment for Find My Pain
  const selectedFeelingLabels = PAIN_FEELINGS.filter((f) => painFeelings.includes(f.id)).map((f) =>
    t(f.label, lang)
  );
  const selectedAssocItems = ASSOCIATED_SYMPTOMS.filter(
    (a) => a.id !== 'none' && associatedIds.includes(a.id)
  );
  const painCombinedText = [
    t(painRegion.label, lang),
    ...selectedFeelingLabels,
    painNote,
    ...selectedAssocItems.map((a) => `${t(a.label, lang)} ${a.redFlagText || ''}`),
  ].join(' ');
  const painSafety = assessSafety(painCombinedText, painIntensity, lang);

  const togglePainFeeling = (id: string) => {
    setPainFeelings((prev) =>
      prev.includes(id) ? (prev.length > 1 ? prev.filter((x) => x !== id) : prev) : [...prev, id]
    );
  };

  const toggleAssociated = (id: string) => {
    if (id === 'none') {
      setAssociatedIds(['none']);
      return;
    }
    setAssociatedIds((prev) => {
      const cleaned = prev.filter((x) => x !== 'none');
      return cleaned.includes(id)
        ? cleaned.filter((x) => x !== id).length > 0
          ? cleaned.filter((x) => x !== id)
          : ['none']
        : [...cleaned, id];
    });
  };

  const handleSavePainLog = () => {
    const durLabel = t(
      PAIN_DURATIONS.find((d) => d.id === painDuration)?.label || PAIN_DURATIONS[0].label,
      lang
    );
    const assocStr =
      selectedAssocItems.length > 0
        ? ` | ${tr(lang, 'Also', 'साथ में', 'सोबत')}: ${selectedAssocItems.map((a) => t(a.label, lang)).join(', ')}`
        : '';
    const desc = `${t(painRegion.label, lang)} — ${selectedFeelingLabels.join(', ')}${painNote.trim() ? `: ${painNote.trim()}` : ''} (${durLabel})${assocStr}`;
    onSaveQuickSymptom(painRegion.organId, t(painRegion.label, lang), desc, painIntensity);
    setPainSaved(true);
  };

  const filteredAtlas = useMemo(() => {
    const base = atlasQuery.trim()
      ? searchAnatomyCatalog(atlasQuery, lang)
      : FULL_ANATOMY_CATALOG;
    return base.filter((item) => {
      if (atlasCat === 'regions') {
        if (atlasRegion !== 'all' && item.region !== atlasRegion) return false;
        return item.category !== 'skin';
      }
      if (item.category !== atlasCat) return false;
      if (atlasRegion !== 'all' && item.region !== atlasRegion) return false;
      return true;
    });
  }, [atlasQuery, atlasCat, atlasRegion, lang]);

  const quickSearchResults = useMemo(
    () => searchAnatomyCatalog(quickSearchQuery, lang).slice(0, 18),
    [quickSearchQuery, lang]
  );

  // Common 3D Canvas block (shared calmly between Understand My Body and Motion)
  const renderViewer = (heightClass: string) => (
    <div
      className={
        fullscreen
          ? 'fixed inset-0 z-50 flex flex-col bg-surface p-3'
          : `relative w-full ${heightClass} overflow-hidden rounded-[22px] border border-outline-variant/60 bg-[#f2f6fb] shadow-sm`
      }
    >
      <Anatomy3DViewer
        ref={viewerRef}
        sex={sex}
        darkTheme={state.darkTheme}
        reducedMotion={state.reducedMotion}
        visualStyle={visualStyle}
        activeLayers={activeLayers}
        skinOpacity={skinOpacity}
        muscleOpacity={muscleOpacity}
        isolateSelected={isolate}
        autoRotate={autoRotate}
        selectedMeshKeys={isFourDActive ? activeAnimMeta.focusKeys : structure.meshKeys}
        symptomHighlightKeys={mainPath === 'body' ? symptomMatch.highlightMeshKeys : []}
        fourDMode={isFourDActive}
        activeAnimation={activeAnim}
        animPlaying={animPlaying}
        animSpeed={animSpeed}
        onSelectMeshKey={(key) => {
          selectStructure(key, false);
        }}
      />

      {/* Minimal top corner actions */}
      <div className="pointer-events-none absolute left-2.5 right-2.5 top-2.5 flex items-center justify-between">
        <span className="pointer-events-auto rounded-full border border-outline-variant/50 bg-white/95 px-2.5 py-1 text-[11px] font-bold text-slate-700 shadow-xs">
          {sex === 'female' ? tr(lang, 'Female', 'महिला', 'स्त्री') : tr(lang, 'Male', 'पुरुष', 'पुरुष')}
          {isolate && ` · ${tr(lang, 'Isolated', 'अकेला', 'स्वतंत्र')}`}
        </span>

        <div className="pointer-events-auto flex items-center gap-1.5">
          <button
            type="button"
            onClick={() => setShowQuickSearch(true)}
            aria-label={tr(lang, 'Find a body part', 'अंग खोजें', 'अवयव शोधा')}
            className="flex h-8 w-8 items-center justify-center rounded-full border border-outline-variant/50 bg-white/95 text-slate-700 shadow-xs"
          >
            <Search className="h-3.5 w-3.5" />
          </button>
          <button
            type="button"
            onClick={() => setFullscreen((f) => !f)}
            aria-label={tr(lang, 'Full screen', 'बड़ी स्क्रीन', 'मोठी स्क्रीन')}
            className="flex h-8 w-8 items-center justify-center rounded-full border border-outline-variant/50 bg-white/95 text-slate-700 shadow-xs"
          >
            {fullscreen ? <Minimize2 className="h-3.5 w-3.5" /> : <Maximize2 className="h-3.5 w-3.5" />}
          </button>
        </div>
      </div>

      {/* Right-side compact Zoom & Reset buttons */}
      <div className="absolute right-2.5 top-14 flex flex-col gap-1.5">
        <button
          type="button"
          onClick={() => viewerRef.current?.zoomBy(0.8)}
          aria-label={tr(lang, 'Zoom in', 'ज़ूम इन', 'जवळ पहा')}
          className="flex h-9 w-9 items-center justify-center rounded-full border border-outline-variant/50 bg-white/95 text-slate-700 shadow-xs"
        >
          <ZoomIn className="h-4 w-4" />
        </button>
        <button
          type="button"
          onClick={() => viewerRef.current?.zoomBy(1.25)}
          aria-label={tr(lang, 'Zoom out', 'ज़ूम आउट', 'दूर पहा')}
          className="flex h-9 w-9 items-center justify-center rounded-full border border-outline-variant/50 bg-white/95 text-slate-700 shadow-xs"
        >
          <ZoomOut className="h-4 w-4" />
        </button>
        <button
          type="button"
          onClick={() => {
            setIsolate(false);
            handleSetView('reset');
          }}
          aria-label={tr(lang, 'Reset view', 'रीसेट', 'रीसेट')}
          className="flex h-9 w-9 items-center justify-center rounded-full border border-outline-variant/50 bg-white/95 text-slate-700 shadow-xs"
        >
          <RotateCcw className="h-4 w-4" />
        </button>
      </div>

      {/* Calm one-line hint at bottom */}
      <div className="pointer-events-none absolute bottom-2 left-1/2 -translate-x-1/2 whitespace-nowrap rounded-full bg-slate-900/75 px-3 py-1 text-[10px] font-medium text-white">
        {tr(
          lang,
          'Drag to turn · Pinch to zoom · Double-tap to focus',
          'घुमाने के लिए खींचें · ज़ूम करें · दो बार दबाएँ',
          'फिरवण्यासाठी ड्रॅग करा · झूम करा · डबल-टॅप करा'
        )}
      </div>

      {/* Full-screen close helper bar */}
      {fullscreen && (
        <div className="mt-2 flex items-center justify-between gap-2 rounded-2xl border border-outline-variant/60 bg-surface-card p-2">
          <span className="truncate text-xs font-bold text-on-surface">{t(structure.name, lang)}</span>
          <button
            type="button"
            onClick={() => setFullscreen(false)}
            className="rounded-xl bg-primary px-3 py-1.5 text-xs font-bold text-white"
          >
            {tr(lang, 'Close', 'बंद करें', 'बंद करा')}
          </button>
        </div>
      )}
    </div>
  );

  // Simple 4-angle bar
  const renderAngleBar = () => (
    <div className="grid grid-cols-4 gap-1.5">
      {(
        [
          ['front', 'FRONT', tr(lang, 'Front', 'आगे', 'पुढून')],
          ['back', 'BACK', tr(lang, 'Back', 'पीछे', 'मागून')],
          ['left', 'LEFT_SIDE', tr(lang, 'Left', 'बाएँ', 'डावीकडून')],
          ['right', 'RIGHT_SIDE', tr(lang, 'Right', 'दाएँ', 'उजवीकडून')],
        ] as const
      ).map(([viewKey, aKey, label]) => (
        <button
          key={viewKey}
          type="button"
          onClick={() => handleSetView(viewKey)}
          className={`rounded-xl py-2 text-xs font-bold transition ${
            angle === aKey
              ? 'bg-primary text-white shadow-xs'
              : 'border border-outline-variant/60 bg-surface-card text-on-surface-muted'
          }`}
        >
          {label}
        </button>
      ))}
    </div>
  );

  // Selected Body Part Summary Card (everyday language FIRST!)
  const renderSelectedPartCard = () => {
    const medicalName = getMedicalLabel(structure.id, structure.name.en);
    const speakText = `${t(structure.name, lang)}. ${t(structure.location, lang)}. ${t(structure.basicText, lang)}. ${t(structure.realLifeExample, lang)}`;

    return (
      <Card className="space-y-3">
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <h3 className="text-lg font-extrabold leading-tight text-on-surface">
              {t(structure.name, lang)}
            </h3>
            {medicalName.toLowerCase() !== structure.name.en.toLowerCase() && (
              <p className="text-[11px] font-medium text-on-surface-muted">{medicalName}</p>
            )}
            <div className="mt-1 flex flex-wrap items-center gap-1.5">
              <span className="inline-flex items-center gap-1 rounded-full bg-surface-muted px-2 py-0.5 text-[10px] font-semibold text-on-surface-muted">
                <MapPin className="h-2.5 w-2.5" />
                {t(structure.location, lang)}
              </span>
              <span
                className={`rounded-full px-2 py-0.5 text-[10px] font-bold ${
                  structure.assetStatus === 'region_mapped'
                    ? 'bg-amber-50 text-amber-800 border border-amber-200'
                    : 'bg-teal-50 text-teal-800 border border-teal-200'
                }`}
              >
                {structure.assetStatus === 'glb_mesh'
                  ? tr(lang, 'Real 3D Part', 'असली 3D भाग', 'खरा 3D भाग')
                  : structure.assetStatus === 'glb_joint'
                  ? tr(lang, 'Joint Point', 'जोड़ बिंदु', 'सांधा बिंदू')
                  : tr(lang, 'Inside larger mesh', 'बड़े मेश का हिस्सा', 'मोठ्या मेशमधील भाग')}
              </span>
            </div>
          </div>

          <button
            type="button"
            onClick={() => speakToggle(speakText)}
            className={`flex shrink-0 items-center gap-1.5 rounded-full px-3 py-2 text-xs font-bold ${
              isSpeaking
                ? 'bg-rose-600 text-white'
                : 'bg-primary-container text-primary'
            }`}
          >
            {isSpeaking ? <Square className="h-3 w-3" /> : <Volume2 className="h-3.5 w-3.5" />}
            <span>{isSpeaking ? tr(lang, 'Stop', 'रोकें', 'थांबा') : tr(lang, 'Listen', 'सुनें', 'ऐका')}</span>
          </button>
        </div>

        {/* Simple explanation first */}
        <div className="rounded-xl bg-surface-muted p-3 text-[13px] leading-relaxed text-on-surface">
          <p className="font-semibold">{t(structure.basicText, lang)}</p>
          <p className="mt-1.5 flex items-start gap-1.5 text-xs text-on-surface-muted">
            <Lightbulb className="mt-0.5 h-3.5 w-3.5 shrink-0 text-amber-500" />
            <span>{t(structure.realLifeExample, lang)}</span>
          </p>
        </div>

        {/* Optional asset honesty note if region-mapped */}
        {structure.assetNote && (
          <p className="flex items-start gap-1.5 rounded-xl border border-amber-200 bg-amber-50 px-3 py-2 text-[11px] text-amber-900">
            <Info className="mt-0.5 h-3.5 w-3.5 shrink-0" />
            <span>{t(structure.assetNote, lang)}</span>
          </p>
        )}

        {/* Expandable medical details (for students/curious users) */}
        {showDetailedPart && (
          <div className="space-y-2 rounded-xl border border-outline-variant/60 bg-surface-card p-3 text-xs leading-relaxed text-on-surface">
            <p className="font-bold text-primary">
              {tr(lang, 'Detailed Medical Explanation', 'विस्तृत जानकारी', 'सविस्तर माहिती')}
            </p>
            <p>{t(structure.detailedText, lang)}</p>
            <p className="text-on-surface-muted">{t(structure.howItWorks, lang)}</p>
            {structure.relatedStructureIds.length > 0 && (
              <div className="flex flex-wrap gap-1.5 pt-1">
                {structure.relatedStructureIds.slice(0, 4).map((rid) => {
                  const r = resolveStructure(rid);
                  return (
                    <button
                      key={rid}
                      type="button"
                      onClick={() => selectStructure(rid, true)}
                      className="rounded-full bg-surface-muted px-2.5 py-1 text-[11px] font-semibold text-primary"
                    >
                      {t(r.name, lang)}
                    </button>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {/* Clean action row: Isolate, I Feel Pain Here, More Details */}
        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => setIsolate((i) => !i)}
            className={`rounded-xl border px-3 py-2 text-xs font-bold ${
              isolate
                ? 'border-teal-600 bg-teal-600 text-white'
                : 'border-outline-variant/70 bg-surface-card text-on-surface'
            }`}
          >
            {isolate
              ? tr(lang, 'Show Whole Body', 'पूरा शरीर दिखाएँ', 'संपूर्ण शरीर दाखवा')
              : tr(lang, 'Show Only This', 'सिर्फ़ यह देखें', 'फक्त हे पहा')}
          </button>

          <button
            type="button"
            onClick={() => startPainCheckFor(structure.region)}
            className="inline-flex items-center gap-1 rounded-xl bg-primary px-3 py-2 text-xs font-bold text-white"
          >
            <Stethoscope className="h-3.5 w-3.5" />
            {tr(lang, 'I feel pain here', 'यहाँ दर्द है', 'इथे दुखत आहे')}
          </button>

          <button
            type="button"
            onClick={() => setShowDetailedPart((v) => !v)}
            className="inline-flex items-center gap-1 rounded-xl border border-outline-variant/70 bg-surface-card px-3 py-2 text-xs font-semibold text-on-surface-muted"
          >
            {showDetailedPart ? <ChevronUp className="h-3.5 w-3.5" /> : <ChevronDown className="h-3.5 w-3.5" />}
            {showDetailedPart
              ? tr(lang, 'Less detail', 'कम जानकारी', 'कमी माहिती')
              : tr(lang, 'Read more', 'और जानें', 'अधिक वाचा')}
          </button>
        </div>
      </Card>
    );
  };

  // Expandable Advanced View Drawer (ALL technical options hidden calmly by default)
  const renderAdvancedPanel = () => (
    <Card className="space-y-4">
      <button
        type="button"
        onClick={() => setShowAdvanced((v) => !v)}
        className="flex w-full items-center justify-between gap-2 text-left"
      >
        <div className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-xl bg-surface-muted text-primary">
            <SlidersHorizontal className="h-4 w-4" />
          </div>
          <div>
            <p className="text-sm font-bold text-on-surface">
              {tr(lang, 'Advanced View', 'उन्नत व्यू (छात्रों के लिए)', 'प्रगत व्ह्यू (विद्यार्थ्यांसाठी)')}
            </p>
            <p className="text-[11px] text-on-surface-muted">
              {tr(
                lang,
                'X-Ray, Cutaway, male/female, 9 body layers & close-ups',
                'एक्स-रे, कट-व्यू, पुरुष/महिला, 9 परतें और क्लोज़-अप',
                'एक्स-रे, कट-व्ह्यू, स्त्री/पुरुष, 9 थर आणि क्लोज-अप'
              )}
            </p>
          </div>
        </div>
        {showAdvanced ? (
          <ChevronUp className="h-4 w-4 text-on-surface-muted" />
        ) : (
          <ChevronDown className="h-4 w-4 text-on-surface-muted" />
        )}
      </button>

      {showAdvanced && (
        <div className="space-y-4 border-t border-outline-variant/60 pt-3">
          {/* Model: Female / Male */}
          <div>
            <p className="mb-1.5 text-[11px] font-bold uppercase tracking-wide text-on-surface-muted">
              {tr(lang, 'Body Model', 'शरीर मॉडल', 'शरीर मॉडेल')}
            </p>
            <div className="grid grid-cols-2 gap-2">
              {(['female', 'male'] as AnatomySex[]).map((sKey) => (
                <button
                  key={sKey}
                  type="button"
                  onClick={() => setSex(sKey)}
                  className={`rounded-xl py-2 text-xs font-bold ${
                    sex === sKey
                      ? 'bg-primary text-white'
                      : 'border border-outline-variant/60 bg-surface-muted text-on-surface'
                  }`}
                >
                  {sKey === 'female'
                    ? tr(lang, 'Female (133 real parts)', 'महिला (133 असली भाग)', 'स्त्री (133 खरे भाग)')
                    : tr(lang, 'Male (128 real parts)', 'पुरुष (128 असली भाग)', 'पुरुष (128 खरे भाग)')}
                </button>
              ))}
            </div>
          </div>

          {/* Visual Style */}
          <div>
            <p className="mb-1.5 text-[11px] font-bold uppercase tracking-wide text-on-surface-muted">
              {tr(lang, 'Visual Style', 'देखने का तरीका', 'दिसण्याचा प्रकार')}
            </p>
            <div className="grid grid-cols-4 gap-1.5">
              {(
                [
                  ['translucent', tr(lang, 'Glass', 'ग्लास', 'ग्लास')],
                  ['cutaway', tr(lang, 'Cutaway', 'कट-व्यू', 'कट-व्ह्यू')],
                  ['natural', tr(lang, 'Natural', 'प्राकृतिक', 'नैसर्गिक')],
                  ['xray', tr(lang, 'X-Ray', 'एक्स-रे', 'एक्स-रे')],
                ] as const
              ).map(([styleId, label]) => (
                <button
                  key={styleId}
                  type="button"
                  onClick={() => applyVisualStyle(styleId)}
                  className={`rounded-xl py-2 text-[11px] font-bold ${
                    visualStyle === styleId
                      ? 'bg-slate-900 text-white'
                      : 'border border-outline-variant/60 bg-surface-muted text-on-surface'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          {/* Close-up Presets */}
          <div>
            <p className="mb-1.5 text-[11px] font-bold uppercase tracking-wide text-on-surface-muted">
              {tr(lang, 'Zoom Closer', 'पास से देखें', 'जवळून पहा')}
            </p>
            <div className="grid grid-cols-2 gap-1.5">
              {DETAIL_CLOSEUPS.map((c) => (
                <button
                  key={c.id}
                  type="button"
                  onClick={() => {
                    setIsolate(false);
                    if (c.defaultLayers) setActiveLayers(c.defaultLayers);
                    viewerRef.current?.focusCustom(c.target, c.distance);
                  }}
                  className="rounded-xl border border-outline-variant/60 bg-surface-muted px-2.5 py-2 text-xs font-semibold text-on-surface"
                >
                  {t(c.label, lang)}
                </button>
              ))}
            </div>
          </div>

          {/* All 9 Layers */}
          <div>
            <p className="mb-1.5 flex items-center gap-1 text-[11px] font-bold uppercase tracking-wide text-on-surface-muted">
              <Layers className="h-3.5 w-3.5" />
              {tr(lang, 'All 9 Body Layers', 'सभी 9 शारीरिक परतें', 'सर्व 9 शरीर थर')}
            </p>
            <div className="grid grid-cols-3 gap-1.5">
              {LAYER_DEFINITIONS.map((layer) => {
                const on = activeLayers.includes(layer.id);
                return (
                  <button
                    key={layer.id}
                    type="button"
                    onClick={() => toggleAdvancedLayer(layer.id)}
                    className={`flex items-center gap-1.5 rounded-xl border px-2 py-2 text-left text-[11px] font-bold ${
                      on
                        ? 'border-primary bg-primary-container text-primary'
                        : 'border-outline-variant/60 bg-surface-card text-on-surface-muted'
                    }`}
                  >
                    <span
                      className="h-2.5 w-2.5 shrink-0 rounded-full border border-black/15"
                      style={{ backgroundColor: layer.color }}
                    />
                    <span className="truncate">{t(layer.label, lang)}</span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Opacity Sliders */}
          <div className="grid grid-cols-2 gap-3">
            <label className="block text-[11px] font-semibold text-on-surface-muted">
              {tr(lang, 'Skin see-through', 'त्वचा पारदर्शिता', 'त्वचा पारदर्शकता')} ({Math.round(skinOpacity * 100)}%)
              <input
                type="range"
                min={0}
                max={1}
                step={0.05}
                value={skinOpacity}
                onChange={(e) => {
                  const v = Number(e.target.value);
                  setSkinOpacity(v);
                  if (v > 0.05 && !activeLayers.includes('skin')) {
                    setActiveLayers((p) => [...p, 'skin']);
                  }
                }}
                className="mt-1 w-full accent-primary"
              />
            </label>
            <label className="block text-[11px] font-semibold text-on-surface-muted">
              {tr(lang, 'Muscle see-through', 'मांसपेशी पारदर्शिता', 'स्नायू पारदर्शकता')} ({Math.round(muscleOpacity * 100)}%)
              <input
                type="range"
                min={0.1}
                max={1}
                step={0.05}
                value={muscleOpacity}
                onChange={(e) => setMuscleOpacity(Number(e.target.value))}
                className="mt-1 w-full accent-rose-600"
              />
            </label>
          </div>

          {/* Utility Row: Auto-spin, 2D Plates, Coverage & Honest Limits */}
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => setAutoRotate((r) => !r)}
              className={`rounded-xl border px-3 py-1.5 text-xs font-bold ${
                autoRotate
                  ? 'border-primary bg-primary text-white'
                  : 'border-outline-variant/60 bg-surface-muted text-on-surface'
              }`}
            >
              {autoRotate
                ? tr(lang, 'Auto-Spin: On', 'घूमना: चालू', 'फिरणे: चालू')
                : tr(lang, 'Auto-Spin: Off', 'घूमना: बंद', 'फिरणे: बंद')}
            </button>
            <button
              type="button"
              onClick={() => setShowPlatesSheet(true)}
              className="rounded-xl border border-outline-variant/60 bg-surface-muted px-3 py-1.5 text-xs font-bold text-on-surface"
            >
              {tr(lang, '2D Reference Photos', '2D रेफ़रेंस फ़ोटो', '2D संदर्भ फोटो')}
            </button>
            <button
              type="button"
              onClick={() => setShowCoverageSheet(true)}
              className="rounded-xl border border-outline-variant/60 bg-surface-muted px-3 py-1.5 text-xs font-bold text-primary"
            >
              {tr(lang, 'Model Limits & Credits', 'मॉडल सीमाएँ व श्रेय', 'मॉडेल मर्यादा व श्रेय')}
            </button>
          </div>
        </div>
      )}
    </Card>
  );

  return (
    <div className="mx-auto max-w-2xl space-y-4 px-3.5 pb-24 pt-2">
      {/* Three Simple, Understandable Main Paths */}
      <div className="grid grid-cols-3 gap-2">
        {(
          [
            [
              'body',
              Box,
              tr(lang, 'Understand My Body', 'शरीर समझें', 'शरीर समजून घ्या'),
            ],
            [
              'pain',
              Stethoscope,
              tr(lang, 'Find My Pain', 'दर्द खोजें', 'दुखणे शोधा'),
            ],
            [
              'learn',
              BookOpen,
              tr(lang, 'Learn About Health', 'स्वास्थ्य सीखें', 'आरोग्य शिका'),
            ],
          ] as const
        ).map(([id, Icon, label]) => {
          const active = mainPath === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => {
                setMainPath(id);
                setIsolate(false);
                if (id === 'learn' && learnTab === 'motion') {
                  setAnimPlaying(!state.reducedMotion);
                }
              }}
              className={`flex flex-col items-center justify-center gap-1 rounded-2xl border px-2 py-2.5 text-center transition ${
                active
                  ? 'border-primary bg-primary text-white shadow-sm'
                  : 'border-outline-variant/70 bg-surface-card text-on-surface'
              }`}
            >
              <Icon className="h-4.5 w-4.5" />
              <span className="text-[11px] font-bold leading-tight">{label}</span>
            </button>
          );
        })}
      </div>

      {/* ================================================================ */}
      {/* PATH 1: UNDERSTAND MY BODY (SIMPLE DEFAULT!)                     */}
      {/* ================================================================ */}
      {mainPath === 'body' && (
        <div className="space-y-3">
          {renderViewer('h-[380px] sm:h-[430px]')}

          {renderAngleBar()}

          {/* Simple 4-option visibility bar (Skin, Muscles, Bones, Organs) */}
          <div className="grid grid-cols-4 gap-1.5">
            {(
              [
                ['skin', skinOn, tr(lang, 'Skin', 'त्वचा', 'त्वचा')],
                ['muscles', musclesOn, tr(lang, 'Muscles', 'मांसपेशी', 'स्नायू')],
                ['bones', bonesOn, tr(lang, 'Bones', 'हड्डियाँ', 'हाडे')],
                ['organs', organsOn, tr(lang, 'Organs', 'अंग', 'अवयव')],
              ] as const
            ).map(([gKey, isOn, label]) => (
              <button
                key={gKey}
                type="button"
                onClick={() => toggleSimpleLayer(gKey)}
                className={`rounded-xl border py-2 text-xs font-bold transition ${
                  isOn
                    ? 'border-teal-600 bg-teal-50 text-teal-800'
                    : 'border-outline-variant/60 bg-surface-card text-on-surface-muted line-through'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          {renderSelectedPartCard()}

          {/* If user has saved symptoms, calmly show gentle linked note */}
          {symptoms.length > 0 && symptomMatch.linkedStructureIds.length > 0 && (
            <Card className="space-y-2 border-amber-200 bg-amber-50/70">
              <p className="text-xs font-bold text-amber-900">
                {tr(
                  lang,
                  'Highlighted from your symptom notes (for learning only — not a diagnosis)',
                  'आपके लक्षणों के आधार पर चिह्नित (केवल जानकारी हेतु — निदान नहीं)',
                  'तुमच्या लक्षणांवरून दर्शवलेले (फक्त माहितीसाठी — निदान नाही)'
                )}
              </p>
              <div className="flex flex-wrap gap-1.5">
                {symptomMatch.linkedStructureIds.slice(0, 6).map((sid) => {
                  const rec = resolveStructure(sid);
                  return (
                    <button
                      key={sid}
                      type="button"
                      onClick={() => selectStructure(sid, true)}
                      className="rounded-full border border-amber-300 bg-white px-2.5 py-1 text-[11px] font-bold text-amber-900"
                    >
                      {t(rec.name, lang)}
                    </button>
                  );
                })}
              </div>
            </Card>
          )}

          {/* Calm expandable Advanced View */}
          {renderAdvancedPanel()}

          <DisclaimerBanner lang={lang} />
        </div>
      )}

      {/* ================================================================ */}
      {/* PATH 2: FIND MY PAIN (SIMPLE 4-STEP GUIDED CHECK-IN)             */}
      {/* ================================================================ */}
      {mainPath === 'pain' && (
        <div className="space-y-3">
          {/* Calm Step Progress Bar */}
          {painStep < 5 && (
            <div className="flex items-center justify-between px-1">
              <span className="text-xs font-bold text-on-surface-muted">
                {tr(lang, `Step ${painStep} of 4`, `चरण ${painStep} / 4`, `टप्पा ${painStep} / 4`)}
              </span>
              {painStep > 1 && (
                <button
                  type="button"
                  onClick={() => setPainStep((s) => (s > 1 ? ((s - 1) as 1 | 2 | 3 | 4) : 1))}
                  className="inline-flex items-center gap-1 text-xs font-bold text-primary"
                >
                  <ChevronLeft className="h-3.5 w-3.5" />
                  {tr(lang, 'Back', 'पीछे', 'मागे')}
                </button>
              )}
            </div>
          )}

          {/* STEP 1: Where does it hurt? */}
          {painStep === 1 && (
            <Card className="space-y-3">
              <div>
                <h2 className="text-lg font-extrabold text-on-surface">
                  {tr(lang, 'Where do you feel discomfort?', 'आपको तकलीफ़ कहाँ हो रही है?', 'तुम्हाला कुठे त्रास होत आहे?')}
                </h2>
                <p className="text-xs text-on-surface-muted">
                  {tr(lang, 'Tap the part of your body that hurts or feels unusual.', 'जहाँ दर्द या परेशानी है, उस हिस्से को चुनें।', 'ज्या भागात दुखते किंवा त्रास होतो, तो निवडा.')}
                </p>
              </div>
              <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
                {SIMPLE_PAIN_REGIONS.map((reg) => (
                  <button
                    key={reg.id}
                    type="button"
                    onClick={() => {
                      setPainRegionId(reg.id);
                      setPainSaved(false);
                      setPainStep(2);
                    }}
                    className={`flex items-center justify-between rounded-2xl border p-3.5 text-left transition ${
                      painRegionId === reg.id
                        ? 'border-primary bg-primary-container'
                        : 'border-outline-variant/70 bg-surface-card'
                    }`}
                  >
                    <div>
                      <p className="text-sm font-extrabold text-on-surface">{t(reg.label, lang)}</p>
                      <p className="text-[11px] text-on-surface-muted">{t(reg.hint, lang)}</p>
                    </div>
                    <ArrowRight className="h-4 w-4 shrink-0 text-primary" />
                  </button>
                ))}
              </div>
            </Card>
          )}

          {/* STEP 2: What does it feel like? */}
          {painStep === 2 && (
            <Card className="space-y-3">
              <div>
                <span className="rounded-full bg-primary-container px-2.5 py-0.5 text-[11px] font-bold text-primary">
                  {t(painRegion.label, lang)}
                </span>
                <h2 className="mt-2 text-lg font-extrabold text-on-surface">
                  {tr(lang, 'What does it feel like?', 'यह कैसा महसूस होता है?', 'ते कसे वाटत आहे?')}
                </h2>
                <p className="text-xs text-on-surface-muted">
                  {tr(lang, 'Choose one or more words that fit best.', 'जो सबसे सही लगे वह चुनें।', 'जे योग्य वाटते ते निवडा.')}
                </p>
              </div>
              <div className="flex flex-wrap gap-2">
                {PAIN_FEELINGS.map((f) => {
                  const sel = painFeelings.includes(f.id);
                  return (
                    <button
                      key={f.id}
                      type="button"
                      onClick={() => togglePainFeeling(f.id)}
                      className={`rounded-full border px-3.5 py-2 text-xs font-bold ${
                        sel
                          ? 'border-primary bg-primary text-white'
                          : 'border-outline-variant/70 bg-surface-muted text-on-surface'
                      }`}
                    >
                      {t(f.label, lang)}
                    </button>
                  );
                })}
              </div>
              <div>
                <label className="block text-xs font-bold text-on-surface-muted">
                  {tr(lang, 'Optional: Describe in your own words', 'वैकल्पिक: अपने शब्दों में लिखें', 'ऐच्छिक: तुमच्या शब्दांत लिहा')}
                </label>
                <input
                  type="text"
                  value={painNote}
                  onChange={(e) => setPainNote(e.target.value)}
                  placeholder={tr(lang, 'e.g., hurts after walking, started after dinner…', 'जैसे: चलने के बाद दर्द, खाने के बाद जलन…', 'उदा. चालल्यानंतर दुखते, जेवणानंतर जळजळ…')}
                  className="mt-1 w-full rounded-xl border border-outline-variant bg-surface px-3 py-2.5 text-sm text-on-surface focus:border-primary focus:outline-none"
                />
              </div>
              <PrimaryBtn onClick={() => setPainStep(3)}>
                {tr(lang, 'Next: How long & how strong', 'आगे: कितने दिन से और कितना तेज़', 'पुढे: कधीपासून व किती तीव्र')}
              </PrimaryBtn>
            </Card>
          )}

          {/* STEP 3: Duration & Intensity */}
          {painStep === 3 && (
            <Card className="space-y-4">
              <div>
                <h2 className="text-lg font-extrabold text-on-surface">
                  {tr(lang, 'How long has this been happening?', 'यह कब से हो रहा है?', 'हे कधीपासून होत आहे?')}
                </h2>
                <div className="mt-2.5 flex flex-wrap gap-2">
                  {PAIN_DURATIONS.map((d) => (
                    <button
                      key={d.id}
                      type="button"
                      onClick={() => setPainDuration(d.id)}
                      className={`rounded-full border px-3.5 py-2 text-xs font-bold ${
                        painDuration === d.id
                          ? 'border-primary bg-primary text-white'
                          : 'border-outline-variant/70 bg-surface-muted text-on-surface'
                      }`}
                    >
                      {t(d.label, lang)}
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <div className="flex items-center justify-between">
                  <h3 className="text-sm font-extrabold text-on-surface">
                    {tr(lang, 'How strong is the pain?', 'दर्द कितना तेज़ है?', 'वेदना किती तीव्र आहेत?')}
                  </h3>
                  <span
                    className={`rounded-full px-2.5 py-0.5 text-xs font-extrabold ${
                      painIntensity >= 9
                        ? 'bg-rose-100 text-rose-800'
                        : painIntensity >= 7
                        ? 'bg-amber-100 text-amber-800'
                        : 'bg-primary-container text-primary'
                    }`}
                  >
                    {painIntensity}/10 · {painWord(painIntensity, lang)}
                  </span>
                </div>
                <input
                  type="range"
                  min={1}
                  max={10}
                  step={1}
                  value={painIntensity}
                  onChange={(e) => setPainIntensity(Number(e.target.value))}
                  className="mt-2 w-full accent-primary"
                />
                <div className="flex justify-between text-[10px] font-semibold text-on-surface-muted">
                  <span>1 ({tr(lang, 'Mild', 'हल्का', 'सौम्य')})</span>
                  <span>5 ({tr(lang, 'Medium', 'मध्यम', 'मध्यम')})</span>
                  <span>10 ({tr(lang, 'Worst', 'सबसे तेज़', 'असह्य')})</span>
                </div>
              </div>

              <PrimaryBtn onClick={() => setPainStep(4)}>
                {tr(lang, 'Next: Any other symptoms?', 'आगे: कोई और लक्षण?', 'पुढे: इतर कोणती लक्षणे?')}
              </PrimaryBtn>
            </Card>
          )}

          {/* STEP 4: Other associated symptoms */}
          {painStep === 4 && (
            <Card className="space-y-3">
              <div>
                <h2 className="text-lg font-extrabold text-on-surface">
                  {tr(lang, 'Are you noticing any of these too?', 'क्या इनमें से कुछ और भी हो रहा है?', 'यापैकी इतर काही जाणवत आहे का?')}
                </h2>
                <p className="text-xs text-on-surface-muted">
                  {tr(lang, 'This helps us highlight urgent warning signs safely.', 'इससे ज़रूरी खतरे के संकेत पहचानने में मदद मिलती है।', 'यामुळे तातडीच्या धोक्याचे संकेत ओळखता येतात.')}
                </p>
              </div>
              <div className="flex flex-wrap gap-2">
                {ASSOCIATED_SYMPTOMS.map((a) => {
                  const sel = associatedIds.includes(a.id);
                  return (
                    <button
                      key={a.id}
                      type="button"
                      onClick={() => toggleAssociated(a.id)}
                      className={`rounded-full border px-3.5 py-2 text-xs font-bold ${
                        sel
                          ? a.redFlagText
                            ? 'border-rose-600 bg-rose-600 text-white'
                            : 'border-primary bg-primary text-white'
                          : 'border-outline-variant/70 bg-surface-muted text-on-surface'
                      }`}
                    >
                      {t(a.label, lang)}
                    </button>
                  );
                })}
              </div>
              <PrimaryBtn onClick={() => setPainStep(5)}>
                {tr(lang, 'Show Simple Guidance', 'सरल मार्गदर्शन देखें', 'सोपे मार्गदर्शन पहा')}
              </PrimaryBtn>
            </Card>
          )}

          {/* STEP 5: Clear, Non-Diagnostic Educational Guidance */}
          {painStep === 5 && (
            <div className="space-y-3">
              {painSafety.isEmergency && (
                <EmergencyBanner
                  lang={lang}
                  signals={painSafety.matchedSignals}
                  isCrisis={painSafety.isCrisisHelpline}
                />
              )}

              {!painSafety.isEmergency && painSafety.tier === 'URGENT_WARNING' && (
                <Card className="border-amber-300 bg-amber-50">
                  <div className="flex items-start gap-2.5">
                    <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0 text-amber-700" />
                    <div>
                      <p className="text-sm font-extrabold text-amber-950">{painSafety.urgencyLevel}</p>
                      <p className="mt-1 text-xs leading-relaxed text-amber-900">{painSafety.guidance}</p>
                    </div>
                  </div>
                </Card>
              )}

              <Card className="space-y-3">
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <p className="text-[11px] font-bold uppercase tracking-wide text-primary">
                      {tr(lang, 'Educational Guide — NOT a diagnosis', 'केवल जानकारी — निदान नहीं', 'फक्त माहिती — निदान नाही')}
                    </p>
                    <h2 className="text-lg font-extrabold text-on-surface">
                      {t(painRegion.label, lang)}
                    </h2>
                    <p className="text-xs text-on-surface-muted">
                      {selectedFeelingLabels.join(', ')} · {painIntensity}/10 ({painWord(painIntensity, lang)})
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() =>
                      speakToggle(
                        `${t(painRegion.label, lang)}. ${tList(painRegion.possibleCauses, lang).join('. ')}. ${painSafety.guidance}`
                      )
                    }
                    className={`flex shrink-0 items-center gap-1 rounded-full px-3 py-2 text-xs font-bold ${
                      isSpeaking ? 'bg-rose-600 text-white' : 'bg-primary-container text-primary'
                    }`}
                  >
                    <Volume2 className="h-3.5 w-3.5" />
                    {tr(lang, 'Listen', 'सुनें', 'ऐका')}
                  </button>
                </div>

                {/* Possible reasons */}
                <div className="rounded-xl bg-surface-muted p-3">
                  <p className="mb-1.5 text-xs font-extrabold text-on-surface">
                    {tr(lang, 'Common possible reasons (only a doctor can confirm):', 'आम संभावित कारण (पुष्टि केवल डॉक्टर कर सकते हैं):', 'सामान्य संभाव्य कारणे (खात्री फक्त डॉक्टर करू शकतात):')}
                  </p>
                  <ul className="space-y-1 text-xs leading-relaxed text-on-surface">
                    {tList(painRegion.possibleCauses, lang).map((line, idx) => (
                      <li key={idx}>• {line}</li>
                    ))}
                  </ul>
                </div>

                {/* Gentle everyday care */}
                <div className="rounded-xl border border-teal-200 bg-teal-50/70 p-3">
                  <p className="mb-1.5 text-xs font-extrabold text-teal-950">
                    {tr(lang, 'Gentle comfort steps', 'आराम के आसान उपाय', 'आरामाचे सोपे उपाय')}
                  </p>
                  <ul className="space-y-1 text-xs leading-relaxed text-teal-900">
                    {tList(painRegion.simpleCare, lang).map((line, idx) => (
                      <li key={idx}>• {line}</li>
                    ))}
                  </ul>
                </div>

                {/* When to see a doctor */}
                <div className="rounded-xl border border-rose-200 bg-rose-50/80 p-3">
                  <p className="mb-1.5 flex items-center gap-1.5 text-xs font-extrabold text-rose-900">
                    <Phone className="h-3.5 w-3.5" />
                    {tr(lang, 'See a doctor right away if:', 'तुरंत डॉक्टर को दिखाएँ यदि:', 'त्वरित डॉक्टरांना भेटा जर:')}
                  </p>
                  <ul className="space-y-1 text-xs leading-relaxed text-rose-900">
                    {tList(painRegion.seeDoctorWhen, lang).map((line, idx) => (
                      <li key={idx}>• {line}</li>
                    ))}
                  </ul>
                </div>

                <p className="text-[11px] font-medium text-on-surface-muted">
                  {tr(
                    lang,
                    'SwaDeh AI does not replace a doctor or give a confirmed diagnosis. Call 112 or 108 in any emergency.',
                    'SwaDeh AI डॉक्टर का विकल्प नहीं है। किसी भी आपातस्थिति में 112 या 108 पर कॉल करें।',
                    'SwaDeh AI डॉक्टरांना पर्याय नाही. कोणत्याही आणीबाणीत 112 किंवा 108 वर कॉल करा.'
                  )}
                </p>

                {/* Action buttons */}
                <div className="space-y-2 pt-1">
                  {painSaved ? (
                    <div className="flex items-center gap-2 rounded-xl bg-teal-50 px-3 py-2.5 text-xs font-bold text-teal-800">
                      <CheckCircle2 className="h-4 w-4" />
                      {tr(lang, 'Saved to your Symptom History', 'आपके लक्षण इतिहास में सहेजा गया', 'तुमच्या लक्षण इतिहासात जतन केले')}
                    </div>
                  ) : (
                    <PrimaryBtn onClick={handleSavePainLog}>
                      {tr(lang, 'Save to My Symptom History', 'लक्षण इतिहास में सहेजें', 'लक्षण इतिहासात जतन करा')}
                    </PrimaryBtn>
                  )}

                  <div className="grid grid-cols-2 gap-2">
                    <SecondaryBtn
                      onClick={() => {
                        setMainPath('body');
                        selectStructure(painRegion.focusId, true);
                      }}
                    >
                      {tr(lang, 'See on 3D Body', '3D शरीर पर देखें', '3D शरीरावर पहा')}
                    </SecondaryBtn>
                    <SecondaryBtn onClick={() => onNavigate('ai_companion', painRegion.organId)}>
                      {tr(lang, 'Ask Health Guide', 'हेल्थ गाइड से पूछें', 'हेल्थ गाईडला विचारा')}
                    </SecondaryBtn>
                  </div>

                  <button
                    type="button"
                    onClick={() => {
                      setPainStep(1);
                      setPainNote('');
                      setAssociatedIds(['none']);
                      setPainSaved(false);
                    }}
                    className="w-full py-2 text-xs font-bold text-primary"
                  >
                    {tr(lang, 'Check another body part', 'दूसरा अंग जाँचें', 'दुसरा भाग तपासा')}
                  </button>
                </div>
              </Card>
            </div>
          )}
        </div>
      )}

      {/* ================================================================ */}
      {/* PATH 3: LEARN ABOUT HEALTH (4D MOTION + SIMPLE ORGANIZED ATLAS)  */}
      {/* ================================================================ */}
      {mainPath === 'learn' && (
        <div className="space-y-3">
          {/* Two clean sub-tabs */}
          <div className="grid grid-cols-2 gap-1.5 rounded-2xl border border-outline-variant/60 bg-surface-muted p-1">
            <button
              type="button"
              onClick={() => setLearnTab('motion')}
              className={`inline-flex items-center justify-center gap-1.5 rounded-xl py-2 text-xs font-bold ${
                learnTab === 'motion'
                  ? 'bg-surface-card text-primary shadow-xs'
                  : 'text-on-surface-muted'
              }`}
            >
              <Activity className="h-3.5 w-3.5" />
              {tr(lang, 'How Body Works (4D)', 'शरीर कैसे चलता है (4D)', 'शरीर कसे चालते (4D)')}
            </button>
            <button
              type="button"
              onClick={() => setLearnTab('atlas')}
              className={`inline-flex items-center justify-center gap-1.5 rounded-xl py-2 text-xs font-bold ${
                learnTab === 'atlas'
                  ? 'bg-surface-card text-primary shadow-xs'
                  : 'text-on-surface-muted'
              }`}
            >
              <BookOpen className="h-3.5 w-3.5" />
              {tr(lang, 'Body Guide (Atlas)', 'बॉडी गाइड (एटलस)', 'बॉडी गाईड (अॅटलस)')}
            </button>
          </div>

          {/* ---- SUB-TAB A: 4D MOTION (SIMPLE DEFAULT!) ---- */}
          {learnTab === 'motion' && (
            <div className="space-y-3">
              {renderViewer('h-[340px] sm:h-[400px]')}

              {/* Pick one of the 8 real demonstrations */}
              <div className="grid grid-cols-2 gap-1.5 sm:grid-cols-4">
                {FOUR_D_ANIMATIONS.map((a) => (
                  <button
                    key={a.id}
                    type="button"
                    onClick={() => handlePickMotion(a.id)}
                    className={`rounded-xl border px-2.5 py-2 text-xs font-bold ${
                      activeAnim === a.id
                        ? 'border-primary bg-primary text-white shadow-xs'
                        : 'border-outline-variant/60 bg-surface-card text-on-surface'
                    }`}
                  >
                    {t(a.label, lang)}
                  </button>
                ))}
              </div>

              {/* Simple Play / Pause / Replay bar */}
              <div className="grid grid-cols-3 gap-2">
                <button
                  type="button"
                  onClick={() => setAnimPlaying(true)}
                  className={`inline-flex items-center justify-center gap-1.5 rounded-xl py-2.5 text-xs font-bold ${
                    animPlaying
                      ? 'bg-primary text-white'
                      : 'border border-outline-variant/60 bg-surface-card text-on-surface'
                  }`}
                >
                  <Play className="h-4 w-4" />
                  {tr(lang, 'Play', 'चलाएँ', 'सुरू')}
                </button>
                <button
                  type="button"
                  onClick={() => setAnimPlaying(false)}
                  className={`inline-flex items-center justify-center gap-1.5 rounded-xl py-2.5 text-xs font-bold ${
                    !animPlaying
                      ? 'bg-slate-800 text-white'
                      : 'border border-outline-variant/60 bg-surface-card text-on-surface'
                  }`}
                >
                  <Pause className="h-4 w-4" />
                  {tr(lang, 'Pause', 'रोकें', 'थांबा')}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    viewerRef.current?.replay4D();
                    setAnimPlaying(true);
                  }}
                  className="inline-flex items-center justify-center gap-1.5 rounded-xl border border-outline-variant/60 bg-surface-card py-2.5 text-xs font-bold text-on-surface"
                >
                  <RotateCcw className="h-4 w-4" />
                  {tr(lang, 'Replay', 'दोबारा देखें', 'पुन्हा पहा')}
                </button>
              </div>

              {/* Plain-language explanation card */}
              <Card className="space-y-2">
                <div className="flex items-start justify-between gap-2">
                  <h3 className="text-base font-extrabold text-on-surface">
                    {t(activeAnimMeta.label, lang)}
                  </h3>
                  <button
                    type="button"
                    onClick={() =>
                      speakToggle(
                        `${t(activeAnimMeta.label, lang)}. ${t(activeAnimMeta.summary, lang)} ${t(activeAnimMeta.stepExplanation, lang)}`
                      )
                    }
                    className="inline-flex items-center gap-1 rounded-full bg-primary-container px-3 py-1.5 text-xs font-bold text-primary"
                  >
                    <Volume2 className="h-3.5 w-3.5" />
                    {tr(lang, 'Listen', 'सुनें', 'ऐका')}
                  </button>
                </div>
                <p className="text-[13px] font-semibold leading-relaxed text-on-surface">
                  {t(activeAnimMeta.summary, lang)}
                </p>
                <p className="flex items-start gap-1.5 rounded-xl bg-surface-muted p-2.5 text-xs leading-relaxed text-on-surface-muted">
                  <Lightbulb className="mt-0.5 h-3.5 w-3.5 shrink-0 text-amber-500" />
                  <span>{t(activeAnimMeta.stepExplanation, lang)}</span>
                </p>

                {/* Optional Speed & Style tucked inside More Options */}
                <button
                  type="button"
                  onClick={() => setShowMotionOptions((v) => !v)}
                  className="inline-flex items-center gap-1 pt-1 text-xs font-bold text-primary"
                >
                  {showMotionOptions ? <ChevronUp className="h-3.5 w-3.5" /> : <ChevronDown className="h-3.5 w-3.5" />}
                  {tr(lang, 'Advanced speed & view', 'गति व व्यू विकल्प', 'वेग व व्ह्यू पर्याय')}
                </button>
                {showMotionOptions && (
                  <div className="space-y-2 border-t border-outline-variant/60 pt-2">
                    <div className="flex flex-wrap gap-1.5">
                      {[0.25, 0.5, 1, 1.5, 2].map((sp) => (
                        <button
                          key={sp}
                          type="button"
                          onClick={() => setAnimSpeed(sp)}
                          className={`rounded-lg px-3 py-1.5 text-xs font-bold ${
                            animSpeed === sp
                              ? 'bg-primary text-white'
                              : 'border border-outline-variant/60 bg-surface-muted text-on-surface'
                          }`}
                        >
                          {sp === 0.25 ? tr(lang, 'Slow-Mo 0.25x', 'धीमा 0.25x', 'हळू 0.25x') : `${sp}x`}
                        </button>
                      ))}
                    </div>
                  </div>
                )}
              </Card>
            </div>
          )}

          {/* ---- SUB-TAB B: ORGANIZED SEARCHABLE ATLAS (7 CATEGORIES) ---- */}
          {learnTab === 'atlas' && (
            <div className="space-y-3">
              {/* Search bar */}
              <div className="relative">
                <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-on-surface-muted" />
                <input
                  type="text"
                  value={atlasQuery}
                  onChange={(e) => setAtlasQuery(e.target.value)}
                  placeholder={tr(
                    lang,
                    'Search heart, foot, heel, knee, finger, spine…',
                    'खोजें: हृदय, पाँव, एड़ी, घुटना, उंगली, रीढ़…',
                    'शोधा: हृदय, पाऊल, टाच, गुडघा, बोटे, मणका…'
                  )}
                  className="w-full rounded-2xl border border-outline-variant/70 bg-surface-card py-2.5 pl-9 pr-3 text-sm text-on-surface focus:border-primary focus:outline-none"
                />
              </div>

              {/* Exact 7 requested category tabs */}
              <div className="flex flex-wrap gap-1.5">
                {(
                  [
                    ['organ', tr(lang, 'Organs', 'अंग', 'अवयव')],
                    ['muscle', tr(lang, 'Muscles', 'मांसपेशियाँ', 'स्नायू')],
                    ['bone', tr(lang, 'Bones', 'हड्डियाँ', 'हाडे')],
                    ['joint', tr(lang, 'Joints', 'जोड़', 'सांधे')],
                    ['vessel', tr(lang, 'Blood Vessels', 'रक्त नलियाँ', 'रक्तवाहिन्या')],
                    ['nerve', tr(lang, 'Nervous System', 'तंत्रिका तंत्र', 'मज्जासंस्था')],
                    ['regions', tr(lang, 'Body Regions', 'शरीर क्षेत्र', 'शरीर भाग')],
                  ] as const
                ).map(([cid, label]) => (
                  <button
                    key={cid}
                    type="button"
                    onClick={() => setAtlasCat(cid)}
                    className={`rounded-full border px-3 py-1.5 text-xs font-bold ${
                      atlasCat === cid
                        ? 'border-primary bg-primary text-white'
                        : 'border-outline-variant/60 bg-surface-card text-on-surface-muted'
                    }`}
                  >
                    {label}
                  </button>
                ))}
              </div>

              {/* Region sub-filter when browsing Body Regions */}
              {atlasCat === 'regions' && (
                <div className="flex flex-wrap gap-1.5">
                  <button
                    type="button"
                    onClick={() => setAtlasRegion('all')}
                    className={`rounded-lg px-2.5 py-1 text-[11px] font-bold ${
                      atlasRegion === 'all' ? 'bg-slate-800 text-white' : 'bg-surface-muted text-on-surface'
                    }`}
                  >
                    {tr(lang, 'All Head-to-Toe', 'सिर से पाँव तक', 'डोक्यापासून पायापर्यंत')}
                  </button>
                  {REGION_DEFINITIONS.map((r) => (
                    <button
                      key={r.id}
                      type="button"
                      onClick={() => setAtlasRegion(r.id)}
                      className={`rounded-lg px-2.5 py-1 text-[11px] font-bold ${
                        atlasRegion === r.id ? 'bg-slate-800 text-white' : 'bg-surface-muted text-on-surface'
                      }`}
                    >
                      {t(r.label, lang)}
                    </button>
                  ))}
                </div>
              )}

              <div className="flex items-center justify-between px-1 text-[11px] font-semibold text-on-surface-muted">
                <span>
                  {filteredAtlas.length} {tr(lang, 'items', 'प्रविष्टियाँ', 'नोंदी')}
                </span>
                <button
                  type="button"
                  onClick={() => setShowCoverageSheet(true)}
                  className="font-bold text-primary underline"
                >
                  {tr(lang, 'What is in the 3D model?', '3D मॉडल में क्या है?', '3D मॉडेलमध्ये काय आहे?')}
                </button>
              </div>

              {/* Atlas Entries */}
              <div className="space-y-2">
                {filteredAtlas.map((item) => {
                  const expanded = expandedAtlasId === item.id;
                  const med = getMedicalLabel(item.id, item.name.en);
                  const showMed = Boolean(detailedAtlasIds[item.id]);

                  return (
                    <Card key={item.id} className="space-y-2 p-3">
                      <button
                        type="button"
                        onClick={() => setExpandedAtlasId(expanded ? null : item.id)}
                        className="flex w-full items-center justify-between gap-2 text-left"
                      >
                        <div className="min-w-0 flex-1">
                          <div className="flex items-center gap-2">
                            <span
                              className="h-3 w-3 shrink-0 rounded-full border border-black/15"
                              style={{ backgroundColor: item.anatomyColor }}
                            />
                            <p className="truncate text-sm font-extrabold text-on-surface">
                              {t(item.name, lang)}
                            </p>
                          </div>
                          <p className="pl-5 text-[11px] text-on-surface-muted">{med}</p>
                        </div>
                        {expanded ? (
                          <ChevronUp className="h-4 w-4 shrink-0 text-on-surface-muted" />
                        ) : (
                          <ChevronDown className="h-4 w-4 shrink-0 text-on-surface-muted" />
                        )}
                      </button>

                      {expanded && (
                        <div className="space-y-2.5 border-t border-outline-variant/60 pt-2.5 text-xs leading-relaxed text-on-surface">
                          <div className="grid grid-cols-1 gap-1.5 rounded-xl bg-surface-muted p-2.5">
                            <p>
                              <strong className="text-on-surface">
                                {tr(lang, 'Simple name:', 'सरल नाम:', 'सोपे नाव:')}{' '}
                              </strong>
                              {t(item.name, lang)}
                            </p>
                            <p>
                              <strong className="text-on-surface">
                                {tr(lang, 'Medical name:', 'चिकित्सा नाम:', 'वैद्यकीय नाव:')}{' '}
                              </strong>
                              {med}
                            </p>
                            <p>
                              <strong className="text-on-surface">
                                {tr(lang, 'Location:', 'स्थान:', 'ठिकाण:')}{' '}
                              </strong>
                              {t(item.location, lang)}
                            </p>
                            <p>
                              <strong className="text-on-surface">
                                {tr(lang, 'Function:', 'कार्य:', 'कार्य:')}{' '}
                              </strong>
                              {t(item.basicText, lang)}
                            </p>
                          </div>

                          <p className="flex items-start gap-1.5 text-on-surface-muted">
                            <Lightbulb className="mt-0.5 h-3.5 w-3.5 shrink-0 text-amber-500" />
                            <span>{t(item.realLifeExample, lang)}</span>
                          </p>

                          {item.assetNote && (
                            <p className="rounded-lg border border-amber-200 bg-amber-50 px-2.5 py-1.5 text-[11px] text-amber-900">
                              {t(item.assetNote, lang)}
                            </p>
                          )}

                          {showMed && (
                            <div className="space-y-1.5 rounded-xl border border-outline-variant/60 bg-surface-card p-2.5 text-on-surface">
                              <p className="font-bold text-primary">
                                {tr(lang, 'Detailed explanation:', 'विस्तृत जानकारी:', 'सविस्तर स्पष्टीकरण:')}
                              </p>
                              <p>{t(item.detailedText, lang)}</p>
                              <p className="text-on-surface-muted">{t(item.howItWorks, lang)}</p>
                            </div>
                          )}

                          {item.relatedStructureIds.length > 0 && (
                            <div className="flex flex-wrap items-center gap-1.5">
                              <span className="text-[11px] font-bold text-on-surface-muted">
                                {tr(lang, 'Related:', 'जुड़े भाग:', 'संबंधित:')}
                              </span>
                              {item.relatedStructureIds.slice(0, 4).map((rid) => {
                                const rel = resolveStructure(rid);
                                return (
                                  <button
                                    key={rid}
                                    type="button"
                                    onClick={() => handleInspectIn3D(rel)}
                                    className="rounded-full bg-surface-muted px-2.5 py-0.5 text-[11px] font-semibold text-primary"
                                  >
                                    {t(rel.name, lang)}
                                  </button>
                                );
                              })}
                            </div>
                          )}

                          <div className="flex flex-wrap gap-2 pt-1">
                            <button
                              type="button"
                              onClick={() => handleInspectIn3D(item)}
                              className="rounded-xl bg-primary px-3 py-1.5 text-xs font-bold text-white"
                            >
                              {tr(lang, 'See on 3D Body', '3D शरीर पर देखें', '3D शरीरावर पहा')}
                            </button>
                            <button
                              type="button"
                              onClick={() =>
                                speakToggle(
                                  `${t(item.name, lang)}. ${t(item.location, lang)}. ${t(item.basicText, lang)}`
                                )
                              }
                              className="inline-flex items-center gap-1 rounded-xl bg-primary-container px-3 py-1.5 text-xs font-bold text-primary"
                            >
                              <Volume2 className="h-3.5 w-3.5" />
                              {tr(lang, 'Listen', 'सुनें', 'ऐका')}
                            </button>
                            <button
                              type="button"
                              onClick={() =>
                                setDetailedAtlasIds((p) => ({ ...p, [item.id]: !p[item.id] }))
                              }
                              className="rounded-xl border border-outline-variant/70 bg-surface-card px-3 py-1.5 text-xs font-semibold text-on-surface-muted"
                            >
                              {showMed
                                ? tr(lang, 'Hide medical detail', 'विवरण छिपाएँ', 'तपशील लपवा')
                                : tr(lang, 'Detailed explanation', 'विस्तृत जानकारी', 'सविस्तर स्पष्टीकरण')}
                            </button>
                          </div>
                        </div>
                      )}
                    </Card>
                  );
                })}
                {filteredAtlas.length === 0 && (
                  <Card className="py-6 text-center text-xs text-on-surface-muted">
                    {tr(lang, 'No matching parts found. Try another word or tab.', 'कोई भाग नहीं मिला। दूसरा शब्द खोजें।', 'कोणताही भाग सापडला नाही. दुसरा शब्द शोधा.')}
                  </Card>
                )}
              </div>
            </div>
          )}

          <DisclaimerBanner lang={lang} />
        </div>
      )}

      {/* Honest Model Coverage & Credits Bottom Sheet */}
      <BottomSheet
        open={showCoverageSheet}
        onClose={() => setShowCoverageSheet(false)}
        title={tr(lang, '3D Model Coverage & Honest Limits', '3D मॉडल विवरण व सीमाएँ', '3D मॉडेल तपशील व मर्यादा')}
      >
        <div className="space-y-3 text-xs leading-relaxed text-on-surface">
          <div className="grid grid-cols-2 gap-2">
            <div className="rounded-xl bg-teal-50 p-2.5 text-teal-900">
              <p className="text-lg font-extrabold">133</p>
              <p className="text-[11px] font-semibold">
                {tr(lang, 'Real Female 3D meshes', 'असली महिला 3D भाग', 'खरे स्त्री 3D भाग')}
              </p>
            </div>
            <div className="rounded-xl bg-teal-50 p-2.5 text-teal-900">
              <p className="text-lg font-extrabold">128</p>
              <p className="text-[11px] font-semibold">
                {tr(lang, 'Real Male 3D meshes', 'असली पुरुष 3D भाग', 'खरे पुरुष 3D भाग')}
              </p>
            </div>
          </div>

          <div className="rounded-xl border border-amber-200 bg-amber-50 p-3 text-amber-950">
            <p className="mb-1.5 font-extrabold">
              {tr(
                lang,
                'What is NOT individually separated in the source GLB model:',
                'मूल 3D मॉडल में ये छोटे भाग अलग नहीं हैं:',
                'मूळ 3D मॉडेलमध्ये हे लहान भाग वेगळे नाहीत:'
              )}
            </p>
            <ul className="space-y-1 text-[11px]">
              {tList(UNMODELED_COVERAGE_NOTES, lang).map((line, i) => (
                <li key={i}>• {line}</li>
              ))}
              <li>
                •{' '}
                {tr(
                  lang,
                  'Hands/feet use complete grouped skeletal & muscle meshes — individual finger/toe bones, heel bone, and facial expression muscles are not split yet.',
                  'हाथ/पाँव में संयुक्त हड्डी व मांसपेशी मेश हैं — अलग उंगली/एड़ी या चेहरे की बारीक मांसपेशियाँ अभी विभाजित नहीं हैं।',
                  'हात/पावलांचे एकत्रित हाड व स्नायू मेश आहेत — स्वतंत्र बोटे, टाच किंवा चेहऱ्याचे सूक्ष्म स्नायू अद्याप वेगळे नाहीत.'
                )}
              </li>
            </ul>
          </div>

          <p className="rounded-xl bg-surface-muted p-2.5 text-[11px] text-on-surface-muted">
            <strong>{tr(lang, 'Attribution:', 'श्रेय:', 'श्रेय:')}</strong>{' '}
            {ANATOMY_ATTRIBUTION}
          </p>
        </div>
      </BottomSheet>

      {/* Quick Part Search Sheet (from 3D viewport icon) */}
      <BottomSheet
        open={showQuickSearch}
        onClose={() => setShowQuickSearch(false)}
        title={tr(lang, 'Find a Body Part', 'शरीर का भाग खोजें', 'शरीराचा भाग शोधा')}
      >
        <div className="space-y-2.5">
          <input
            type="text"
            value={quickSearchQuery}
            onChange={(e) => setQuickSearchQuery(e.target.value)}
            placeholder={tr(lang, 'Heart, lung, knee, foot, spine, brain…', 'हृदय, फेफड़ा, घुटना, पाँव, रीढ़…', 'हृदय, फुफ्फुस, गुडघा, पाऊल, मणका…')}
            className="w-full rounded-xl border border-outline-variant bg-surface px-3 py-2 text-sm"
          />
          <div className="max-h-72 space-y-1.5 overflow-y-auto">
            {quickSearchResults.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  handleInspectIn3D(item);
                  setShowQuickSearch(false);
                }}
                className="flex w-full items-center justify-between rounded-xl border border-outline-variant/60 bg-surface-card px-3 py-2 text-left"
              >
                <div>
                  <p className="text-xs font-bold text-on-surface">{t(item.name, lang)}</p>
                  <p className="text-[10px] text-on-surface-muted">{t(item.location, lang)}</p>
                </div>
                <ArrowRight className="h-3.5 w-3.5 text-primary" />
              </button>
            ))}
          </div>
        </div>
      </BottomSheet>

      {/* Optional 2D Reference Photos Sheet (inside Advanced View) */}
      <BottomSheet
        open={showPlatesSheet}
        onClose={() => setShowPlatesSheet(false)}
        title={tr(lang, '2D Reference Photos (Head to Knee)', '2D रेफ़रेंस फ़ोटो', '2D संदर्भ फोटो')}
      >
        <div className="space-y-3">
          <div className="grid grid-cols-4 gap-1.5">
            {ANGLES.map((a) => (
              <button
                key={a}
                type="button"
                onClick={() => setAngle(a)}
                className={`rounded-lg py-1.5 text-[11px] font-bold ${
                  angle === a ? 'bg-primary text-white' : 'bg-surface-muted text-on-surface'
                }`}
              >
                {a === 'FRONT'
                  ? tr(lang, 'Front', 'आगे', 'पुढून')
                  : a === 'BACK'
                  ? tr(lang, 'Back', 'पीछे', 'मागून')
                  : a === 'LEFT_SIDE'
                  ? tr(lang, 'Left', 'बाएँ', 'डावे')
                  : tr(lang, 'Right', 'दाएँ', 'उजवे')}
              </button>
            ))}
          </div>
          <div className="relative mx-auto max-w-[260px] overflow-hidden rounded-2xl border border-outline-variant/60 bg-white">
            <img
              src={BODY_ANGLE_IMAGES[angle]}
              alt="2D anatomy reference"
              className="block w-full"
            />
            {(ANGLE_HOTSPOTS[angle] || []).map((spot) => {
              const organ = findOrgan(spot.organId);
              return (
                <button
                  key={spot.organId}
                  type="button"
                  onClick={() => {
                    selectStructure(spot.organId, true);
                    setShowPlatesSheet(false);
                  }}
                  style={{ left: `${spot.nx * 100}%`, top: `${spot.ny * 100}%` }}
                  className="absolute -translate-x-1/2 -translate-y-1/2 rounded-full border-2 border-white bg-primary/85 px-1.5 py-0.5 text-[9px] font-bold text-white shadow"
                >
                  {t(organ.name, lang)}
                </button>
              );
            })}
          </div>
          <p className="text-center text-[11px] text-on-surface-muted">
            {tr(
              lang,
              'Note: 2D photos end at the knees. Use the 3D model for lower legs, ankles, and feet.',
              'नोट: 2D फ़ोटो घुटनों तक हैं। निचले पैरों, टखनों और पाँव के लिए 3D मॉडल देखें।',
              'टीप: 2D फोटो गुडघ्यांपर्यंत आहेत. पाय, घोटे व पावलांसाठी 3D मॉडेल पहा.'
            )}
          </p>
        </div>
      </BottomSheet>
    </div>
  );
};
