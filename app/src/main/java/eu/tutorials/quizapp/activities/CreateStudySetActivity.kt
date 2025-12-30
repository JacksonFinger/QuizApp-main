// CreateStudySetActivity.kt
package eu.tutorials.quizapp.activities

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import eu.tutorials.quizapp.FlashcardApplication
import eu.tutorials.quizapp.R
import eu.tutorials.quizapp.adapters.FlashcardAdapter
import eu.tutorials.quizapp.broadcastreceivers.NotificationBroadcastReceiver
import eu.tutorials.quizapp.databinding.ActivityCreateStudySetBinding
import eu.tutorials.quizapp.entities.FlashcardEntity
import eu.tutorials.quizapp.entities.StudySetEntity
import eu.tutorials.quizapp.utils.DatePickerFragment
import eu.tutorials.quizapp.utils.NotificationHelper
import eu.tutorials.quizapp.utils.TimePickerFragment
import eu.tutorials.quizapp.viewmodels.FlashcardViewModel
import eu.tutorials.quizapp.viewmodels.FlashcardViewModelFactory
import eu.tutorials.quizapp.viewmodels.StudySetViewModel
import eu.tutorials.quizapp.viewmodels.StudySetViewModelFactory
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.*

class CreateStudySetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateStudySetBinding
    private lateinit var flashcardAdapter: FlashcardAdapter
    private val flashcards = mutableListOf<FlashcardEntity>()
    private var setTitle: String = ""
    private var setDescription: String = ""
    private var setDueDate: Long? = null

    private var isEditMode: Boolean = false
    private var studySetId: Int = 0

    private val REQUEST_NOTIFICATION_PERMISSION = 1001

    private val studySetViewModel: StudySetViewModel by viewModels {
        StudySetViewModelFactory((application as FlashcardApplication).studySetRepository)
    }
    private val flashcardViewModel: FlashcardViewModel by viewModels {
        FlashcardViewModelFactory((application as FlashcardApplication).flashcardRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateStudySetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize the notification channel
        NotificationHelper.createNotificationChannel(this)

        // Set up the toolbar
        setSupportActionBar(binding.toolbarCreateStudySet)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        // Check if we are in edit mode
        isEditMode = intent.getBooleanExtra("IS_EDIT_MODE", false)
        if (isEditMode) {
            studySetId = intent.getIntExtra("STUDY_SET_ID", 0)
            supportActionBar?.title = "Edit Study Set"
            loadStudySetData()
        } else {
            supportActionBar?.title = "Create Study Set"
            // Retrieve extras passed from MainActivity (creation mode)
            setTitle = intent.getStringExtra("SET_TITLE") ?: ""
            setDescription = intent.getStringExtra("SET_DESCRIPTION").orEmpty()
            setDueDate = intent.getLongExtra("SET_DUE_DATE", 0L).takeIf { it != 0L }

            // Set values to EditTexts
            binding.etSetTitle.setText(setTitle)
            binding.etSetDescription.setText(setDescription)
            updateDueDateDisplay()
        }

        // Set up RecyclerView
        flashcardAdapter = FlashcardAdapter(flashcards)
        binding.rvFlashcards.adapter = flashcardAdapter
        binding.rvFlashcards.layoutManager = LinearLayoutManager(this)

        // Handle add flashcard button
        binding.fabCreateFlashcard.setOnClickListener {
            flashcardAdapter.addFlashcard(
                FlashcardEntity(question = "", answer = "", studySetId = studySetId)
            )
        }

        // Handle due date button
        binding.btnDueDate.setOnClickListener {
            showDateTimePicker()
        }

        // Handle save study set button
        binding.btnSaveStudySet.setOnClickListener {
            setTitle = binding.etSetTitle.text.toString().trim()
            setDescription = binding.etSetDescription.text.toString().trim()

            if (setTitle.isEmpty()) {
                binding.etSetTitle.error = "Title is required!"
                binding.etSetTitle.requestFocus()
                return@setOnClickListener
            }

            // Filter out flashcards with empty questions or answers
            val nonEmptyFlashcards =
                flashcards.filter { it.question.isNotBlank() && it.answer.isNotBlank() }

            // Check if there is at least one non-empty flashcard
            if (nonEmptyFlashcards.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please add at least one flashcard with a question and answer.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (isEditMode) {
                updateStudySetWithFlashcards(nonEmptyFlashcards)
            } else {
                saveStudySetWithFlashcards(nonEmptyFlashcards)
            }
        }
    }

    private fun loadStudySetData() {
        // Load the study set data
        studySetViewModel.getStudySetById(studySetId).observe(this) { studySet ->
            if (studySet != null) {
                setTitle = studySet.title
                setDescription = studySet.description
                setDueDate = studySet.dueDate

                // Set values to EditTexts
                binding.etSetTitle.setText(setTitle)
                binding.etSetDescription.setText(setDescription)
                updateDueDateDisplay()
            }
        }

        // Load the flashcards
        flashcardViewModel.getFlashcardsByStudySet(studySetId).observe(this) { loadedFlashcards ->
            flashcards.clear()
            flashcards.addAll(loadedFlashcards)
            flashcardAdapter.notifyDataSetChanged()
        }
    }

    private fun updateDueDateDisplay() {
        val dueDateText = setDueDate?.let {
            DateFormat.getDateTimeInstance().format(Date(it))
        } ?: "No Due Date Set"
        binding.tvSetDueDate.text = dueDateText
    }

    private fun showDateTimePicker() {
        DatePickerFragment { calendar ->
            TimePickerFragment(calendar) { updatedCalendar ->
                setDueDate = updatedCalendar.timeInMillis
                updateDueDateDisplay()
            }.show(supportFragmentManager, "timePicker")
        }.show(supportFragmentManager, "datePicker")
    }

    private fun saveStudySetWithFlashcards(nonEmptyFlashcards: List<FlashcardEntity>) {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val newStudySet = StudySetEntity(
            id = 0,
            userId = currentUserId,
            title = setTitle,
            description = setDescription,
            dueDate = setDueDate
        )

        // Insert the study set and get the generated ID
        studySetViewModel.insertStudySet(newStudySet) { studySetId ->
            // Update flashcards with the study set ID
            val flashcardsToSave = nonEmptyFlashcards.map { flashcard ->
                flashcard.copy(studySetId = studySetId.toInt())
            }

            // Insert flashcards
            flashcardsToSave.forEach { flashcard ->
                flashcardViewModel.insertFlashcard(flashcard)
            }

            // Schedule the notification
            if (setDueDate != null && setDueDate!! > System.currentTimeMillis()) {
                scheduleNotification(setDueDate!!, setTitle, studySetId.toInt())
            }

            Toast.makeText(this, "Study set saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateStudySetWithFlashcards(nonEmptyFlashcards: List<FlashcardEntity>) {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val updatedStudySet = StudySetEntity(
            id = studySetId,
            userId = currentUserId,
            title = setTitle,
            description = setDescription,
            dueDate = setDueDate
        )

        // Update existing study set
        studySetViewModel.updateStudySet(updatedStudySet)
        // Update flashcards
        updateFlashcardsInDatabase(nonEmptyFlashcards)

        // Schedule the notification
        if (setDueDate != null && setDueDate!! > System.currentTimeMillis()) {
            scheduleNotification(setDueDate!!, setTitle, studySetId)
        }

        Toast.makeText(this, "Study set updated successfully!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun updateFlashcardsInDatabase(nonEmptyFlashcards: List<FlashcardEntity>) {
        lifecycleScope.launch {
            // Fetch existing flashcards synchronously
            val existingFlashcards = flashcardViewModel.getFlashcardsByStudySetSync(studySetId)

            // Map of existing flashcards by ID
            val existingFlashcardMap = existingFlashcards.associateBy { it.id }

            // Flashcards currently in the adapter
            val currentFlashcardMap = nonEmptyFlashcards.associateBy { it.id }

            // Identify flashcards to delete
            val flashcardsToDelete = existingFlashcards.filter { it.id !in currentFlashcardMap.keys }

            // Identify flashcards to update or insert
            val flashcardsToUpsert = nonEmptyFlashcards.map { flashcard ->
                flashcard.copy(studySetId = studySetId)
            }

            // Delete removed flashcards
            flashcardsToDelete.forEach { flashcard ->
                flashcardViewModel.deleteFlashcard(flashcard)
            }

            // Insert or update flashcards
            flashcardsToUpsert.forEach { flashcard ->
                if (flashcard.id == 0) {
                    // New flashcard, insert
                    flashcardViewModel.insertFlashcard(flashcard)
                } else {
                    // Existing flashcard, update
                    flashcardViewModel.updateFlashcard(flashcard)
                }
            }
        }
    }

    private fun scheduleNotification(dueDateMillis: Long, studySetTitle: String, studySetId: Int) {
        // Check for notification permission (Android 13 and above)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Request permission
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_NOTIFICATION_PERMISSION
                )
                // You may need to handle rescheduling after permission is granted
                return
            }
        }

        // Cancel any existing alarm for this study set
        val intent = Intent(this, NotificationBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            studySetId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }

        // Proceed to schedule the new alarm
        val newIntent = Intent(this, NotificationBroadcastReceiver::class.java).apply {
            putExtra("STUDY_SET_TITLE", studySetTitle)
            putExtra("STUDY_SET_ID", studySetId)
        }

        val newPendingIntent = PendingIntent.getBroadcast(
            this,
            studySetId,
            newIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            dueDateMillis,
            newPendingIntent
        )
    }

    // Handle permission result
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, you may need to reschedule the notification
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
            } else {
                // Permission denied, inform the user
                Toast.makeText(
                    this,
                    "Permission denied to post notifications",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    // Handle back navigation
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish() // Close the activity and return to previous
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
