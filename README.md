# AURA

**Arhaan's Unified Responsive Assistant**  
*Beyond Intelligence. Into Presence.*

AURA is a software-first household assistant concept. This repository currently contains the **PWA interface foundation**, not a complete AI assistant.

## Included in this build

- Responsive dashboard for desktop and Android-sized screens
- Study, Talk, Focus, Music and AURA Connect module entry points
- Profile and Settings placeholder dialogs
- Local date, time and time-of-day greeting
- Online/offline demo status indicator
- PWA manifest and install prompt support where the browser supports it
- Service-worker app-shell caching
- App icons and accessible touch/keyboard focus states

## Not implemented yet

- AI chat or an AI provider connection
- Microphone input, wake phrase or text-to-speech
- Real Study quizzes, Focus timers or reminders
- Spotify playback or live integrations
- Household accounts, PIN authentication or private spaces
- Backend, database, approved memories or server-side permissions

Do not enter private or sensitive information. The current interface has no account system or private-data protection.

## Run locally

Service workers and PWA installation require `localhost` or HTTPS. With Python installed, run:

```bash
python -m http.server 8000
```

Then visit `http://localhost:8000`.

## Deploy preview

This is a static site. It can be deployed to a static host such as Cloudflare Pages by connecting the Git repository or uploading the contents of this folder. Verify the deployed URL over HTTPS before testing installation and offline caching.

## Project principles

- Software first, hardware later
- Preserve working features and make changes in small stages
- Never put API keys or secrets in frontend files
- Treat module placeholders as planned, not completed features
- Test security and backend authorisation before handling household data

Created by **Arhaan Khan**.
