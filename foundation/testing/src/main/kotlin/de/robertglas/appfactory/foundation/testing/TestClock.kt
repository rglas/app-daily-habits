package de.robertglas.appfactory.foundation.testing

import java.time.Instant

class TestClock(initialNow: Instant) {
    var now: Instant = initialNow
        private set

    fun advanceTo(value: Instant) {
        now = value
    }
}

