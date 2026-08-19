package com.pro.asl_vision.vision
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
class LandmarkProcessor {


    object LandmarkProcessor {

        fun process(
            landmarks: List<NormalizedLandmark>
        ): FloatArray {

            require(landmarks.size == 21) {
                "Se esperaban 21 landmarks, pero llegaron ${landmarks.size}"
            }

            var minX = Float.MAX_VALUE
            var minY = Float.MAX_VALUE

           // minimo de x,y

            for (landmark in landmarks) {

                val x = landmark.x()
                val y = landmark.y()

                if (x < minX) {
                    minX = x
                }

                if (y < minY) {
                    minY = y
                }
            }
            // 21 cordenadas para x
            //21 cordenadas para y

            val features = FloatArray(42)

            var index = 0

            for (landmark in landmarks) {

                val x = landmark.x()
                val y = landmark.y()

                features[index] = x - minX
                features[index + 1] = y - minY

                index += 2
            }

            return features
        }
    }
}