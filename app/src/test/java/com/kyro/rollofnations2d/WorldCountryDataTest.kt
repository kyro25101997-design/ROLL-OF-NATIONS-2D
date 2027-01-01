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
        assertEquals(1, political.count { it.id == "PSE" && it.politicalDataStatus == "unverified" })
        assertTrue(political.filter { it.politicalDataStatus.startsWith("factbook") }.all {
            it.politicalDataYear == 2026 && it.politicalDataSource.contains("2026-01-22") &&
                it.government.isNotBlank() && it.headOfState.isNotBlank()
        })
        assertTrue(political.filter { it.politicalDataStatus == "unverified" }.all {
            it.leader == "Data pending" && it.government == "Data pending"
        })
    }

    @Test fun all59RequirementsHaveLocalizedTitles() {
        assertEquals(59, RuleCatalog.all.size)
        assertEquals(59, (1..59).count {
            RuleCatalog.displayTitle(RuleCatalog.all[it - 1], "my").isNotBlank()
        })
    }

    @Test fun everyCountryHasCoreIdentityMetadata() {
        assertTrue(countries.all {
            it.iso2.length == 2 && it.iso3.length == 3 &&
                it.name.isNotBlank() && it.capital.isNotBlank() &&
                it.flag.isNotBlank() && it.region.isNotBlank()
        })
    }
}
