package com.uiherr.contenttracker

class NativeBridge {

    companion object {
        init {
            System.loadLibrary("native-lib")
        }
    }

    external fun calculateCompletion(
        watched: Int,
        total: Int
    ): Int
}
