package com.pro.asl_vision.vision

import android.gesture.Prediction

class TextBuilder {
    private val text = StringBuilder()

    fun processPrediction(prediction: String):String{
        when (prediction){
            "SPACE" -> {
                // Evitar tener espacios duplicados
                if(
                    text.isNotEmpty() && text.last() !=' '
                ){
                    text.append(' ')
                }
            }
            "DEL" -> {
                if(text.isNotEmpty()){
                    text.deleteCharAt(text.length - 1)
                }
            }
            else -> {
                // Agregar5 letras A-Z
                if (prediction.length == 1){
                    text.append(prediction)
                }
            }
        }
        return text.toString()
    }
    fun clear(){
        text.clear()
    }
    fun getText(): String {
        return text.toString()
    }


}