const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "k70077798@gmail.com";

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

function nowPast(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

test("Unauthenticated requests are denied across collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("posts").where("privacy", "==", "public").get());
  await assertFails(unauth.collection("users_public").where("banned", "==", false).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("site_settings").doc("global").get());
});

test("User Public & Private PII isolation, self-privilege block, and Shadow Update guard", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = nowPast();

  // Valid UserPublic creation
  await assertSucceeds(
    alice.collection("users_public").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice",
      firstName: "Alice",
      lastName: "Smith",
      fullName: "Alice Smith",
      bio: "Hello",
      verified: false,
      banned: false,
      online: true,
      proPackage: "free",
      meritsBalance: 5,
      meritsReceived: 0,
      followersCount: 0,
      followingCount: 0,
      friendsCount: 0,
      postsCount: 0,
      onboardingDone: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid UserPrivate creation
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      walletBalance: 0,
      pointsBalance: 0,
      twoFactorEnabled: false,
      privacyProfile: "public",
      privacyMessages: "everyone",
      privacyFriends: "public",
      notifyLikes: true,
      notifyComments: true,
      notifyMessages: true,
      notifySound: true,
      friendIds: [],
      followingIds: [],
      blockedIds: [],
      savedPostIds: [],
      linkedAccounts: [],
      addresses: [],
      referralCode: "ALICE101",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read Alice's private PII doc or list /users
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());

  // Bob CAN run filtered query on users_public
  await assertSucceeds(bob.collection("users_public").where("banned", "==", false).get());
  // Bob CANNOT run unfiltered query on users_public
  await assertFails(bob.collection("users_public").get());

  // Alice cannot self-verify or inject ghost field
  await assertFails(
    alice.collection("users_public").doc(ALICE_UID).update({
      verified: true,
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    alice.collection("users_public").doc(ALICE_UID).update({
      ghostField: "hack",
      updatedAt: nowPast(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    alice.collection("users_public").doc(ALICE_UID).update({
      bio: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Email spoofing test and Bootstrapped Admin governance controls", async () => {
  const spoofAdmin = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const ts = nowPast();

  // Unverified email spoofing must fail
  await assertFails(
    spoofAdmin.collection("site_settings").doc("global").set({
      siteTitle: "Hacked",
      currencySymbol: "$",
      maintenanceMode: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-admin user cannot write site_settings or packages
  await assertFails(
    alice.collection("site_settings").doc("global").set({
      siteTitle: "Alice Site",
      currencySymbol: "$",
      maintenanceMode: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Real verified bootstrapped admin can write site_settings, packages, categories, static_pages
  await assertSucceeds(
    realAdmin.collection("site_settings").doc("global").set({
      siteTitle: "Abotalal Social",
      siteTagline: "Community Platform",
      siteEmail: ADMIN_EMAIL,
      currencySymbol: "$",
      registrationOpen: true,
      emailVerificationRequired: false,
      maintenanceMode: false,
      walletEnabled: true,
      pointsEnabled: true,
      meritsEnabled: true,
      adsEnabled: true,
      packagesEnabled: true,
      marketplaceEnabled: true,
      reelsEnabled: true,
      watchEnabled: true,
      blogsEnabled: true,
      forumsEnabled: true,
      jobsEnabled: true,
      coursesEnabled: true,
      fundingEnabled: true,
      offersEnabled: true,
      moviesEnabled: true,
      gamesEnabled: true,
      directoryEnabled: true,
      liveEnabled: true,
      supportEnabled: true,
      updatedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    realAdmin.collection("packages").doc("pkg_pro").set({
      name: "Sngine Pro",
      price: 9.99,
      periodDays: 30,
      verifiedBadge: true,
      boostQuota: 5,
      features: "Verified badge + 5 boosted posts",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Signed-in Alice can read active packages and site_settings/global
  await assertSucceeds(alice.collection("site_settings").doc("global").get());
  await assertSucceeds(alice.collection("packages").where("active", "==", true).get());
});

test("Posts, Comments, Messenger (denormalized participantIds), and HubItems parity", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext("charlie_303").firestore();
  const ts = nowPast();

  // Create public post
  await assertSucceeds(
    alice.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice Smith",
      postType: "text",
      text: "Hello real world #abotalal",
      privacy: "public",
      hashtags: ["abotalal"],
      userReactions: {},
      commentsCount: 0,
      sharesCount: 0,
      viewsCount: 0,
      pinned: false,
      boosted: false,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered list query succeeds; unfiltered fails
  await assertSucceeds(bob.collection("posts").where("privacy", "==", "public").get());
  await assertFails(bob.collection("posts").get());

  // Bob reacts to post
  await assertSucceeds(
    bob.collection("posts").doc("post_1").update({
      userReactions: { [BOB_UID]: "like" },
      updatedAt: nowPast(500),
    })
  );

  // Bob comments on post
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Bob",
      text: "Welcome!",
      visibility: "public",
      likedBy: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Conversation & messages between Alice and Bob
  await assertSucceeds(
    alice.collection("conversations").doc("conv_1").set({
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      title: "",
      groupChat: false,
      lastMessage: "Hi Bob",
      lastSenderId: ALICE_UID,
      typingUserIds: [],
      seenBy: [ALICE_UID],
      unreadFor: [BOB_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("conversations").doc("conv_1").collection("messages").doc("m_1").set({
      conversationId: "conv_1",
      senderId: ALICE_UID,
      senderName: "Alice",
      participantIds: [ALICE_UID, BOB_UID],
      text: "Hi Bob",
      voiceDurationSec: 0,
      reactions: {},
      deleted: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Charlie cannot read Alice & Bob's conversation or messages (direct get, unfiltered list, or querying Alice's messages)
  await assertFails(charlie.collection("conversations").doc("conv_1").get());
  await assertFails(charlie.collection("conversations").doc("conv_1").collection("messages").doc("m_1").get());
  await assertFails(charlie.collection("conversations").doc("conv_1").collection("messages").get());
  await assertFails(
    charlie.collection("conversations").doc("conv_1").collection("messages").where("participantIds", "array-contains", ALICE_UID).get()
  );

  // Bob CAN read conversation & messages with matching array-contains query
  await assertSucceeds(
    bob.collection("conversations").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bob.collection("conversations").doc("conv_1").collection("messages").where("participantIds", "array-contains", BOB_UID).get()
  );

  // HubItem (Job) + Private Job Application PII isolation
  await assertSucceeds(
    alice.collection("hub_items").doc("job_1").set({
      kind: "job",
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "Android Kotlin Developer",
      category: "Engineering",
      summary: "Build native Android apps",
      status: "active",
      pinned: false,
      viewsCount: 0,
      repliesCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bob.collection("hub_items").doc("job_1").collection("entries").doc("app_1").set({
      itemId: "job_1",
      itemOwnerId: ALICE_UID,
      userId: BOB_UID,
      userName: "Bob",
      entryType: "application",
      visibility: "private",
      text: "My resume & portfolio",
      status: "submitted",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Charlie cannot read Bob's private job application
  await assertFails(
    charlie.collection("hub_items").doc("job_1").collection("entries").doc("app_1").get()
  );
  // Alice (job owner) CAN read it
  await assertSucceeds(
    alice.collection("hub_items").doc("job_1").collection("entries").doc("app_1").get()
  );
});

test("ABOTALAL SiteSettings branding/wallet/screens & AdCampaign creative controls", async () => {
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const ts = nowPast();

  // Admin writes full ABOTALAL settings with fonts, colors, footer, wallet rules, screen toggles
  await assertSucceeds(
    realAdmin.collection("site_settings").doc("global").set({
      siteTitle: "ABOTALAL",
      siteTagline: "منصة التواصل العربية الذكية",
      footerText: "جميع الحقوق محفوظة - ابوطلال",
      fontFamilyKey: "cairo",
      primaryColorHex: "#1565C0",
      secondaryColorHex: "#D32F2F",
      backgroundColorHex: "#F4F7FC",
      surfaceColorHex: "#FFFFFF",
      currencySymbol: "$",
      maintenanceMode: false,
      pointsPerCurrency: 100,
      minWithdrawal: 10,
      transferFeePercent: 2.5,
      welcomeBonus: 5,
      storiesEnabled: true,
      friendSuggestionsEnabled: true,
      reactionsEnabled: true,
      updatedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // User creates rich AdCampaign (must start as pending)
  await assertSucceeds(
    alice.collection("ads_campaigns").doc("ad_1").set({
      ownerId: ALICE_UID,
      ownerName: "Alice",
      title: "ABOTALAL Luxury Launch",
      description: "Boost your brand across Feed & Reels",
      imageUrl: "https://example.com/ad.jpg",
      targetUrl: "https://example.com",
      ctaLabel: "تعرّف أكثر",
      targetAudience: "Saudi Arabia, UAE",
      durationDays: 14,
      budget: 50,
      placement: "feed",
      status: "pending",
      clicks: 0,
      views: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // User cannot self-approve a pending ad directly to active
  await assertFails(
    alice.collection("ads_campaigns").doc("ad_1").update({
      status: "active",
      updatedAt: nowPast(500),
    })
  );

  // Admin approves ad, then owner can pause/resume
  await assertSucceeds(
    realAdmin.collection("ads_campaigns").doc("ad_1").update({
      status: "active",
      updatedAt: nowPast(400),
    })
  );
  await assertSucceeds(
    alice.collection("ads_campaigns").doc("ad_1").update({
      status: "paused",
      updatedAt: nowPast(300),
    })
  );
  await assertSucceeds(
    alice.collection("ads_campaigns").doc("ad_1").update({
      status: "active",
      updatedAt: nowPast(200),
    })
  );
});

