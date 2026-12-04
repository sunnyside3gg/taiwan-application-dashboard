TAIWAN APPLICATION PROGRESS — HOME-SCREEN WEB APP STARTER

WHAT THIS IS
A small installable web app (PWA) for Android and iPad. It reads a CSV feed from a separate Google Sheets tab and displays your progress.

IMPORTANT LIMITATIONS
- This package is a starter, not a hosted app. It must be deployed to an HTTPS host (for example, GitHub Pages).
- Google Drive/Sheets direct account access is not connected in this ChatGPT workspace. The Google Drive connector was not available to connect here.
- The app uses a published CSV feed. Publish ONLY the "Widget Feed" tab, never the Requirements or Budget tabs. Published data may be accessible to anyone with the link / according to Google's publish settings. Keep it to non-sensitive counts and generic milestone labels.
- Refresh is manual in this starter. It does not provide guaranteed real-time background updates or native widget refresh behavior.

SETUP OVERVIEW
1. Upload Taiwan_Application_Google_Sheets_Starter.xlsx to Google Drive.
2. Open it with Google Sheets and convert/save it as a Google spreadsheet.
3. In Google Sheets, use File > Share > Publish to web. Select ONLY the "Widget Feed" sheet and CSV format. Review the visibility warning before publishing.
4. Copy the published CSV URL.
5. Open app.js and replace PASTE_PUBLISHED_WIDGET_FEED_CSV_URL_HERE with that URL.
6. Deploy this folder to an HTTPS static host.
7. Android: open the deployed URL in Chrome > menu > Add to Home screen / Install app.
8. iPad: open the deployed URL in Safari > Share > Add to Home Screen.

The Widget Feed tab uses formulas linked to the Requirements tab. Change statuses in Requirements; the feed recalculates in Google Sheets. Open the app and tap Refresh progress to fetch the latest values.

Do not put passport numbers, SSS numbers, passwords, authentication codes, identity scans, private contact details or detailed financial data in the published feed.
