package de.autoapp.obd

import de.autoapp.obd.data.AppStore
import de.autoapp.obd.data.CarProfile
import de.autoapp.obd.data.FuelPrices
import de.autoapp.obd.data.SampleData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FuelAndOnboardingTest {
    @Test
    fun osmStationsSortedByDistance() {
        val body = """{"elements":[
            {"type":"node","lat":52.53,"lon":13.40,"tags":{"amenity":"fuel","brand":"Aral","addr:street":"Hauptstr.","addr:housenumber":"5","addr:city":"Berlin"}},
            {"type":"way","center":{"lat":52.521,"lon":13.405},"tags":{"amenity":"fuel","name":"Freie Tankstelle"}},
            {"type":"node","tags":{"amenity":"fuel"}}
        ]}"""
        val list = FuelPrices.parseOsm(body, 52.52, 13.405)
        assertNotNull(list)
        assertEquals(2, list.size)
        assertEquals("Freie Tankstelle", list[0].name)
        assertEquals("Hauptstr. 5, Berlin", list[1].address)
        assertNull(list[0].price)
        assertTrue(list[0].distKm < list[1].distKm)
    }

    @Test
    fun tankerkoenigListWithPrices() {
        val body = """{"ok":true,"stations":[{"name":"JET Berlin","brand":"JET","street":"Ring","houseNumber":"1","place":"Berlin",
            "lat":52.5,"lng":13.4,"dist":1.2,"price":1.659,"isOpen":true}]}"""
        val s = FuelPrices.parseList(body)!!.single()
        assertEquals("JET", s.name)
        assertEquals(1.659, s.price)
        assertEquals("Ring 1, Berlin", s.address)
        assertNull(FuelPrices.parseList("""{"ok":false,"message":"apikey nicht gefunden"}"""))
    }

    @Test
    fun onboardingEmptyStartRemovesSamples() {
        val store = AppStore(storage = null, initial = SampleData.create())
        assertTrue(store.data.value.isSample)
        store.finishOnboarding(CarProfile(name = "Polo", fuelType = "Super E10", tankCapacityL = 40.0), keepSamples = false)
        val d = store.data.value
        assertFalse(d.isSample)
        assertTrue(d.onboardingDone)
        assertEquals("Polo", d.profile.name)
        assertEquals(40.0, d.profile.tankCapacityL)
        assertTrue(d.refuels.isEmpty())
    }
}
