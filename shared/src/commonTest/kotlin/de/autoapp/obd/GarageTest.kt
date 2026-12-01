package de.autoapp.obd

import de.autoapp.obd.data.AppData
import de.autoapp.obd.data.CarProfile
import de.autoapp.obd.data.FileStorage
import de.autoapp.obd.data.Garage
import de.autoapp.obd.data.Refuel
import de.autoapp.obd.data.VehicleStatus
import de.autoapp.obd.sync.SyncMerge
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GarageTest {
    private val golf = AppData(
        profile = CarProfile(name = "Golf"), fuelLiters = 30.0, darkMode = false,
        refuels = listOf(Refuel(1, LocalDate(2026, 11, 1), 100_000, 40.0, 1.7)),
        vehicle = VehicleStatus(LocalDateTime(2026, 12, 1, 10, 0), vin = "WVWZZZAUZDW054303"),
    )

    @Test
    fun addSwitchAndKeepDataApart() {
        val two = Garage.add(golf, CarProfile(name = "Polo", tankCapacityL = 40.0), 500, 1)
        assertEquals(500, two.carId)
        assertEquals("Polo", two.profile.name)
        assertTrue(two.refuels.isEmpty())
        assertEquals(false, two.darkMode) // gemeinsame Einstellung bleibt
        assertEquals(listOf("Golf", "Polo"), Garage.list(two).map { it.name })

        val back = Garage.switchTo(two, 1, 2)
        assertEquals("Golf", back.profile.name)
        assertEquals(30.0, back.fuelLiters)
        assertEquals(1, back.refuels.size)
        assertEquals("Polo", back.cars.single().data.profile.name)
    }

    @Test
    fun removeKeepsLastCarAndRemembers() {
        val two = Garage.add(golf, CarProfile(name = "Polo"), 500, 1)
        val one = Garage.remove(two, 500, 2)
        assertEquals("Golf", one.profile.name)
        assertTrue(one.cars.isEmpty())
        assertTrue("car:500" in one.deleted)
        assertEquals(one, Garage.remove(one, 1, 3)) // das letzte Auto bleibt
    }

    @Test
    fun vinSwitchesToRightCar() {
        val two = Garage.add(golf, CarProfile(name = "Polo"), 500, 1) // Polo gewählt
        assertEquals(1, Garage.carWithVin(two, "WVWZZZAUZDW054303"))
        assertNull(Garage.carWithVin(Garage.switchTo(two, 1, 2), "WVWZZZAUZDW054303"))
        assertNull(Garage.carWithVin(two, "UNBEKANNT"))
    }

    @Test
    fun syncMergesEachCarSeparately() {
        // Gerät A hat den Polo gewählt, Gerät B den Golf und dort getankt
        val a = Garage.add(golf, CarProfile(name = "Polo"), 500, 1)
        val bGolf = golf.copy(refuels = golf.refuels + Refuel(2, LocalDate(2026, 11, 20), 100_600, 38.0, 1.69, updatedAt = 5))
        val b = Garage.switchTo(Garage.add(bGolf, CarProfile(name = "Polo"), 500, 1), 1, 2)

        val merged = SyncMerge.merge(a, b)
        assertEquals(500, merged.carId) // A behält seine Wahl
        assertTrue(merged.refuels.isEmpty()) // Polo bekommt keine Golf-Tankungen
        val mergedGolf = merged.cars.single { it.id == 1L }.data
        assertEquals(2, mergedGolf.refuels.size)

        // Ein auf B gelöschtes Auto verschwindet auch auf A
        val bWithout = Garage.remove(b, 500, 3)
        val afterDelete = SyncMerge.merge(a, bWithout)
        assertEquals(1, afterDelete.carId)
        assertTrue(afterDelete.cars.isEmpty())
    }

    @Test
    fun garageSurvivesSaveAndLoad() {
        val two = Garage.add(golf, CarProfile(name = "Polo"), 500, 1)
        val loaded = FileStorage.decode(FileStorage.encode(two))!!
        assertEquals(Garage.list(two), Garage.list(loaded))
        assertEquals(1, loaded.cars.single().data.refuels.size)
    }
}
