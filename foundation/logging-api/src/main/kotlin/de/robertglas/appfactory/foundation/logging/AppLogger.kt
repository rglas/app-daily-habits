package de.robertglas.appfactory.foundation.logging

interface AppLogger {
    fun debug(message: String)
    fun info(message: String)
    fun warning(message: String, throwable: Throwable? = null)
    fun error(message: String, throwable: Throwable? = null)
}

object NoOpAppLogger : AppLogger {
    override fun debug(message: String) = Unit
    override fun info(message: String) = Unit
    override fun warning(message: String, throwable: Throwable?) = Unit
    override fun error(message: String, throwable: Throwable?) = Unit
}

