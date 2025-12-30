// FlashcardFragment.kt
package eu.tutorials.quizapp.activities

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import eu.tutorials.quizapp.databinding.FragmentFlashcardBinding
import eu.tutorials.quizapp.entities.FlashcardEntity
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class FlashcardFragment : Fragment() {

    private lateinit var flashcard: FlashcardEntity
    private var _binding: FragmentFlashcardBinding? = null
    private val binding get() = _binding!!

    // Sensor variables
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var shakeThreshold = 12f
    private var shakeTimeStamp: Long = 0
    private val shakeWaitTimeMs = 500
    private val sensorEventListener = object : SensorEventListener {
        private var gravity = FloatArray(3)
        private var linearAcceleration = FloatArray(3)
        override fun onSensorChanged(event: SensorEvent) {
            val alpha = 0.8f
            // Isolate the force of gravity with the low-pass filter.
            gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0]
            gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1]
            gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2]
            // Remove the gravity contribution with the high-pass filter.
            linearAcceleration[0] = event.values[0] - gravity[0]
            linearAcceleration[1] = event.values[1] - gravity[1]
            linearAcceleration[2] = event.values[2] - gravity[2]
            // Calculate the magnitude of acceleration
            val acceleration = Math.sqrt(
                (linearAcceleration[0] * linearAcceleration[0] +
                        linearAcceleration[1] * linearAcceleration[1] +
                        linearAcceleration[2] * linearAcceleration[2]).toDouble()
            ).toFloat()
            // Check if acceleration exceeds the threshold
            if (acceleration > shakeThreshold) {
                val now = System.currentTimeMillis()
                if (shakeTimeStamp + shakeWaitTimeMs > now) {
                    return
                }
                shakeTimeStamp = now
                // Flip the card
                flipCard()
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // Not used in this context
        }
    }

    companion object {
        private const val ARG_FLASHCARD = "flashcard"

        @JvmStatic
        fun newInstance(flashcard: FlashcardEntity) =
            FlashcardFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_FLASHCARD, flashcard)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            flashcard = it.getParcelable(ARG_FLASHCARD)!!
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        _binding = FragmentFlashcardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.questionText.text = flashcard.question
        binding.answerText.text = flashcard.answer
        binding.answerText.visibility = View.GONE

        // Set camera distance
        val scale = resources.displayMetrics.density
        binding.flashcardLayout.cameraDistance = 8000 * scale

        binding.flashcardLayout.setOnClickListener {
            flipCard()
        }
    }

    override fun onResume() {
        super.onResume()
        sensorManager = requireActivity().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.also { accel ->
            sensorManager.registerListener(sensorEventListener, accel, SensorManager.SENSOR_DELAY_UI)
        }
    }
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(sensorEventListener)
    }

    private fun flipCard() {
        val isFrontVisible = binding.questionText.visibility == View.VISIBLE

        val animator1 = ObjectAnimator.ofFloat(binding.flashcardLayout, "rotationY", 0f, 90f)
        animator1.duration = 300
        animator1.interpolator = DecelerateInterpolator()

        val animator2 = ObjectAnimator.ofFloat(binding.flashcardLayout, "rotationY", -90f, 0f)
        animator2.duration = 300
        animator2.interpolator = DecelerateInterpolator()

        animator1.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                // Swap visibility
                if (isFrontVisible) {
                    binding.questionText.visibility = View.GONE
                    binding.answerText.visibility = View.VISIBLE
                } else {
                    binding.questionText.visibility = View.VISIBLE
                    binding.answerText.visibility = View.GONE
                }
                animator2.start()
            }
        })

        animator1.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
