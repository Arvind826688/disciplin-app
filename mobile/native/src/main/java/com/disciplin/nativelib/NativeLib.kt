package com.disciplin.nativelib

class NativeLib {

    init {
        System.loadLibrary("disciplin-native")
    }

    external fun nativeGreeting(): String
}
