# Setup login kode aktivasi RrTube

1. The Firebase Android app is registered in the `rrtube-transpose` project with package ID `com.example.transpose`; `app/google-services.json` supplies its public client configuration.
2. Enable **Authentication → Sign-in method → Anonymous**. The app uses anonymous Firebase Auth so Firestore can reject unauthenticated reads.
3. Create a **Cloud Firestore** database. Deploy the repository's `firestore.rules` from the Firestore Rules tab.
4. Add documents to the `activationCodes` collection. Use a randomly generated code with at least 12 characters as the document ID and set `active` to boolean `true`. Optionally set `expiresAt` to a Firestore timestamp. Do not use sequential or guessable codes.
5. To revoke access, change `active` to `false` or delete the document.

The app requests only the document whose ID is the entered code. Firestore rules deny listing the collection and deny all writes from app clients. The project owner must keep the Rules tab deployed with these rules before distributing a build.

The standard GitHub Actions build consumes `app/google-services.json` directly. The Firebase client configuration is public app metadata; do not put service account credentials in the Android app or repository.
