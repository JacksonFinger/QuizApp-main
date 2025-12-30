// MainActivity.kt
package eu.tutorials.quizapp.activities

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import eu.tutorials.quizapp.FlashcardApplication
import eu.tutorials.quizapp.R
import eu.tutorials.quizapp.adapters.OnStudySetDeleteListener
import eu.tutorials.quizapp.adapters.StudySetAdapter
import eu.tutorials.quizapp.broadcastreceivers.NotificationBroadcastReceiver
import eu.tutorials.quizapp.databinding.ActivityMainBinding
import eu.tutorials.quizapp.entities.StudySetEntity
import eu.tutorials.quizapp.utils.DatePickerFragment
import eu.tutorials.quizapp.utils.NotificationHelper
import eu.tutorials.quizapp.utils.TimePickerFragment
import eu.tutorials.quizapp.viewmodels.StudySetViewModel
import eu.tutorials.quizapp.viewmodels.StudySetViewModelFactory
import java.text.DateFormat
import java.util.*

class MainActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener,
    OnStudySetDeleteListener {

    private var binding: ActivityMainBinding? = null
    private lateinit var studySetAdapter: StudySetAdapter
    private var notificationTimeMillis: Long = 0

    private val studySetViewModel: StudySetViewModel by viewModels {
        StudySetViewModelFactory((application as FlashcardApplication).studySetRepository)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        // Initialize the notification channel
        NotificationHelper.createNotificationChannel(this)

        setUpActionBar()
        binding?.navView?.setNavigationItemSelectedListener(this)
        binding?.btnCreateSet?.setOnClickListener {
            showCreateSetDialog()
        }

        // Initialize RecyclerView
        studySetAdapter = StudySetAdapter(mutableListOf(), this, this)
        binding?.recyclerViewSets?.apply {
            adapter = studySetAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        // Observe study sets for the current user
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        studySetViewModel.getStudySetsByUser(currentUserId).observe(this) { studySets ->
            studySetAdapter.sets = studySets.toMutableList()
            studySetAdapter.notifyDataSetChanged()
        }
    }

    private fun setUpActionBar() {
        setSupportActionBar(findViewById(R.id.toolbar_main))
        findViewById<Toolbar>(R.id.toolbar_main).setNavigationIcon(R.drawable.ic_action_navigation_menu)
        findViewById<Toolbar>(R.id.toolbar_main).setNavigationOnClickListener {
            // toggle drawer
            toggleDrawer()
        }
    }

    private fun toggleDrawer() {
        if (binding?.drawerLayout?.isDrawerOpen(GravityCompat.START) == true) {
            binding?.drawerLayout?.closeDrawer(GravityCompat.START)
        } else {
            binding?.drawerLayout?.openDrawer(GravityCompat.START)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (binding?.drawerLayout?.isDrawerOpen(GravityCompat.START) == true) {
            binding?.drawerLayout?.closeDrawer(GravityCompat.START)
        } else {
            doubleBackToExit()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_my_profile -> {
                // Handle navigation to profile
            }
            R.id.nav_sign_out -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, IntroActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }
        }
        binding?.drawerLayout?.closeDrawer(GravityCompat.START)
        return true
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun showCreateSetDialog() {
        // Inflate custom layout
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_new_set, null)

        // Find views in dialog layout
        val etSetTitle = dialogView.findViewById<EditText>(R.id.etSetTitle)
        val etSetDescription = dialogView.findViewById<EditText>(R.id.etSetDescription)
        val btnDueDate = dialogView.findViewById<Button>(R.id.btnPickDate)

        // Create dialog
        val dialog = AlertDialog.Builder(this)
            .setTitle("Create New Study Set")
            .setView(dialogView)
            .setPositiveButton("CREATE", null)
            .setNegativeButton("CANCEL") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        // Show dialog
        dialog.show()

        // Customize button colors
        val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

        // Set colors for buttons
        positiveButton.setTextColor(getColor(R.color.green))
        negativeButton.setTextColor(getColor(R.color.red))

        // Create button logic
        positiveButton.setOnClickListener {
            val title = etSetTitle.text.toString().trim()
            val description = etSetDescription.text.toString().trim()

            if (title.isEmpty()) {
                etSetTitle.error = "Title is required!" // Highlight error
                etSetTitle.requestFocus()
            } else {
                val intent = Intent(this, CreateStudySetActivity::class.java)
                intent.putExtra("SET_TITLE", title)
                intent.putExtra("SET_DESCRIPTION", description)
                intent.putExtra("SET_DUE_DATE", notificationTimeMillis)
                startActivity(intent)
                dialog.dismiss()
            }
        }

        // Date picker button click listener
        btnDueDate.setOnClickListener {
            DatePickerFragment { calendar ->
                dateSet(calendar, btnDueDate)
            }.show(supportFragmentManager, "datePicker")
        }
    }

    private fun dateSet(calendar: Calendar, btnDueDate: Button) {
        // Open the time picker after the date is selected
        TimePickerFragment(calendar) { updatedCalendar ->
            // Pass the updated calendar to timeSet
            timeSet(updatedCalendar, btnDueDate)
        }.show(supportFragmentManager, "timePicker")
    }

    private fun timeSet(calendar: Calendar, btnDueDate: Button) {
        // Format the full date and time
        val formattedDateTime = DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT
        ).format(calendar.time)

        // Update the button text with the selected date and time
        btnDueDate.text = formattedDateTime

        // Save the notification time in milliseconds
        notificationTimeMillis = calendar.timeInMillis
    }

    override fun onStudySetDelete(studySet: StudySetEntity) {
        // Show confirmation dialog before deletion
        AlertDialog.Builder(this)
            .setTitle("Delete Study Set")
            .setMessage("Are you sure you want to delete this study set?")
            .setPositiveButton("Yes") { dialog, which ->
                // Delete the study set from the database
                studySetViewModel.deleteStudySet(studySet)

                // Remove the study set from the adapter's data set
                studySetAdapter.removeStudySet(studySet)

                // Cancel the scheduled notification
                cancelScheduledNotification(studySet.id)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun cancelScheduledNotification(studySetId: Int) {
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
    }
}
