# Setup login kode aktivasi RrTube

1. The Firebase Android app is registered in the `rrtube-transpose` project with package ID `com.example.transpose`; `app/google-services.json` supplies its public client configuration.
2. Enable **Authentication → Sign-in method → Anonymous**. The app uses anonymous Firebase Auth so Firestore can reject unauthenticated reads.
3. Create a **Cloud Firestore** database. Deploy the repository's `firestore.rules` from the Firestore Rules tab.
4. Add documents to the `activationCodes` collection. Use a randomly generated code with at least 12 characters as the document ID and set `active` to boolean `true`. Optionally set `expiresAt` to a Firestore timestamp. Do not use sequential or guessable codes.
5. To revoke access, change `active` to `false` or delete the document. To move a code to another installation, remove its `boundTo` field in the Firebase Console first.

The app requests only the document whose ID is the entered code. Firestore rules deny listing the collection and all client writes except the first device binding: the existing active license can set `boundTo` to the signed-in anonymous Firebase UID once. Later reads are accepted only for that same UID. The project owner must keep the Rules tab deployed with these rules before distributing a build.

Device binding is per app installation's anonymous Firebase account, not a hardware serial number. Clearing app data or reinstalling can create a new anonymous account and will require an administrator to clear `boundTo` in Firestore before the code can be used again.

The standard GitHub Actions build consumes `app/google-services.json` directly. The Firebase client configuration is public app metadata; do not put service account credentials in the Android app or repository.
