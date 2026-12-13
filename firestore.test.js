const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("trades").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").set({
      userId: ALICE_UID,
      date: "2026-12-13",
      entryTime: "10:00",
      asset: "EUR/USD",
      direction: "Buy",
      riskReward: "1:2",
      pnl: 50.0,
      notes: "Unauth",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner can create, update, and cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").set({
      userId: ALICE_UID,
      displayName: "Alice Trader",
      darkMode: true,
      heroTitle: "Entenda o mercado.",
      heroSubtitle: "Execute com disciplina.",
      favoriteAssetIds: ["EURUSD", "XAUUSD"],
      bookmarkedPostIds: [],
      completedLessonIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").update({
      darkMode: false,
      favoriteAssetIds: ["EURUSD", "XAUUSD", "BTCUSD"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Trades: owner create/list/update/delete succeed, invalid direction or @DocumentId id key rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").set({
      userId: ALICE_UID,
      date: "2026-12-13",
      entryTime: "14:00",
      asset: "EUR/USD",
      direction: "Buy",
      riskReward: "1:2.5",
      pnl: 120.5,
      notes: "Liquidez em Londres",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("trades").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").update({
      pnl: 140.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt tamper
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject forbidden extra @DocumentId field `id`
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_2").set({
      id: "tr_2",
      userId: ALICE_UID,
      date: "2026-12-13",
      entryTime: "14:00",
      asset: "EUR/USD",
      direction: "Sell",
      riskReward: "1:2",
      pnl: -25.0,
      notes: "Stop",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject cross-user read & delete
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("trades").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").delete());

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("trades").doc("tr_1").delete());
});

test("Analysis posts: owner create/list/delete succeed, cross-user denied, future timestamp rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("analysis_posts").doc("post_1").set({
      userId: ALICE_UID,
      title: "Leitura XAU/USD",
      subtitle: "Cenário estrutural",
      category: "SMC",
      asset: "XAU/USD",
      timeframe: "H4 / M15",
      author: "Alice",
      date: "2026-12-13",
      tags: ["XAU/USD", "SMC"],
      content: "Observando liquidez em NY.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("analysis_posts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("analysis_posts").get());

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("analysis_posts").doc("post_2").set({
      userId: ALICE_UID,
      title: "Future",
      subtitle: "Tampered",
      category: "SMC",
      asset: "BTC/USD",
      timeframe: "H1",
      author: "Alice",
      date: "2026-12-13",
      tags: [],
      content: "Bad timestamp",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
