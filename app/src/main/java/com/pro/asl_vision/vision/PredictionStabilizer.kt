package com.pro.asl_vision.vision

import android.gesture.Prediction

class PredictionStabilizer (
    private val requiredFrames: Int = 30,
    private val cooldownMS: Long = 800
){
    private var lastPrediction: String? = null
    private var consecutiveFrames = 0

    private var lastAcceptedPrediction: String? = null
    private var lastAcceptedTime = 0L

    fun process(prediction: String): String? {
        // si la preddicion cambia, comenzar nuevamente el conteo
        if (prediction != lastPrediction){
            lastPrediction = prediction
            consecutiveFrames = 1

            return null
        }
        consecutiveFrames++
        // recolectar suficientes veces un frame de una letra para mostrarla
        if (consecutiveFrames > requiredFrames){
            return null
        }
        val currentTime= System.currentTimeMillis()

        // evitar repetir la misma letra mientras la mano permanece estatica
        if ( prediction == lastAcceptedPrediction && currentTime - lastAcceptedTime < cooldownMS){
            return null
        }
        lastAcceptedPrediction = prediction
        lastAcceptedTime = currentTime

        // reiniciamos para evitar una nueva imagen/letra
        consecutiveFrames = 0

        return prediction
    }
    fun reset(){
        lastPrediction = null
        consecutiveFrames = 0

        lastAcceptedPrediction = null
        lastAcceptedTime = 0L
    }
}