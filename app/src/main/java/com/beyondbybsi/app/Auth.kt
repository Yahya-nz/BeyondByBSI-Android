package com.beyondbybsi.app

internal const val TEST_USERNAME = "CarlitaAman01"
internal const val TEST_PASSWORD = "4manBgt!"

internal fun isValidCredentials(username: String, password: String): Boolean {
    return username == TEST_USERNAME && password == TEST_PASSWORD
}
