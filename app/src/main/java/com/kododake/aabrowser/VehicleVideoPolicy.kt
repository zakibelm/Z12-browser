package com.kododake.aabrowser

import android.car.Car
import android.car.drivingstate.CarUxRestrictions
import android.car.drivingstate.CarUxRestrictionsManager
import android.content.Context

// Loaded only on Android Automotive OS. A missing signal keeps video disabled.
class VehicleVideoPolicy(context: Context, private val allowed: (Boolean) -> Unit) : AutoCloseable {
    private var manager: CarUxRestrictionsManager? = null
    private var closed = false
    private val car = Car.createCar(context, null, 0L) { client, ready ->
        if (!closed) {
            allowed(false)
            manager = null
            if (ready) runCatching {
                val m = client.getCarManager(Car.CAR_UX_RESTRICTION_SERVICE) as CarUxRestrictionsManager
                manager = m
                m.registerListener { if (!closed && manager === m) update(it) }
                update(m.currentCarUxRestrictions)
            }.onFailure { allowed(false) }
        }
    }

    private fun update(state: CarUxRestrictions?) {
        allowed(state != null && !state.isRequiresDistractionOptimization &&
            (state.activeRestrictions and CarUxRestrictions.UX_RESTRICTIONS_NO_VIDEO) == 0)
    }

    override fun close() {
        closed = true
        runCatching { manager?.unregisterListener() }
        car?.disconnect()
    }
}
