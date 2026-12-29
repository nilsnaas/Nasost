# NåsØst – Jaktkart & Eiendomsgrenser

Android-app (Kotlin / Jetpack Compose) for jaktlaget **NåsØst** i Drangedal, bygget med åpne kart- og eiendomsdata fra Kartverket og Meteorologisk institutt.

## Funksjoner

- **Bakgrunnskart:** Topografisk norgeskart, gråtonekart og turkart fra Kartverket (`cache.kartverket.no`), samt flyfoto/satellitt med valgfrie **stedsnavn** (`wms.stedsnavnenkel`) og **høydekoter** (`wms.topo` – `kd_hoydekurver,kd_hoydepunkt`).
- **Eiendomsgrenser (Matrikkel WMS):** Transparent overlegg fra `wms.geonorge.no/skwms1/wms.matrikkel` med brytere for eiendomsgrenser (`eiendomsgrense`), gnr/bnr-nummer (`eiendoms_id`) og grensepunkter (`grensepunkt`).
- **NåsØst jaktterreng (Drangedal 4016):** Fremhever teigene for `4016-7/5`, `4016-7/6`, `4016-7/33` og `4016-7/34` (lagret offline i `app/src/main/assets/nasost_jaktterreng.json`) og varsler med rødt banner og vibrasjon dersom du går utenfor terrenget.
- **Live GPS & eiendomsoppslag:** Viser hvilket gnr/bnr du står på via `api.kartverket.no/eiendom/v1/punkt`, og lar deg trykke på kartet for å slå opp eiendom og teigpolygon.
- **Søk:** Søk etter stedsnavn, adresse (`ws.geonorge.no`) eller `gnr/bnr` (f.eks. `4016 7/5` eller `7/5`).
- **Jaktposter, skuddplass & sikkerhetssoner:**
  - Lagre *Jaktpost* (med valgfri 90° trygg skuddsektor), *Skuddplass* (med fluktretning-pil), *Sikkerhetssone* (150 m rød sone), *Grensepunkt*, *Observasjon* og *Parkering*.
  - Eksporter og importer poster som `.json`-fil for enkel deling med jaktlaget.
- **Avstandsmåler & kompasspeiling:** Mål avstand i meter/km og retning i grader mellom punkter eller fra din GPS-posisjon.
- **Vind & vær (Yr / MET):** Viser vindretning, vindstyrke (`m/s`) og temperatur fra `api.met.no`.
- **Live posisjon for jaktlaget:** Valgfri posisjonsdeling med felles lagkode via `ntfy.sh`.
- **Offline-kart & innstillinger:** Last ned kartutsnitt (zoom 12–16) til lokal cache. Egen **Innstillinger**-knapp for terrengvarsel (vibrasjon), batterisparing på post og rødt skumringsfilter.

## Bygging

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
