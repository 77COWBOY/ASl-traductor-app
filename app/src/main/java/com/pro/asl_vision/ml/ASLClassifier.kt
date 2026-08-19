package com.pro.asl_vision.ml

import android.content.Context
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.nio.FloatBuffer

class ASLClassifier(
    context: Context
) {

    private val environment = OrtEnvironment.getEnvironment()

    private val session: OrtSession

    init {

        val modelBytes = context.assets
            .open("asl_model.onnx")
            .readBytes()

        session = environment.createSession(modelBytes)
    }

    fun predict(features: FloatArray): String {

        require(features.size == 42) {
            "El modelo necesita exactamente 42 características"
        }

        val inputName = session.inputNames.first()

        val input = OnnxTensor.createTensor(
            environment,
            FloatBuffer.wrap(features),
            longArrayOf(1, 42)
        )

        input.use {

            val results = session.run(
                mapOf(inputName to input)
            )

            results.use {

                val prediction =
                    results[0].value as Array<*>

                return prediction[0].toString()
            }
        }
    }

    fun close() {
        session.close()
        environment.close()
    }
}