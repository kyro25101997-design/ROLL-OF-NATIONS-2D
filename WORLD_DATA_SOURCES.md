# World Data Sources and Coverage

Snapshot compiled: 2027-01-01  
Playable core country set: 195 (193 UN Member States + State of Palestine + Holy See).

## Included country baseline

- Government type, head of state, head of government, political parties, administrative divisions, legislature, latest listed election date, military branches, personnel-strength descriptions, expenditure descriptions, equipment summaries, service-age rules and deployment summaries: CIA *World Factbook* final edition (data edition 2026-01-22), redistributed by [factbook/factbook.json](https://github.com/factbook/factbook.json). The Factbook is a US Government public-domain work; the JSON packaging is CC0-1.0. Attribution and snapshot date are retained in each record. See `licenses/FACTBOOK-CC0-LICENSE.md`.

- Country names, official names, ISO alpha-2/alpha-3 codes, capital, region/subregion, area, flag emoji, currencies, languages, calling codes, coordinates, landlocked status and land borders: [mledoze/countries](https://github.com/mledoze/countries), ISO 3166-1 data. This is a derivative database under ODbL-1.0; see `licenses/ODbL-1.0.txt`. Attribution: Mohammed Le Doze and contributors.
- Burmese country names: Unicode CLDR `my` locale territory names from [unicode-org/cldr-json](https://github.com/unicode-org/cldr-json). Unicode License V3; see `licenses/UNICODE-LICENSE-V3.txt`.
- Population, births, deaths, net migration, fertility, life expectancy and median age for 2026: UN DESA Population Division, *World Population Prospects 2024*, medium variant, 1 July 2026 projection. The population file used is the `datasets/world-population-prospects` redistribution, which credits UN DESA and applies the January 2026 Togo correction. Values from 2024 onward are projections, not observed counts. License: CC BY 3.0 IGO. Source: https://population.un.org/wpp/
- GDP: latest available World Bank World Development Indicators value for indicator `NY.GDP.MKTP.CD` (GDP, current US$), using the newest observation available up to 2025 for each country. Observation year is stored per country and varies. Missing values are not fabricated. License: CC BY 4.0. Source: https://data.worldbank.org/indicator/NY.GDP.MKTP.CD
- 2026 macroeconomic forecasts: IMF *World Economic Outlook*, October 2026 edition, including GDP growth, inflation, general government gross debt, government balance and unemployment where published. Values are forecasts/estimates, not final actual results; blanks remain unavailable. Source: https://www.imf.org/en/Publications/WEO/weo-database/2026/October

## Administrative geography and flag imagery

- Administrative reference dataset: [dr5hn/countries-states-cities-database](https://github.com/dr5hn/countries-states-cities-database). Its README (checked 2027-01-02) describes countries, states/regions/municipalities, counties, cities/towns/districts and postcodes; its listed data update is 2026-12-30. It is licensed ODbL-1.0 with attribution required; the existing `licenses/ODbL-1.0.txt` is retained. This is the selected source for a separate administrative/territory layer. Full city and postcode exports are not bundled in the current APK; they should be added as an optional downloadable data pack rather than bloating the core install. The game's 195-country sovereign core must not be silently expanded to the database's 250 country/territory entities.
- Flag imagery: [FlagCDN](https://flagcdn.com/), using each country's ISO 3166-1 alpha-2 code. The app constructs a compact PNG URL (`https://flagcdn.com/w80/{iso2}.png`) at runtime. Unicode flag emoji remains as the offline/error fallback. Remote flags require internet access. FlagCDN describes a free CDN and requests a backlink to Flagpedia; artwork is based on Wikimedia Commons, so individual artwork rights remain subject to the applicable source terms.
- Secondary country-data cross-check: [REST Countries](https://restcountries.com/). Use it to cross-check country identity metadata such as ISO codes, names, capitals, currencies and flag references. It does not replace the dated UN, World Bank, IMF or Factbook observations without checking each field's year and provenance. Its REST API and flag CDN are separate services.
- [mledoze/countries](https://github.com/mledoze/countries) remains the primary static country-identity source for the 195-country core. Its broader dataset also includes territories and other non-sovereign entities; these remain separate from the playable core unless explicitly added as a territory layer.

## Coverage audit

- UN population 2026 medium-variant projection: 195/195 core countries.
- World Bank GDP current US$: 193/195; DPR Korea and Holy See have no included value.
- IMF WEO 2026 macro forecast fields: 185/195; ten countries have no included WEO record.
- CIA Factbook political/military snapshot: 194/195 core countries, edition dated 2026-01-22. Head of state/government and government type: 194/195 from Factbook plus State of Palestine from official Presidency/PMO and UN sources (195/195 leadership coverage); political parties: 193/195; administrative divisions: 193/195; legislature: 182/195; most recent election date: 170/195 (plus one scheduled next-election date for Palestine); military branches: 194 Factbook records plus a separate Palestinian Authority security-force profile (195/195 descriptive coverage); personnel-strength descriptions: 174 Factbook records plus a 2024 Palestinian Authority estimate (175/195); expenditure descriptions: 167/195; equipment summaries: 173/195; service-age rules: 174/195; deployments: 82/195.
- Palestine supplement: President Mahmoud Abbas and Prime Minister Mohammad Mustafa are confirmed by the Palestinian Presidency/Prime Minister's Office and a UN General Assembly President readout dated 2026-01-20. The Palestinian Presidency decree dated 2026-10-10 schedules presidential and legislative elections for 2027-09-11. Sources: https://www.president.ps/Eng/NewsPage/492913 ; https://www.pmo.pna.ps/en/Article/5284/h.e.-dr.-mohammad-mustafa ; https://www.un.org/pga/80/2026/01/20/readout-of-the-president-of-the-general-assemblys-meeting-with-the-prime-minister-of-palestine-h-e-mr-mohammad-mustafa/ ; https://www.president.ps/Eng/NewsPage/493202 . The Factbook West Bank profile is used only for the stated PA security-force structure/personnel estimate; these are not presented as a conventional national military. Party list, full legislature and other missing fields remain unavailable.
Later leadership transitions in 2026 may not be reflected in the Factbook snapshot. Detailed live order of battle, unit-level equipment, current deployments and exact branch-by-branch strength still need separate sources.
- Territory and dependency records outside the 195-country playable set are not included in the core 195 list. They should be added as a separate territories layer rather than silently counted as sovereign countries.

## Offline world map geometry

- The in-app 2D world map uses Natural Earth 1:110m Admin-0 country boundaries, stored locally at `app/src/main/assets/world_countries_110m.geojson`; the map does not need a network connection.
- Country geometry is linked to the 195 playable country records using ISO alpha-3 codes. Natural Earth 110m contains 166 matching polygon records in this build; the 29 small countries omitted at this scale are added as coordinate markers from the existing country baseline, so all 195 core countries remain selectable. Non-core territories are not selectable.
- The renderer supports country selection, pinch zoom, pan, and reset. The 110m dataset is intentionally a lightweight global overview; a higher-detail 50m layer can be considered separately.
- Natural Earth vector data is public domain. Source: https://www.naturalearthdata.com/downloads/110m-cultural-vectors/110m-admin-0-countries/ ; upstream GeoJSON: https://github.com/nvkelso/natural-earth-vector/blob/master/geojson/ne_110m_admin_0_countries.geojson

## Important modelling notes

- `populationDataYear=2026` means a UN medium-variant projection for 1 July 2026.
- `gdpDataYear` is the latest available actual/estimated WDI observation year for that country; it is not necessarily 2026.
- IMF fields are tagged with `forecastDataYear=2026`.
- `gdpBillions` is current US dollars expressed in billions.
- Country metadata source is ODbL-1.0 and the derived country database must remain available under ODbL-1.0 or a compatible share-alike license. UN, World Bank, CLDR and CIA Factbook attributions/licenses are retained here. IMF data redistribution and commercial use must comply with IMF data terms; obtain permission where required.
