# Taiwan Progress Widget (Android)

A simple Android home-screen widget that reads the published Google Sheets `Widget Feed` CSV and displays application progress, requirement counts, and the next milestone.

## Build the APK using GitHub Actions

1. Create a new GitHub repository (or use a separate folder/repository for this app).
2. Upload the **contents** of this folder to the repository root, including the `.github` folder.
3. Open the repository's **Actions** tab. The workflow named **Build Taiwan Progress APK** should run automatically after the first push. If needed, select it and click **Run workflow**.
4. When it finishes, open the workflow run, scroll to **Artifacts**, and download `Taiwan-Progress-Widget-APK`.
5. Extract the downloaded ZIP on your phone and install `app-debug.apk`. Android may ask you to allow installation from that source.
6. Long-press the Xiaomi home screen → Widgets → Taiwan Progress → drag it onto the home screen.

## Notes
- The app reads the public CSV URL embedded in `ProgressWidgetProvider.java`.
- The widget refreshes when added and approximately every 30 minutes (Android controls exact timing). Tap **Refresh** for an immediate update.
- The published sheet must remain publicly readable. Do not put passport numbers, SSS numbers, or other sensitive personal data in the public Widget Feed.
- This project source is provided for building. It has not been compiled or tested on a physical Xiaomi 14T in this environment.
