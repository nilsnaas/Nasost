# NåsØst – Jaktkart & Eiendomsgrenser

Android-app (Kotlin / Jetpack Compose) for jaktlaget **NåsØst** i Drangedal, bygget med åpne kart- og eiendomsdata fra Kartverket og Meteorologisk institutt.

## Funksjoner

- **Bakgrunnskart:** Topografisk norgeskart, gråtonekart, turkart (`cache.kartverket.no`), **Terrengskygge (LiDAR DTM)** (`wms.hoyde-dtm` – `DTM:multiskyggerelieff`), samt flyfoto/satellitt med valgfrie **stedsnavn** (`wms.stedsnavnenkel`) og **høydekoter** (`wms.topo` – `kd_hoydekurver,kd_hoydepunkt`).
- **Skogsbilveier & traktorveier:** Viser både offisielle skogsbilveier/traktorveier fra Geonorge (`wms.traktorveg_skogsbilveger` – `skogsbilveg,traktorveg_sti`) og **LiDAR-detekterte traktorveier** (`app/src/main/assets/nasost_traktorveier_lidar.geojson`, fungerer 100 % offline).
- **Eiendomsgrenser (Matrikkel WMS):** Transparent overlegg fra `wms.geonorge.no/skwms1/wms.matrikkel` med brytere for eiendomsgrenser (`eiendomsgrense`), gnr/bnr-nummer (`eiendoms_id`) og grensepunkter (`grensepunkt`).
- **NåsØst jaktterreng (Drangedal 4016):** Fremhever teigene for `4016-7/5, 7/33, 7/34` (Nils) og `4016-7/6` (Gunnar) med egne brytere (lagret offline i `app/src/main/assets/nasost_jaktterreng.json`) og varsler med rødt banner og vibrasjon dersom du går utenfor terrenget.
- **Live GPS & eiendomsoppslag:** Viser hvilket gnr/bnr du står på via `api.kartverket.no/eiendom/v1/punkt` med offline-fallback mot lokale NåsØst-teiger, og lar deg trykke på kartet for å slå opp eiendom og teigpolygon. Kan skjules helt via *Vis posisjonslinje (Du står på…)* i Innstillinger.
- **Søk:** Søk etter stedsnavn, adresse (`ws.geonorge.no`) eller `gnr/bnr` (f.eks. `4016 7/5` eller `7/5`).
- **Jaktposter, skuddplass, vilt & sikkerhetssoner:**
  - Lagre *Jaktpost* (med valgfri 90° trygg skuddsektor), *Skuddplass* (med fluktretning-pil), *Observert vilt*, *Skutt vilt*, *Rovdyr / ulv*, *Sikkerhetssone* (150 m rød sone), *Grensepunkt*, *Observasjon* og *Parkering* med egne fargekodede ikoner og valgfrie navne-etiketter på kartet.
  - Synkroniser felles poster med laget i skyen (`Del poster i sky` / `Hent fra laget`), eksporter/importer `.json`, eller importer `.gpx`-spor fra Garmin Astro 320.
