# Firebase setup (10 minutes) — enables the real web-service mode

The app already contains all Firebase code (Authentication + Cloud Firestore).
It builds and runs in *local demo mode* until you add your own Firebase
configuration file. To switch on the cloud database:

1. Go to https://console.firebase.google.com and create a project,
   e.g. `fitzone-gym`.
2. In the project, use **Add app → Android**. Package name (must match exactly):
   `com.ahmedalmaini.leadergym`
3. Download **`google-services.json`** and save it as:
   `FitZone-Gym-App/app/google-services.json`
   (the build applies the Google Services plugin only when this file exists;
   it is listed in `.gitignore` — do not commit API keys publicly).
4. In **Build → Authentication**: enable the **Email/Password** sign-in provider.
5. In **Build → Cloud Firestore Database**: create the database
   (start in test mode for the class demo). Collections used by the app are
   created automatically on first use: `users` (profiles/roles) and
   `members` (member records).
6. Back in Android Studio, click **Sync Project with Gradle Files**, then Run.
   The Login screen should now show:
   *Data mode: Firebase cloud (Authentication + Firestore)*.

## Firestore data model
- `users/{uid}`: `uid, fullName, email, phone, role (Admin|Member)`
- `members/{memberId}`: `id, fullName, phone, email, gender, plan, trainer,
  startDate, months, planPrice, discountPercent, discountAmount, vatAmount,
  total, paid, remaining, renewalDate, createdAt`
