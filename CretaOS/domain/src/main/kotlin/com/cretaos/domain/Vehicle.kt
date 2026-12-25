package com.cretaos.domain

interface VehicleDataProvider {
    fun read(tick: Int): Map<String, Reading<String>>
}

val vehicleKeys = listOf("Speed km/h", "RPM", "Fuel %", "Engine °C", "Gear", "Trip km", "km/l", "Odometer km")

/** No adapter connected: everything is unavailable. An OBD-II or CAN provider would replace this. */
object NoDataProvider : VehicleDataProvider {
    override fun read(tick: Int) = vehicleKeys.associateWith { Reading.Unavailable }
}

class DemoDataProvider(private val automatic: Boolean) : VehicleDataProvider {
    override fun read(tick: Int): Map<String, Reading<String>> {
        val speed = 40 + tick % 30
        val values = listOf("$speed", "${1200 + speed * 20}", "62", "88",
            if (automatic) "D" else "4", "12.4", "14.8", "45210")
        return vehicleKeys.zip(values.map { Reading.Simulated(it) }).toMap()
    }
}