- **Avstandsmåler, høydeprofil, avstandsringer & kompass:** Mål avstand (`m`/`km`), kompassretning (`°`) og **høydemeter** (`moh.`, netto forskjell og stigning/fall `↗/↘` via Kartverkets 1 m DTM `ws.geonorge.no/hoydedata/v1/punkt`) mellom vilkårlige kartpunkter eller direkte mellom to valgte stedsnavn/poster (f.eks. *Dassen → Sveinsmyrane*). Slå på konsentriske avstandsringer (`75 m`–`400 m`), roter kartet etter kompass (*Heading-up*), se eget GPS-spor med gått distanse og høyde (moh.), og se målestokk rett på kartet.
- **Vind, værmelding, soltider & vitringskjegle (Yr / MET):** Viser vindretning, vindstyrke (`m/s`), temperatur, soloppgang/solnedgang (`sunrise/3.0`) og valgfri vitringskjegle (`350 m`) fra din posisjon.
- **Viltlogger (Sett vilt) & kvote-/fellingslogg:** Strukturert registrering av **Elg** (*Kalv, Fjordyr, Ungdyr, Ku, Spissokse, Okse*), **Hjort** (*Kalv, Spissbukk, Ung kolle, Voksen kolle, Bukk*) og **Rådyr** (*Kje, Ungdyr, Geit, Bukk*) med retning, antall, notat, bilde og automatisk deling i lag-chat, samt lagets kvote- og fellingslogg.
- **Sikkerhet & kryssild-varsel:** Sanntids kryssild-varsel dersom jegere befinner seg i skuddsektor eller 150 m sikkerhetssone, samt *Skutt / Hjelp* og *Ettersøk*-varsler.
- **Live posisjon, status, multi-hund (Traccar) & chat (Cloudflare Worker + KV):** Valgfri posisjonsdeling i forgrunnstjeneste (**Foreground GPS** med skjermen av på post) med jegerstatus (*På post*, *Går på los*, *Pause / ferdig*), **sporing av flere hunder samtidig** via Traccar 4G med los-indikator, og lag-chat (7 dagers historikk, bilde fra mobilkamera med fullskjerm/rotering, varsel ved ny melding og admin-tømming).
- **Detaljerte stedsnavn & eget kartarbeid:** 350 lokale stedsnavn (`nasost_stedsnavn.json`) fra Kartverket og papirkart rundt NåsØst (inkludert nord-vest). Trykk på et navn for å flytte det (dra-og-slipp på Web/iPhone, *Flytt på kart* på Android), endre navn eller slette duplikater. Nye navn legges inn via **Lag post/Stedsnavn**, og hele listen kan synkes med laget (**Del navn (sky)** / **Hent fra laget** med bekreftelse) eller eksporteres/importeres som `.json` og `.gpx`. Egen **Oppdater**-knapp laster endringer uten omstart.
- **3D-terrengvisning (MapLibre GL JS + Mapterhorn & 1 m LiDAR):** Egen **`3D`**-knapp både i Android-appen og på Web/iPhone (`docs/3d.html`) med ekte 3D-tilting (`pitch`), himmel/horisont, Esri-flyfoto eller Kartverket Topo/Gråtone, skarpe stående vektor-stedsnavn, **Terreng: Av / Dempet / Kun grense** (starter med *Terreng: Av* og *Traktorveier* av som standard), samt lagrede jaktposter, traktorveier og teiggrenser (`7/5, 7/33, 7/34` og `7/6`) oppå Mapterhorn (sømløs horisont) eller lokal 1 m LiDAR-høydemodell (offline).
- **Mørk cockpit-GUI, hanske-, regn- og nattmodus:** Gjennomført mørkt skogsgrønt cockpit-tema (`#101812`, `#18231B`, `#4ADE80`, `#F97316`) på HUD, ark og dialoger. Velg mellom **Mørkegrønn HUD (Fullskjerm)** og **Aktiv Jaktmodus (Telemetri / Delt skjerm)** med kompass, grensemåler, lagstatus og hurtigknapper. Støtte for **hanskemodus** (store trykkflater), **regn-/skjermlås** (hindrer feiltrykk i regnvær) og **natt-/skumringsmodus** (rødt OLED-filter). Alle layout- og kartvalg lagres automatisk mellom oppstarter. Typografi bruker **Plus Jakarta Sans** lokalt i appen.
- **Offline-kart & innstillinger:** Last ned kartutsnitt (zoom 12–16) til lokal cache. Egen **Innstillinger**-knapp for *Vis live-data*, *Vis posisjonslinje (Du står på…)*, *Vis terrengstatus (innenfor/utenfor)*, terrengvarsel (vibrasjon), *Varsle ved ny lag-melding*, batterisparing på post, hanskemodus, regnlås og nattmodus.
- **iPhone / Web-versjon (PWA v14):** I mappen `docs/` ligger en komplett nettløsning for iPhone-jegere (GitHub Pages: `https://nilsnaas.github.io/Nasost/` og `3d.html`) med mørk cockpit-GUI, min. 44×44 px berøringsflater, **Logg sett vilt** (Elg/Hjort/Rådyr med deling til chat), `localStorage`-lagring av kartlag/innstillinger, låst stedsnavn-flytting (*Rediger stedsnavn*), søk på `gnr/bnr` + lokale navn/poster, lagkamerat-status og posisjonsalder, strømsparende polling ved skjult fane, Kartverket-kart, LiDAR-traktorveier, 350 stedsnavn, avstand- og høydemeterberegning, 3D-terrengvisning med bevart kartposisjon, Yr-vær + soltider (`sunrise/3.0`) og Cloudflare Worker-synk/chat.

