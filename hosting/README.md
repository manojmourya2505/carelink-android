# CareLink partner web page

The same page is bundled in the app (`app/src/main/assets/web/index.html`), so the app works with no hosting.
To host it online:

## Firebase Hosting (you already use it for your portfolio)

```bash
cd hosting
firebase login
firebase init hosting      # choose/create a project, public dir = public, single-page app = No, don't overwrite index.html
firebase deploy --only hosting
```

Then copy the Hosting URL (for example `https://carelink-demo.web.app/`) into
`WebContent.HOSTED_URL` in `HealthRecordScreen.kt` and run the app again.

## GitHub Pages (alternative)

Push `hosting/public/index.html` to a repo, then Settings > Pages > Deploy from branch.
