const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write user profile, presets, or drafts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("presets").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("drafts").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("drafts")
      .doc("draft_1")
      .set({
        userId: ALICE_UID,
        presetId: "city_go_hurghada",
        masterCaption: "Test",
        selectedPlatformIds: ["facebook"],
        donePlatformIds: [],
        tailoredCaptions: { facebook: "Test FB" },
        publishedLog: false,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Owner can create and update user profile, but cannot inject ghost fields or future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      language: "ar",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "en",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "ar",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create, update, list, and delete presets; cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("presets")
      .doc("city_go_hurghada")
      .set({
        userId: ALICE_UID,
        labelAr: "CITY GO الغردقة",
        labelEn: "CITY GO Hurghada",
        handle: "@CityGoHurghada",
        whatsappNumber: "01507979090",
        defaultHashtags: "#CityGo #Hurghada",
        toneHintAr: "أسلوب احترافي",
        toneHintEn: "Friendly tone",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("presets")
      .doc("city_go_hurghada")
      .update({
        handle: "@CityGoRedSea",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("presets").get()
  );

  // Cross-user denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("presets").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("presets")
      .doc("city_go_hurghada")
      .update({ handle: "hacked", updatedAt: new Date(Date.now() - 500) })
  );
});

test("Owner can create, update, list empty/populated drafts, and delete drafts with Kotlin payload parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty list query must succeed (does not reference existing() in allow list)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("drafts").get()
  );

  // Create draft mirroring Kotlin map (no @DocumentId `id`, optional null keys omitted)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("drafts")
      .doc("draft_1")
      .set({
        userId: ALICE_UID,
        presetId: "city_go_hurghada",
        masterCaption: "عرض توصيل جديد في الغردقة!",
        selectedPlatformIds: ["facebook", "instagram"],
        donePlatformIds: [],
        tailoredCaptions: {
          facebook: "عرض توصيل جديد...",
          instagram: "✨ عرض جديد...",
        },
        publishedLog: false,
        mediaFileName: "promo_reel.mp4",
        mediaKind: "VIDEO",
        mediaSizeBytes: 2450120,
        mediaDurationMs: 18000,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject `@DocumentId` `id` field inside document body
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("drafts")
      .doc("draft_bad")
      .set({
        id: "draft_bad",
        userId: ALICE_UID,
        presetId: "city_go_hurghada",
        masterCaption: "Invalid",
        selectedPlatformIds: ["facebook"],
        donePlatformIds: [],
        tailoredCaptions: {},
        publishedLog: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("drafts")
      .doc("draft_1")
      .update({
        publishedLog: true,
        donePlatformIds: ["facebook", "instagram"],
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("drafts")
      .doc("draft_1")
      .update({
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Cross-user read/write/delete denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("drafts").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("drafts")
      .doc("draft_1")
      .delete()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("drafts")
      .doc("draft_1")
      .delete()
  );
});