## Bruksanvisning for iPhone-brukere

### Hva er NåsØst Jaktkart?
Eg holder på med å lage ein egen versjon av Wehunt for jaktlaget, tilpasset vårt eget terreng med lokale teiger, traktorveier og stedsnavn. Android-versjonen ligger på Google Play så der er det egen app. Eg kan lage egen app til iPhone også hvis det viser seg at den blir brukt, men enn så lenge bruker iPhone-jegere nettversjonen rett i Safari. Bikkja kommer også inn på kartet etterhvert.

### Steg for steg på iPhone
1. **Åpne i Safari:** Gå til `https://nilsnaas.github.io/Nasost/` i Safari (ikke via meldingsapp-visning).
2. **Legg til på Hjem-skjerm:** Trykk på **Del**-ikonet nederst i Safari (firkant med pil opp), rull litt ned og velg **Legg til på Hjem-skjerm** → **Legg til**. Da får du et eget ikon på skjermen som åpner kartet i fullskjerm som en vanlig app.
3. **Tillat GPS:** Når appen spør om stedstjenester, velg **Tillat mens appen brukes**, så ser du hvor du står, hvilket gnr/bnr du er på og om du er innenfor jaktterrenget (`7/5, 7/33, 7/34` eller `7/6`).
4. **Koble deg til jaktlaget:** Trykk på **Jaktlag** nederst → skriv inn navnet ditt og lagkoden du har fått → slå på **Del posisjon med laget** → trykk **Lagre**. Nå ser du de andre jegerne, lag-chatten og kan sende *Skutt / Hjelp* eller *Ettersøk*.
5. **Legg til poster og stedsnavn:** Trykk på **`+`** nederst i midten for å åpne **Lag post/Stedsnavn**. Velg type (*Jaktpost*, *Skuddplass*, *Stedsnavn* osv.) og lagre. Eksisterende stedsnavn kan dras rett på plass med fingeren på kartet.
6. **Del og oppdater stedsnavn:** Åpne **Kartlag** → **Gå gjennom, slett duplikater & eksporter stedsnavn**. Der kan du trykke **Hent fra laget (sky)**, **Del til laget (sky)** eller **Oppdater** for å få siste nytt uten å starte appen på nytt.
7. **Se terrenget i 3D:** Trykk på **`3D`**-knappen til høyre på kartet for å vippe kartet i 3D over flyfoto eller topokart med to fingre.

## Bygging

- **Versjon:** `3.28` (`versionCode = 49`)
- **Pakkenavn (`applicationId`):** `no.nils.nasost`
- **Minimum / Target SDK:** Android 8.0 (API 26) / API 36

```bash
# Bygg debug-APK
./gradlew assembleDebug

# Bygg signert Google Play-bundle (.aab) – krever keystore.properties
./gradlew bundleRelease
```

## Datakilder & lisens

- Kart- og eiendomsdata: © Kartverket / Geonorge (CC BY 4.0)
- Værdata: © Meteorologisk institutt (`api.met.no`)
