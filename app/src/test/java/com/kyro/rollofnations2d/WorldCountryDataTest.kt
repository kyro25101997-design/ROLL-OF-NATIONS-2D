package com.kyro.rollofnations2d

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldCountryDataTest {
    private val countries = WorldCountryData.countries

    @Test fun containsExactly195PlayableCoreCountries() {
        assertEquals(195, countries.size)
        assertEquals(195, countries.map { it.id }.distinct().size)
        assertEquals(193, countries.count { it.id != "PSE" && it.id != "VAT" })
        assertTrue(countries.any { it.id == "PSE" })
        assertTrue(countries.any { it.id == "VAT" })
    }

    @Test fun has2026PopulationProjectionForEveryCountry() {
        assertEquals(195, countries.count { it.populationDataYear == 2026 && it.population > 0L })
        assertTrue(countries.all { it.births2026 >= 0L && it.deaths2026 >= 0L })
    }

    @Test fun gdpValuesCarryTheirActualObservationYear() {
        assertEquals(193, countries.count { it.gdpDataYear > 0 && it.gdpBillions > 0.0 })
        assertTrue(countries.all { it.gdpDataYear == 0 || it.gdpDataYear in 1960..2025 })
        assertTrue(countries.filter { it.gdpDataYear == 0 }.all { it.gdpBillions == 0.0 })
    }

    @Test fun imfForecastCoverageIsExplicitAndMissingValuesStayNull() {
        assertEquals(185, countries.count { it.forecastDataYear == 2026 })
        assertTrue(countries.filter { it.forecastDataYear == 0 }.all {
            it.gdpGrowthForecast2026 == null && it.inflationForecast2026 == null
        })
    }

    @Test fun everyCountryHasBurmeseLocalizedName() {
        assertEquals(195, countries.count { it.nameMy.isNotBlank() })
    }

    @Test fun newGameStartsWithAllCountriesAndMyanmarSelected() {
        val state = GameState()
        assertEquals(195, state.countries.size)
        assertEquals("MMR", state.playerCountryId)
        assertEquals("MMR", state.playerCountry?.id)
    }

    @Test fun factbookPoliticalAndMilitarySnapshotCovers194Countries() {
        val political = CountryCatalog.starterCountries()
        assertEquals(194, political.count { it.politicalDataStatus == "factbook_snapshot_2026_01_22" })
        assertEquals(1, political.count { it.id == "PSE" && it.politicalDataStatus == "partial_official_sources_2026" })
        assertEquals(195, political.count { it.politicalDataYear == 2026 && it.headOfState.isNotBlank() && it.headOfGovernment.isNotBlank() })
        assertTrue(political.filter { it.politicalDataStatus.startsWith("factbook") }.all {
            it.politicalDataYear == 2026 && it.politicalDataSource.contains("2026-01-22") &&
                it.government.isNotBlank() && it.headOfState.isNotBlank()
        })
        val palestine = political.first { it.id == "PSE" }
        assertTrue(palestine.nextElectionDate.contains("2027-09-11"))
        assertTrue(palestine.militaryBranches.contains("No conventional military"))
        assertTrue(palestine.militaryPersonnel.contains("28,000"))
    }


    @Test fun politicalMilitaryDatasetContainsNoCorruptedObjectPlaceholders() {
        val political = CountryCatalog.starterCountries()
        assertEquals(195, political.size)
        political.forEach { country ->
            val values = listOf(
                country.government, country.headOfState, country.headOfGovernment,
                country.politicalParties, country.administrativeDivisions,
                country.legislature, country.mostRecentElectionDate,
                country.militaryBranches, country.militaryPersonnel,
                country.militaryExpenditures, country.militaryEquipment,
                country.militaryServiceAge, country.militaryDeployments
            )
            assertTrue("${country.id} contains corrupted object placeholder",
                values.none { it.contains("[object Object]", ignoreCase = true) })
        }
    }

    @Test fun politicalAndMilitaryDescriptionsReceiveBurmeseTerminology() {
        assertEquals("သမ္မတစနစ် သမ္မတနိုင်ငံ",
            MyanmarFormatter.formatText("presidential republic", "my"))
        assertTrue(MyanmarFormatter.formatText(
            "Army, Navy, Air Force and National Guard", "my"
        ).contains("ကြည်းတပ်"))
        assertTrue(MyanmarFormatter.formatText(
            "No conscription; voluntary military service", "my"
        ).contains("မဖြစ်မနေ စစ်မှုထမ်းစနစ် မရှိပါ"))
    }

    @Test fun everyPlayableCountryHasAnOfflineMapAnchor() {
        assertEquals(195, countries.count { it.latitude != null && it.longitude != null })
    }

    @Test fun worldMapProjectionCoversGeographicBoundsAndMyanmar() {
        val northWest = WorldMapProjection.project(-180.0, 90.0)
        val southEast = WorldMapProjection.project(180.0, -90.0)
        val myanmar = WorldMapProjection.project(96.0, 21.0)
        assertEquals(0f, northWest.x, 0.001f)
        assertEquals(0f, northWest.y, 0.001f)
        assertEquals(720f, southEast.x, 0.001f)
        assertEquals(360f, southEast.y, 0.001f)
        assertTrue(myanmar.x in 0f..720f && myanmar.y in 0f..360f)
    }

    @Test fun turnCalendarHandlesMonthAndYearBoundaries() {
        assertEquals(TurnDate(2026, 2, 1), TurnCalendar.advance(2026, 1, 0, 1))
        assertEquals(TurnDate(2027, 1, 5), TurnCalendar.advance(2026, 12, 4, 1))
        assertEquals(TurnDate(2027, 1, 1), TurnCalendar.advance(2026, 1, 0, 12))
        assertEquals(TurnDate(2026, 4, 1), TurnCalendar.advance(2026, 1, 0, 3))
        assertEquals(TurnDate(2026, 7, 1), TurnCalendar.advance(2026, 1, 0, 6))
        assertEquals(TurnDate(2026, 2, 1), TurnCalendar.advance(2026, 1, 0, 2))
    }

    @Test fun legacyFiveCountrySaveMigratesWithoutLosingMutableState() {
        val defaults = CountryCatalog.starterCountries()
        val baseMyanmar = defaults.first { it.id == "MMR" }
        val legacyMyanmar = baseMyanmar.copy(
            population = 1L, gdpBillions = 1.0, treasuryBillions = 12.5,
            stability = 81, happiness = 73, ownerId = "USA"
        )
        val migrated = CountrySaveMigration.merge(defaults, listOf(legacyMyanmar))
        val upgradedMyanmar = migrated.first { it.id == "MMR" }
        assertEquals(195, migrated.size)
        assertEquals(baseMyanmar.population, upgradedMyanmar.population)
        assertEquals(baseMyanmar.gdpBillions, upgradedMyanmar.gdpBillions, 0.0)
        assertEquals(12.5, upgradedMyanmar.treasuryBillions, 0.0)
        assertEquals(81, upgradedMyanmar.stability)
        assertEquals(73, upgradedMyanmar.happiness)
        assertEquals("USA", upgradedMyanmar.ownerId)
        assertEquals(baseMyanmar.headOfState, upgradedMyanmar.headOfState)
    }

    @Test fun fullSaveRefreshesStaticPoliticalDataButPreservesGameProgress() {
        val defaults = CountryCatalog.starterCountries()
        val oldRecords = defaults.map { country ->
            if (country.id == "PSE") country.copy(
                population = 123L, gdpBillions = 4.5, treasuryBillions = 7.5,
                stability = 64, happiness = 61, ownerId = "USA",
                headOfState = "Old saved leader", politicalDataStatus = "unverified"
            ) else country
        }
        val migrated = CountrySaveMigration.merge(defaults, oldRecords)
        val oldPse = oldRecords.first { it.id == "PSE" }
        val newPse = migrated.first { it.id == "PSE" }
        assertEquals(195, migrated.size)
        assertEquals(oldPse.population, newPse.population)
        assertEquals(oldPse.gdpBillions, newPse.gdpBillions, 0.0)
        assertEquals(oldPse.treasuryBillions, newPse.treasuryBillions, 0.0)
        assertEquals(oldPse.stability, newPse.stability)
        assertEquals(oldPse.happiness, newPse.happiness)
        assertEquals(oldPse.ownerId, newPse.ownerId)
        assertEquals(defaults.first { it.id == "PSE" }.headOfState, newPse.headOfState)
        assertEquals("partial_official_sources_2026", newPse.politicalDataStatus)
    }

    @Test fun all59RequirementsHaveLocalizedTitles() {
        assertEquals(59, RuleCatalog.all.size)
        assertEquals(59, (1..59).count {
            RuleCatalog.displayTitle(RuleCatalog.all[it - 1], "my").isNotBlank()
        })
    }

    @Test fun flagCdnUrlsUseValidatedIso2CodesAndKeepEmojiFallback() {
        assertEquals("https://flagcdn.com/w80/mm.png", FlagCdn.url("MM"))
        assertEquals("https://flagcdn.com/w80/us.png", FlagCdn.url("US"))
        assertEquals(null, FlagCdn.url(""))
        assertEquals(null, FlagCdn.url("MMR"))
        assertEquals("https://flagcdn.com/w80/mm.png", countries.first { it.id == "MMR" }.flagImageUrl)
        assertTrue(countries.all { it.flag.isNotBlank() })
    }

    @Test fun everyCountryHasCoreIdentityMetadata() {
        assertTrue(countries.all {
            it.iso2.length == 2 && it.iso3.length == 3 &&
                it.name.isNotBlank() && it.capital.isNotBlank() &&
                it.flag.isNotBlank() && it.region.isNotBlank()
        })
    }
}
