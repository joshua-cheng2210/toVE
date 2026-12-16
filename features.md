# toVE: product description

An Android home-screen widget (Google Pixel 8) that answers one question at a glance:

> **Do I leave now, or wait for the next train?**

Trip: my apartment → bike → **Prospect Park Station** → Green Line → **Downtown St Paul**.
There's no fixed departure time. I check my phone whenever I'm thinking about heading out.

## Goals
- Show the next train I can still catch, and when I need to leave to catch it.
- Show the "or wait" option: the train after that one.
- Use real-time train data when available.

## Non-goals (for now)
- Return trip. There's no transit for the second half of my journey, so it isn't needed.
- Notifications. I have no set leave time, so there's no clear trigger. Revisit later.
- Maps or live directions. My bike route never changes.
- Publishing to the Play Store. This is for my phone only.

## Timing math
```
leave_by = train_departure − (5 min get ready + 5 min bike + 1–2 min platform buffer)
```
- All of these numbers are settings, not hard-coded, so I can tune them after real use.
- Skip any train whose `leave_by` has already passed. Never show a train I can't make.

## UI
- Shows clock times ("leave by 8:19"), not countdowns. Clock times stay correct between refreshes.
- Color = how much time is left before `leave_by`. It describes the trains, not me
  (the widget can't know whether I've left yet, and doesn't need to).

```
🟢  leave by 8:31   (15+ min away — relax)
🟡  leave by 8:19   (under 5 min — start wrapping up)
🔴  LEAVE NOW       (leave-by is now; next train is the fallback)
```
- Color cutoffs (15 min / 5 min) are settings too.
- Second line: "or wait → leave 8:31 for the 8:36 train"
- Small "updated 8:15" so I know how fresh the data is.
- Maybe: a marker for scheduled-only times (`actual: false`), since those are less reliable than live ones.
- Refresh button / tap anywhere to refresh.

Rough layout:
```
┌──────────────────────────────┐
│ 🚲 LEAVE NOW                  │
│ catches the 8:24 train        │
│ ──────────────────────────── │
│ or wait → leave 8:31          │
│          for the 8:36 train   │
│                  updated 8:15 │
└──────────────────────────────┘
```

## Data source: Metro Transit NexTrip API
- Free, and no API key was needed when I tested it in the browser.
- Endpoint: `https://svc.metrotransit.org/nextrip/56004`
  (same as `nextrip/902/0/PSPK`: route 902 = Green Line, direction 0 = eastbound toward St Paul, PSPK = Prospect Park)
- Docs: svc.metrotransit.org (Swagger page)
- Sample response saved in `query.json`.
- Fields I need from each item in `departures[]`:
  - `departure_time`: Unix timestamp in seconds. **Calculate with this.**
  - `actual`: `true` = live tracked, `false` = scheduled only
- Ignore `departure_text`. It's display text in mixed formats ("3 Min" vs "6:34").
- Maybe later: `alerts[]` for service disruptions.

## Refreshing
- Android limits automatic widget updates (every 30 min by default, every ~15 min with WorkManager).
- Main refresh: **when I tap the widget.** This can happen immediately.
- Background refresh only during my usual window, to save battery: **4pm–8pm** (days TBD).

## Tech stack
- **Kotlin + Jetpack Glance** for the widget UI. Glance is Google's current widget toolkit.
- Kotlin HTTP client + JSON library for the NexTrip call (picked during planning).
- WorkManager for background refresh.
- No backend. The phone calls NexTrip directly.
- Android Studio for build/run/debug; VS Code for notes.

### Approaches considered
| Option | Verdict |
|---|---|
| Kotlin + Jetpack Glance | **Picked.** The modern standard, built-in tap-to-refresh, skills carry over to regular Android apps |
| Kotlin + classic XML widgets | Lots of tutorials, but an older approach with more repetitive code |
| Flutter / React Native | Widgets still need native code, so I'd learn two systems |
| No-code (KWGT + Tasker) | Fast, but doesn't relearn software building, which is the point |
| Google Maps Routes API for data | Answers directions, not "next train at this stop"; needs a card-linked billing account |

## Open questions
- Background refresh days: "Sunday to Monday" means every day. Is that right, or did I mean weekdays?
- Red: does it mean "LEAVE NOW" (the sketch) or "impossible to catch" (my earlier note)?
  The current design never shows an impossible train, so red = leave now.
- Platform buffer: 1 or 2 minutes?
