const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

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

test("Unauthenticated access is denied across all Campus Academy collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("courses").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lecture_notes").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("exam_questions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("payment_records").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get());
});

test("StudentAccount: owner create, partial profile update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  const validProfile = {
    userId: ALICE_UID,
    fullName: "Adaeze Okafor",
    email: "adaeze@campus.edu",
    academicTrack: "JAMB",
    institution: "Federal Science College",
    studyGoal: "Score 320+ in UTME",
    registrationCompleted: true,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update succeeds while preserving createdAt & userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      academicTrack: "ENGINEERING",
      studyGoal: "Master Thermodynamics & Calculus",
      updatedAt: pastDate(1000),
    })
  );

  // Reject ghost field on create
  await assertFails(
    aliceDb.collection("users").doc("extra_doc").set({
      ...validProfile,
      userId: ALICE_UID,
      isAdmin: true,
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hacked Name",
      updatedAt: pastDate(500),
    })
  );
  // Reject listing top-level users collection
  await assertFails(aliceDb.collection("users").get());
});

test("Courses & LectureNotes: owner CRUD, progress update, bookmark toggle, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("courses").doc("course_jamb_math").set({
      userId: ALICE_UID,
      title: "UTME Use of Mathematics",
      code: "JMB-MTH101",
      track: "JAMB",
      instructor: "Dr. Tunde Balogun",
      summary: "Algebra, trigonometry, calculus, and probability drills.",
      lessonCount: 12,
      completedLessons: 2,
      premium: false,
      enrolled: true,
      priceNgn: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("courses").doc("course_jamb_math").update({
      completedLessons: 5,
      updatedAt: pastDate(1000),
    })
  );

  // Reject completedLessons exceeding lessonCount
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("courses").doc("course_jamb_math").update({
      completedLessons: 99,
      updatedAt: pastDate(500),
    })
  );

  // Lecture note create and bookmark/content update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lecture_notes").doc("note_eng_1").set({
      userId: ALICE_UID,
      courseId: "course_eng_thermo",
      courseTitle: "Engineering Thermodynamics",
      track: "ENGINEERING",
      title: "First Law of Thermodynamics",
      topic: "Control Volumes",
      content: "Energy conservation for closed and open engineering systems.",
      keyFormula: "Q - W = dU + dKE + dPE",
      readMinutes: 12,
      bookmarked: false,
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lecture_notes").doc("note_eng_1").update({
      bookmarked: true,
      completed: true,
      updatedAt: pastDate(800),
    })
  );

  // Cross-user list & get rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("courses").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lecture_notes").get());
});

test("ExamQuestions, QuizAttempts & PaymentRecords: validation and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_questions").doc("q_jamb_1").set({
      userId: ALICE_UID,
      track: "JAMB",
      subject: "Physics",
      examBody: "JAMB UTME",
      year: 2023,
      prompt: "What is the SI unit of electrical capacitance?",
      options: ["Ohm", "Farad", "Henry", "Weber"],
      correctIndex: 1,
      explanation: "Capacitance is measured in Farads (F = C/V).",
      selectedIndex: -1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_questions").doc("q_jamb_1").update({
      selectedIndex: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Quiz attempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("attempt_1").set({
      userId: ALICE_UID,
      track: "JAMB",
      subject: "Physics",
      score: 4,
      totalQuestions: 5,
      durationSeconds: 180,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Payment record creation and terminal PAID lock
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payment_records").doc("pay_1").set({
      userId: ALICE_UID,
      courseId: "course_prem_1",
      courseTitle: "Complete JAMB & Post-UTME Mastery",
      amountNgn: 15000,
      paymentMethod: "CARD",
      referenceCode: "CA-2026-8841",
      status: "PAID",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // PAID payment record cannot be modified or deleted
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payment_records").doc("pay_1").update({
      status: "PENDING",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payment_records").doc("pay_1").delete()
  );

  // Future timestamp tampered payload rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payment_records").doc("pay_future").set({
      userId: ALICE_UID,
      courseId: "course_prem_1",
      courseTitle: "Complete JAMB & Post-UTME Mastery",
      amountNgn: 15000,
      paymentMethod: "CARD",
      referenceCode: "CA-2026-9999",
      status: "PAID",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
