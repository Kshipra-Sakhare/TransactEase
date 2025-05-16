package com.example.transact_ease.utils

object AppConfig{
    const val SECRET_KEY = "bWluZHN0b25lLXNlY3JldC1rZXktMzJieXRlcw=="

    // Constants for WorldLine APIs
    const val NETWORK = 1001
    const val ACTION = "inApp"
    const val PACKAGE_NAME = "com.example.transact_ease"
    const val IS_PACKAGE_CHECK = "com.example.menusample" // Worldline Pay app package name
    const val CUSTOM_ACTION = "com.example.menusample.INAPPACTION"
    const val CONFIGURATION = 1003 // Action ID for configuration
    const val ACTIVATION = 1002 // Action ID for terminal activation
    const val QR_SALE_UPI = 133 // Action ID for UPI transaction
    const val SALE = 1 //Action ID for SALE transaction
    const val VOID = 2 //Action ID for VOID transaction

    //POS Constants
    const val MID = "030524100000069"
    const val TID = "1943973U"
}