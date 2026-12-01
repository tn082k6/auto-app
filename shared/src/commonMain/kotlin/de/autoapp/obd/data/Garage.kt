package de.autoapp.obd.data

/**
 * Mehrere Autos: Das gewählte Auto steht direkt in [AppData] (so bleibt der übrige Code unverändert),
 * die anderen liegen vollständig in [AppData.cars]. Beim Wechsel werden sie getauscht.
 * Für alle Autos gemeinsam: Hell/Dunkel, Mitteilungen, Einführung, Beispieldaten-Flag, Tankerkönig-Schlüssel, Gelöschtes.
 */
object Garage {
    data class Car(val id: Long, val name: String, val model: String, val heroImage: String, val heroPhoto: Attachment?, val active: Boolean)

    /** Alle Autos in fester Reihenfolge (nach Anlage). */
    fun list(d: AppData): List<Car> =
        (listOf(d.carId to d) + d.cars.map { it.id to it.data })
            .sortedBy { it.first }
            .map { (id, c) -> Car(id, c.profile.name, c.profile.model, c.heroImage, c.heroPhoto, id == d.carId) }

    /** Alle Autos als eigenständige Stände (jeweils mit den gemeinsamen Einstellungen von [d]). */
    fun all(d: AppData): Map<Long, AppData> =
        (listOf(d.carId to d.copy(cars = emptyList())) + d.cars.map { it.id to withGlobals(it.data, d).copy(carId = it.id) }).toMap()

    /** Wieder zusammensetzen: [activeId] wird das gewählte Auto. */
    fun assemble(cars: Map<Long, AppData>, activeId: Long, globals: AppData, stamp: Long): AppData {
        val id = if (activeId in cars) activeId else cars.keys.min()
        val active = withGlobals(cars.getValue(id), globals)
        return active.copy(
            carId = id,
            cars = cars.filterKeys { it != id }.map { (cid, c) -> GarageCar(cid, c.copy(cars = emptyList(), carId = cid), stamp) },
        )
    }

    /** Gemeinsame Einstellungen von [from] übernehmen. */
    fun withGlobals(car: AppData, from: AppData): AppData = car.copy(
        darkMode = from.darkMode, notifyEnabled = from.notifyEnabled, onboardingDone = from.onboardingDone,
        isSample = from.isSample, tankerkoenigKey = from.tankerkoenigKey, deleted = from.deleted,
    )

    /** Anderes Auto mit dieser Fahrgestellnummer (der Adapter steckt gerade dort), sonst null. */
    fun carWithVin(d: AppData, vin: String): Long? {
        if (vin.isBlank() || d.vehicle?.vin == vin) return null
        return d.cars.firstOrNull { it.data.vehicle?.vin == vin }?.id
    }

    fun switchTo(d: AppData, id: Long, stamp: Long): AppData =
        if (id == d.carId || d.cars.none { it.id == id }) d else assemble(all(d), id, d, stamp)

    /** Neues, leeres Auto anlegen und gleich wählen. */
    fun add(d: AppData, profile: CarProfile, id: Long, stamp: Long): AppData {
        val fresh = withGlobals(AppData(profile = profile, carId = id), d)
        return assemble(all(d) + (id to fresh), id, d, stamp)
    }

    /** Auto löschen (das letzte bleibt). Gelöscht bleibt gelöscht, auch auf den anderen Geräten. */
    fun remove(d: AppData, id: Long, stamp: Long): AppData {
        val cars = all(d)
        if (cars.size <= 1 || id !in cars) return d
        val rest = cars - id
        val next = if (id == d.carId) rest.keys.min() else d.carId
        val globals = d.copy(deleted = (d.deleted + "car:$id").distinct())
        return assemble(rest, next, globals, stamp)
    }
}
