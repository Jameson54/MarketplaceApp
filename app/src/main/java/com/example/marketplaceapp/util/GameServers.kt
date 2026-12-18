package com.example.marketplaceapp.util

object GameServers {
    const val DEFAULT: String = "01"
    val ALL: List<String> = (1..21).map { it.toString().padStart(2, '0') }
}
