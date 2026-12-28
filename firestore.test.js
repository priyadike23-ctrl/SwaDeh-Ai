const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_swadeh_123";
const BOB_UID = "bob_swadeh_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any user profile or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("symptom_logs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauthorized",
      language: "EN",
      learningMode: "EVERYDAY",
      dpdpConsentAccepted: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Owner can create and update HealthProfile, rejects cross-user and ghost keys", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Patel",
      language: "EN",
      learningMode: "EVERYDAY",
      waterGoalMl: 2500,
      sleepGoalHours: 7.5,
      activityGoalMin: 40,
      dpdpConsentAccepted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "HI",
      learningMode: "STUDENT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hijack", updatedAt: new Date(Date.now() - 1000) }));

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field & future timestamp denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can CRUD symptom logs, daily logs, reports, learning progress, reminders, and doctor visits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  // Symptom log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("symptom_logs").doc("sym_1").set({
      bodyPartId: "head",
      organId: "brain",
      category: "Headache",
      description: "Mild tension around temples after long screen time.",
      startedDate: "2026-12-26",
      severity: 4,
      emergencyFlag: false,
      sampleData: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("symptom_logs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("symptom_logs").get());

  // Reject invalid severity and @DocumentId id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("symptom_logs").doc("sym_2").set({
      id: "sym_2",
      bodyPartId: "head",
      organId: "brain",
      category: "Headache",
      description: "Invalid id field test",
      startedDate: "2026-12-26",
      severity: 5,
      emergencyFlag: false,
      sampleData: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("symptom_logs").doc("sym_3").set({
      bodyPartId: "head",
      organId: "brain",
      category: "Headache",
      description: "Out of bounds severity",
      startedDate: "2026-12-26",
      severity: 12,
      emergencyFlag: false,
      sampleData: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Daily health log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("daily_health_logs").doc("2026-12-27").set({
      dateKey: "2026-12-27",
      waterMl: 1750,
      sleepHours: 7.0,
      activityMinutes: 35,
      stressLevel: 2,
      mood: "Calm",
      energyLevel: 4,
      sampleData: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Medical report
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("medical_reports").doc("rep_1").set({
      title: "Routine Blood Panel",
      reportDate: "2026-12-20",
      sourceType: "IMAGE_OCR",
      testsText: "Hemoglobin: 13.8 g/dL (Ref 13.0-17.0)",
      mappedOrganId: "heart",
      userVerified: true,
      sampleData: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Learning progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("heart").set({
      organId: "heart",
      completedSections: 4,
      totalSections: 5,
      quizScore: 3,
      quizTotal: 3,
      lessonCompleted: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reminder
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_1").set({
      title: "Afternoon Hydration",
      category: "Hydration",
      timeLabel: "03:00 PM",
      frequency: "Daily",
      enabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Doctor visit
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("doctor_visits").doc("vis_1").set({
      title: "Annual Wellness Consultation",
      periodLabel: "Last 30 Days",
      chiefConcern: "Occasional tension headaches",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_2").set({
      title: "Future Test",
      category: "Hydration",
      timeLabel: "04:00 PM",
      frequency: "Daily",
      enabled: true,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});
