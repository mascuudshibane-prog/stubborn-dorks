const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "zafaritvadmin@gmail.com";
const ADMIN_UID = "admin_uid_001";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function validUserPayload(uid, email = "alice@example.com") {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    fullName: "Alice Fan",
    username: "alice_fan",
    email,
    emailVerified: true,
    accountStatus: "ACTIVE",
    role: "USER",
    notificationsEnabled: true,
    liveAlertsEnabled: true,
    upcomingAlertsEnabled: true,
    favoriteTeamIds: [],
    favoriteCompetitionIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCompPayload() {
  const ts = new Date(Date.now() - 5000);
  return {
    name: "Somali Premier League",
    shortName: "SPL",
    region: "Somalia",
    category: "Somali Premier League",
    season: "2026/27",
    description: "Top-flight Somali football division.",
    featured: true,
    sortOrder: 1,
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTeamPayload(name = "Elman FC", shortName = "ELMAN") {
  const ts = new Date(Date.now() - 5000);
  return {
    name,
    shortName,
    city: "Mogadishu",
    stadium: "Mogadishu Stadium",
    primaryColorHex: "#D91424",
    secondaryColorHex: "#15151B",
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validMatchPayload() {
  const ts = new Date(Date.now() - 5000);
  return {
    title: "Elman FC vs Horseed FC",
    competitionId: "comp_spl",
    competitionName: "Somali Premier League",
    competitionCategory: "Somali Premier League",
    homeTeamId: "team_elman",
    homeTeamName: "Elman FC",
    homeTeamShort: "ELMAN",
    awayTeamId: "team_horseed",
    awayTeamName: "Horseed FC",
    awayTeamShort: "HRS",
    homeScore: 0,
    awayScore: 0,
    stadium: "Mogadishu Stadium",
    matchDateText: "2026-12-30",
    kickoffTimeText: "16:00",
    kickoffEpochMillis: Date.now() + 86400000,
    durationMinutes: 110,
    matchMinute: "",
    status: "UPCOMING",
    streamAvailable: false,
    enabled: true,
    featured: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("matches").where("enabled", "==", true).get());
  await assertFails(unauth.collection("competitions").where("active", "==", true).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("User profile lifecycle: owner create, partial edit, block role escalation, PII isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid create (no @DocumentId id key)
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Reject self-assigned ADMIN role
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({ ...validUserPayload(BOB_UID, "bob@example.com"), role: "ADMIN" })
  );

  // Owner updates permitted fields only
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      fullName: "Alice Updated",
      username: "alice_tv",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner cannot mutate role or accountStatus
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read Alice's PII profile or list users
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());
});

test("Email spoofing attack with email_verified=false is denied admin access", async () => {
  const spoof = spoofedAdminContext().firestore();
  await assertFails(spoof.collection("competitions").doc("comp_spl").set(validCompPayload()));
  await assertFails(spoof.collection("audit_logs").get());
});

test("Admin CRUD, stream authorization, and audit logs succeed; regular users denied", async () => {
  const admin = adminContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(admin.collection("competitions").doc("comp_spl").set(validCompPayload()));
  await assertSucceeds(admin.collection("teams").doc("team_elman").set(validTeamPayload("Elman FC", "ELMAN")));
  await assertSucceeds(admin.collection("teams").doc("team_horseed").set(validTeamPayload("Horseed FC", "HRS")));
  await assertSucceeds(admin.collection("matches").doc("match_1").set(validMatchPayload()));

  // Alice can query enabled matches and active competitions matching rules
  await assertSucceeds(alice.collection("matches").where("enabled", "==", true).get());
  await assertSucceeds(alice.collection("competitions").where("active", "==", true).get());
  // Unfiltered match list query is blocked
  await assertFails(alice.collection("matches").get());

  // Alice cannot write matches or teams
  await assertFails(alice.collection("matches").doc("match_2").set(validMatchPayload()));
  await assertFails(alice.collection("teams").doc("team_bad").set(validTeamPayload()));

  // Stream: unauthorized stream cannot be read by Alice
  await assertSucceeds(
    admin.collection("streams").doc("match_1").set({
      matchId: "match_1",
      streamUrl: "https://example.com/live/stream.m3u8",
      streamType: "HLS",
      authorized: false,
      label: "Main Feed",
      fallbackMessage: "Live stream will be available soon.",
      updatedByUid: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(alice.collection("streams").doc("match_1").get());

  // Reject insecure http:// stream URL
  await assertFails(
    admin.collection("streams").doc("match_1").update({
      streamUrl: "http://insecure.example.com/stream.m3u8",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Authorized https:// stream can be read by Alice
  await assertSucceeds(
    admin.collection("streams").doc("match_1").update({
      authorized: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(alice.collection("streams").doc("match_1").get());

  // Audit log append-only
  await assertSucceeds(
    admin.collection("audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: ADMIN_EMAIL,
      action: "CREATE_MATCH",
      entityType: "MATCH",
      entityId: "match_1",
      summary: "Scheduled Elman vs Horseed",
      createdAt: ts,
    })
  );
  await assertFails(admin.collection("audit_logs").doc("log_1").update({ summary: "tampered" }));
  await assertFails(alice.collection("audit_logs").get());
});

test("Admin settings accept empty URL placeholders and block non-admins", async () => {
  const admin = adminContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    admin.collection("admin_settings").doc("platform_config").set({
      fixturesApiBaseUrl: "",
      liveScoresApiBaseUrl: "",
      statsApiBaseUrl: "",
      teamsApiBaseUrl: "",
      competitionsApiBaseUrl: "",
      notificationsApiBaseUrl: "",
      fixturesApiConfigured: false,
      liveScoresApiConfigured: false,
      statsApiConfigured: false,
      teamsApiConfigured: false,
      competitionsApiConfigured: false,
      notificationsApiConfigured: false,
      pushNotificationsEnabled: false,
      maintenanceMode: false,
      platformTagline: "Somali Football Live",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(alice.collection("admin_settings").doc("platform_config").get());
});

test("Favorites are strictly scoped to owner", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const favId = `${ALICE_UID}_COMPETITION_comp_spl`;
  await assertSucceeds(
    alice.collection("favorites").doc(favId).set({
      userId: ALICE_UID,
      targetType: "COMPETITION",
      targetId: "comp_spl",
      targetName: "Somali Premier League",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(alice.collection("favorites").where("userId", "==", ALICE_UID).get());
  await assertFails(bob.collection("favorites").doc(favId).get());
  await assertFails(bob.collection("favorites").where("userId", "==", ALICE_UID).get());
});

test("Notifications require aligned targetScope query for users", async () => {
  const admin = adminContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 1000);
  await assertSucceeds(
    admin.collection("notifications").doc("notif_1").set({
      title: "Match Live",
      body: "Kickoff at Mogadishu Stadium",
      type: "LIVE",
      matchId: "match_1",
      targetScope: "ALL",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("notifications").where("targetScope", "==", "ALL").get());
  await assertFails(alice.collection("notifications").get());
});

test("Match create rejects tampered future timestamps", async () => {
  const admin = adminContext().firestore();
  await assertSucceeds(admin.collection("competitions").doc("comp_spl").set(validCompPayload()));
  await assertSucceeds(admin.collection("teams").doc("team_elman").set(validTeamPayload("Elman FC", "ELMAN")));
  await assertSucceeds(admin.collection("teams").doc("team_horseed").set(validTeamPayload("Horseed FC", "HRS")));
  await assertFails(
    admin.collection("matches").doc("match_future").set({
      ...validMatchPayload(),
      createdAt: new Date(Date.now() + 60000),
    })
  );
});
