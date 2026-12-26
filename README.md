![Twin Empires: Neon Dynasty](screenshots/04-logo-banner.png)

# Twin Empires: Neon Dynasty — Sakura & Jade — Japan–China Real-Size Open World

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
- Water everywhere: sea, rivers (current), lakes, ponds, pools, harbour — wading
  slowdown by depth, swimming strokes, diving with breath meter, underwater fog/light
  rays/caustics, fish schools, seaweed/coral, sunken wreck + treasure, climb out onto
  banks/docks/boats/jet ski, wet clothes dripping, waves/currents/typhoon surf,
  rain ripples, fresnel reflections. Both leads swim.
- Detail Audit screen (Settings/Phone): self-audited checklist vs GTA VI + Forza
  Horizon 6 + MSFS 2024 — selfie camera, skydiving+parachute, Ferris wheel ride,
  construction cranes/workers, beach bars, house deck/grill/fish tank/sliding doors,
  elevator/lobby/reception, multi-level supercar garage, panther/crocodile/dolphins/
  turtle encounters, fishing mini-game, close-up faces/hair/clothing.
- Image quality settings: AI-upscale-style render scale (50–125%), frame pacing
  30/60/120, sharpening, HDR-like colour, ray-traced-look reflections — honest
  labels, no fake DLSS/RT/HDR branding.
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

## v3.0.0 — Big Asset Pack + 4K/120fps
- Base APK + 3 downloadable asset packs (in-game downloader in Settings → More:
  size/progress/resume/SHA-256 checksum): **Textures 4K + Sky HDR** (24 Poly Haven
  CC0 PBR materials, diffuse+normal+roughness, day/dusk/night HDR sky),
  **Models** (24 Poly Haven CC0 glTF: trees, lamps, benches, rocks, lanterns,
  furniture, covered car…), **Ambient Audio** (10 original procedural loops).
  Every MB is real assets — no padding. See `ASSETS.md` for sources/licences.
- Graphics settings: modes Auto (dynamic) / Performance 120fps / Quality 4K /
  **4K + 120fps** / Custom; render resolution up to **3840×2160 supersampled**,
  frame-rate targets 30/60/90/120, dynamic resolution scaling, VSync/frame
  pacing, FPS counter + frame-time graph, thermal-aware auto-drop with notice.
  Settings/HUD always show the **actual** rendered resolution + fps live —
  sustained 4K120 depends on the phone GPU/heat, never fake-labelled.
- Renderer: OpenGL ES 3 texture arrays (2K diffuse / 1K normal+roughness),
  HDR sky panoramas, glTF model instancing with distance culling, ridged
  mountain meshes (Fuji/Tibet/Guilin/Zhangjiajie), brighter night (moonlight,
  lamp pools, neon, lit windows), varied facades/roofs/signs/balconies/AC/pipes,
  grass tufts/paths, shoreline foam, shadows, bloom, ACES.

## Controls
Left joystick walk/steer • drag right side to look • pedals + steer while driving/flying •
Interact near doors/cafe/post/garage/station/harbour/airport • Phone button for everything else.

## Changelog
- v1.1.0: HUD diagram-zone redesign (no overlap/clipping), premium title/logo,
  rendering upgrade (sky/sun god rays, facades, road paint, detailed cars/trees),
  full water system (swim/dive/underwater/climb-out/jet ski), Detail Audit screen
  + selfie/skydive/Ferris/construction/fishing/encounters, image-quality settings.
- v1.0.0: first release (deleted, sole Latest policy).

## Honest limits
Procedural OpenGL ES graphics on a phone — not console/PC AAA (GTA VI / Forza Horizon 6 /
MSFS 2024 are the detail bar we aimed at, not a claim of equality). Interiors, missions
beyond the 24 story chapters, animals and sounds are procedural. Phone-to-phone
multiplayer and recording rates need field confirmation on the target phone.

## Build
`./build.sh` — unit tests, no-dead-options check, signed release APK.
Package `com.shahriar.sakurajade`, min Android 8 (API 26).

## v2.0.0 — graphics overhaul + sea travel + passport + secrets
- OpenGL ES 3 renderer: CC0 texture atlas (Poly Haven, see assets/TEXTURES.md),
  PBR-ish lighting, directional shadow mapping (PCF), sky dome with sun/clouds/stars/moon,
  HDR-ish bloom + ACES tonemap + grade/vignette, height fog, fresnel water, lit windows.
  Live 3D title backdrop. Screenshots in `screenshots/` are actual game geometry/shaders
  rendered off-device (labelled capture method), not phone screenshots.
- **Sea travel:** Japan and China are joined by ~800 km of sea (never side by side).
  Ferry/cruise/cargo routes (Shanghai↔Nagasaki, Qingdao↔Shimonoseki, Hong Kong↔Okinawa),
  undersea tunnel train, plane/helicopter. Ticket → immigration/customs → boarding →
  cabin/deck walk-around → island-stop waters → arrival stamp. Compressed voyage time,
  honestly labelled. Dolphins, seabirds, wake, storm foam, deck fishing, save mid-voyage,
  friends on the same ship via host server.
- **Passport + immigration + tax (real-life style):** apply at Passport Office (form →
  photo/fee → verification → collect), passport number/expiry/renewal, Japan/China visas,
  entry stamps, partner passport. Immigration refuses travel for: no/expired passport,
  no visa, open criminal case, unpaid tax/fines, travel ban, 3+ wanted stars, contraband —
  each refusal states the fix (pay tax/fines, lawyer/court clears case, renew, wait out ban).
  Tax notices accrue on sleep from income/property/vehicles.
- **Secrets:** 12 secret places (cave shrine, abandoned station, summit hut, rooftop garden,
  sunken ship, secret island, locked vault, sky cave, bunker, hidden temple, ice cellar,
  secret lagoon) — unmarked until discovered, each unlocks a secret mission; collectible
  tracker + clues in Phone → Secrets. Mission tiers labelled SMALL / MEDIUM / BIG.
- Honest limits: compressed geography; procedural phone graphics (not Unreal/GTA VI);
  recording clamps to real encoder capability; multiplayer LAN/room-code (internet needs
  port-forward/VPN, no paid server). Phone FPS/premium feel await on-device confirmation.
