package com.cretaos.domain

/** To be implemented once the OBD-II adapter is known. */
interface ObdDataProvider : VehicleDataProvider {
    fun connect(): Boolean
    fun disconnect()
}

/** To be implemented once the head unit's CAN box is known. Read only. */
interface CanDataProvider : VehicleDataProvider {
    fun connect(): Boolean
    fun disconnect()
}
