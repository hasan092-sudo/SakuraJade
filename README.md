# Sakura & Jade — Japan–China Real-Size Open World

Original Android open-world game (not a website). Two playable countries:
**Japan 12.0 × 9.0 km** and **China 14.0 × 10.0 km** of playable world.
Real size everywhere: **1 unit = 1 metre** — eye 1.65 m, doors 2.1 m, floors 3 m,
car 4.6 × 1.8 × 1.45 m, lane 3.5 m, speeds in real km/h, distances in m/km.
Country geography is compressed to fit a phone (stated in the in-game map legend);
every object, building and speed is real-size.

## What's inside
- 13 regions per country: Tokyo neon, Mt. Fuji, Kyoto, Osaka, Hokkaido snow, Okinawa,
  seaside town (train crossing, cafe, post office, harbour, hill viewpoint) — Beijing +
  Great Wall, Shanghai Bund, Xi'an, Chengdu pandas, Zhangjiajie pillars, Guilin karst,
  Hong Kong, Harbin ice, Dunhuang desert, Tibet sky roads, and more.
- Story: 12 authored chapters per country (24 total) with named characters + dialogue.
- 338 missions (169 per country): race, delivery, taxi, photo, train, boat, rescue,
  drift, time trial, collectibles, side stories, courier — completion % per country.
- Walk (1st/3rd person), run, jump, climb, swim; drive 6 cars (buy/paint/tune/repair,
  fuel, damage); bicycle/motorcycle; ride trains; harbour boats; aircraft + helicopters
  with airports/runways, fly Japan ↔ China.
- Enter EVERY building: procedural unique interiors (houses, apartments, offices, hotels,
  schools, hospitals, stations) + malls (4 floors, escalators, shop fronts), car showrooms,
  clothing/food/electronics shops, banks, police, property buying, loot, occupants.
- Two playable leads (Ren/Mio) with switching, partner follow/call/text, hold hands,
  relationship levels; six-star wanted + police chase/search perimeter, robberies,
  car theft/fencing, karma; weapon wheel, cover, slow-mo, trunk storage.
- Animals (cat, dog, deer, Chengdu pandas, bird flocks) + 172-species log; day–night,
  seasons, rain/snow/fog/typhoon, falling petals, wind sway, flags, waterfalls.
- In-game phone: map, missions, story, garage, jobs, airport taxi, banking, social,
  news, ride-hail, real estate, radio, animal log, multiplayer.
- Drone mode while driving/walking/flying: free-fly + follow-car tracking, height
  controls, photo + video, battery HUD, return-to-car.
- Video recording: MediaProjection + hardware encoder, 720p/1080p/1440p/4K and
  30/60/120 fps targets, honestly clamped to the phone encoder's real capability
  (file name/metadata show the true rate — never a fake 4K120 label). Saved to gallery,
  share/download button.
- Multiplayer with friends: Host Server on your phone, join by LAN discovery or room
  code/direct IP, synced players/vehicles, chat, voice-chat toggle, host controls
  (weather/time, shared mission, kick), player list. LAN/same Wi-Fi free; internet
  needs port-forward/VPN (no paid central server or account).
- Activities: basketball, gym, MMA, kayaking, jet ski, scuba, surfing, parasail,
  base jump, dirt bike, pool, fishing, races, dancing, cinema, salon, restoration…
- Offline, save on device, English UI, in-app update box + notification, one-tap
  download/install from GitHub Releases (sole Latest).

## Controls
Left joystick walk/steer • drag right side to look • pedals + steer while driving/flying •
Interact near doors/cafe/post/garage/station/harbour/airport • Phone button for everything else.

## Honest limits
Procedural OpenGL ES graphics on a phone — not console/PC AAA (GTA VI / Forza Horizon 6 /
MSFS 2024 are the detail bar we aimed at, not a claim of equality). Interiors, missions
beyond the 24 story chapters, animals and sounds are procedural. Phone-to-phone
multiplayer and recording rates need field confirmation on the target phone.

## Build
`./build.sh` — unit tests, no-dead-options check, signed release APK.
Package `com.shahriar.sakurajade`, min Android 8 (API 26).
