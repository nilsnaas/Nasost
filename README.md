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
- **Avstandsmåler, avstandsringer, kompass & turstatistikk:** Mål avstand i meter/km og retning i grader, slå på konsentriske avstandsringer (`75 m`, `150 m`, `300 m`, `400 m`), roter kartet etter kompass (*Heading-up*), se eget GPS-spor med gått distanse og høyde (moh.), og se målestokk rett på kartet.
- **Vind, værmelding, soltider & vitringskjegle (Yr / MET):** Viser vindretning, vindstyrke (`m/s`), temperatur, soloppgang/solnedgang (`sunrise/3.0`) og valgfri vitringskjegle (`350 m`) fra din posisjon.
- **Live posisjon, status, hund (Traccar) & chat (Cloudflare Worker + KV):** Valgfri posisjonsdeling med jegerstatus (*På post*, *Går på los*, *Pause / ferdig*), 1-trykks *Skutt / Hjelp* og *Ettersøk*-varsel (med mulighet for sletting direkte fra kart, hurtigmeny eller poster-liste), Traccar 4G-hundesporing med los-indikator, og lag-chat (7 dagers historikk, bilde fra mobilkamera med fullskjerm/rotering, varsel ved ny melding og admin-tømming).
- **3D-terrengvisning (MapLibre GL JS + Mapterhorn & 1 m LiDAR):** Egen **`3D`**-knapp både i Android-appen og på Web/iPhone (`docs/3d.html`) med ekte 3D-tilting (`pitch`), himmel/horisont, Esri-flyfoto eller Kartverket Topo/Gråtone, valgfrie **stedsnavn** (`wms.stedsnavnenkel`), **Uthev terreng**-knapp med glødende ytterkant, samt lagrede jaktposter, traktorveier og teiggrenser (`7/5, 7/33, 7/34` og `7/6`) oppå Mapterhorn (sømløs horisont) eller lokal 1 m LiDAR-høydemodell (offline).
- **To skjermlayout & automatisk lagring:** Velg mellom **Mørkegrønn HUD (Fullskjerm)** og **Aktiv Jaktmodus (Telemetri / Delt skjerm)** med kompass, grensemåler, lagstatus og hurtigknapper i Innstillinger. Alle layout- og kartvalg lagres automatisk mellom oppstarter. Typografi bruker **Plus Jakarta Sans** lokalt i appen.
- **Offline-kart & innstillinger:** Last ned kartutsnitt (zoom 12–16) til lokal cache. Egen **Innstillinger**-knapp for *Vis live-data*, *Vis posisjonslinje (Du står på…)*, *Vis terrengstatus (innenfor/utenfor)*, terrengvarsel (vibrasjon), *Varsle ved ny lag-melding*, batterisparing på post og rødt skumringsfilter.
- **iPhone / Web-versjon (PWA v4):** I mappen `docs/` ligger en komplett nettløsning for iPhone-jegere (GitHub Pages: `https://nilsnaas.github.io/Nasost/` og `3d.html`), som deler Kartverket-kart, LiDAR-traktorveier, 3D-terrengvisning, Yr-vær + soltider (`sunrise/3.0`), Cloudflare Worker-synk/chat, felles sky-poster, jegerstatus, *Skutt / Hjelp* & *Ettersøk*-varsler, 150 m sikkerhetssirkler, 90° trygg skuddsektor, fluktretning-pil på skuddplass og teig-fallback med Android-appen.

## Bygging

- **Versjon:** `3.10` (`versionCode = 31`)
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
