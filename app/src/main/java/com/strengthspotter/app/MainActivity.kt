package com.strengthspotter.app

import android.os.Bundle
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.strengthspotter.app.ui.components.MetricItem
import com.strengthspotter.app.ui.components.StrengthCard
import com.strengthspotter.app.ui.components.StrengthPrimaryButton
import com.strengthspotter.app.ui.components.StrengthSecondaryButton
import com.strengthspotter.app.ui.theme.StrengthSpacing
import com.strengthspotter.app.ui.theme.StrengthSpotterTheme
import com.strengthspotter.app.data.characterStrengthCategories
import com.strengthspotter.app.data.characterStrengths

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel(this)
        requestNotificationPermission()
        enableEdgeToEdge()
        setContent {
            StrengthSpotterTheme(darkTheme = remember {
                getSharedPreferences(
                    "strength_spotter_settings",
                    android.content.Context.MODE_PRIVATE
                ).getBoolean("dark_mode", false)
            }) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StrengthSpotterEntry()
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }
    }
}

private const val NOTIFICATION_CHANNEL_ID = "strength_spotter_reminders"

private fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Strength Spotter reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily motivation, activities, goals and weekly reflection reminders"
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}

private fun showLocalNotification(
    context: Context,
    title: String,
    message: String,
    notificationId: Int
) {
    val intent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()
    NotificationManagerCompat.from(context).notify(notificationId, notification)
}

private fun scheduleReminder(
    context: Context,
    title: String,
    message: String,
    notificationId: Int
) {
    val alarmManager = context.getSystemService(AlarmManager::class.java)
    val intent = Intent(context, ReminderReceiver::class.java).apply {
        putExtra("title", title)
        putExtra("message", message)
        putExtra("notification_id", notificationId)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.setInexactRepeating(
        AlarmManager.RTC_WAKEUP,
        System.currentTimeMillis() + 60_000,
        AlarmManager.INTERVAL_DAY,
        pendingIntent
    )
}

private fun cancelReminder(context: Context, notificationId: Int) {
    val alarmManager = context.getSystemService(AlarmManager::class.java)
    val intent = Intent(context, ReminderReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.cancel(pendingIntent)
    NotificationManagerCompat.from(context).cancel(notificationId)
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title")
            ?: "Strength Spotter reminder"
        val message = intent.getStringExtra("message")
            ?: "Take a moment to practice your strengths."
        val id = intent.getIntExtra("notification_id", 1)
        showLocalNotification(context, title, message, id)
    }
}

@Composable
fun StrengthSpotterEntry() {
    var showSplash by remember { mutableStateOf(true) }
    var destination by remember { mutableStateOf(AppDestination.ONBOARDING) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
    } else when (destination) {
        AppDestination.ONBOARDING -> OnboardingScreen(
            onGetStarted = { destination = AppDestination.DASHBOARD },
            onLogin = { destination = AppDestination.LOGIN }
        )
        AppDestination.LOGIN -> LoginScreen(
            onBack = { destination = AppDestination.ONBOARDING },
            onForgotPassword = { destination = AppDestination.FORGOT_PASSWORD },
            onLoggedIn = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.FORGOT_PASSWORD -> ForgotPasswordScreen(
            onBack = { destination = AppDestination.LOGIN },
            onResetComplete = { destination = AppDestination.LOGIN }
        )
        AppDestination.DASHBOARD -> DashboardScreen(
            onOpenProfile = { destination = AppDestination.PROFILE },
            onOpenStrengths = { destination = AppDestination.STRENGTHS },
            onOpenQuiz = { destination = AppDestination.QUIZ },
            onOpenStudy = { destination = AppDestination.STUDY },
            onOpenWork = { destination = AppDestination.WORK },
            onOpenGoals = { destination = AppDestination.GOALS },
            onOpenHabits = { destination = AppDestination.HABITS },
            onOpenReflection = { destination = AppDestination.REFLECTION },
            onOpenReports = { destination = AppDestination.REPORTS },
            onOpenFavorites = { destination = AppDestination.FAVORITES },
            onOpenSettings = { destination = AppDestination.SETTINGS }
        )
        AppDestination.PROFILE -> ProfileScreen(
            onBack = { destination = AppDestination.DASHBOARD },
            onLogout = { destination = AppDestination.LOGIN }
        )
        AppDestination.STRENGTHS -> StrengthCategoriesScreen(
            onBack = { destination = AppDestination.DASHBOARD },
            onOpenStrength = { destination = AppDestination.STRENGTH_DETAIL }
        )
        AppDestination.STRENGTH_DETAIL -> StrengthDetailScreen(
            strengthName = selectedStrengthName,
            onBack = { destination = AppDestination.STRENGTHS }
        )
        AppDestination.QUIZ -> StrengthQuizScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.STUDY -> StudyImprovementScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.WORK -> WorkplaceDevelopmentScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.GOALS -> PersonalGoalsScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.HABITS -> HabitTrackerScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.REFLECTION -> WeeklyReflectionScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.REPORTS -> ProgressReportsScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.FAVORITES -> FavoritesScreen(
            onBack = { destination = AppDestination.DASHBOARD }
        )
        AppDestination.SETTINGS -> SettingsScreen(
            onBack = { destination = AppDestination.DASHBOARD },
            onOpenProfile = { destination = AppDestination.PROFILE },
            onOpenNotifications = { destination = AppDestination.NOTIFICATIONS }
        )
        AppDestination.NOTIFICATIONS -> NotificationPreferencesScreen(
            onBack = { destination = AppDestination.SETTINGS }
        )
    }
}

private enum class AppDestination {
    ONBOARDING,
    LOGIN,
    FORGOT_PASSWORD,
    DASHBOARD,
    PROFILE,
    STRENGTHS,
    STRENGTH_DETAIL,
    QUIZ,
    STUDY,
    WORK,
    GOALS,
    HABITS,
    REFLECTION,
    REPORTS,
    FAVORITES,
    SETTINGS,
    NOTIFICATIONS
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(
            "strength_spotter_settings",
            android.content.Context.MODE_PRIVATE
        )
    }
    var darkMode by remember {
        mutableStateOf(preferences.getBoolean("dark_mode", false))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Manage your app experience and account preferences.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.lg)) {
            Text("Appearance", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dark mode", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Use the dark color theme.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Switch(
                    checked = darkMode,
                    onCheckedChange = {
                        darkMode = it
                        preferences.edit()
                            .putBoolean("dark_mode", it)
                            .apply()
                    }
                )
            }
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text("Notifications", style = MaterialTheme.typography.titleLarge)
            Text(
                "Manage reminders for motivation, activities, goals and reflection.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            StrengthSecondaryButton(
                text = "Notification preferences",
                onClick = onOpenNotifications,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text("Account", style = MaterialTheme.typography.titleLarge)
            Text(
                "Edit profile details or manage account actions.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            StrengthSecondaryButton(
                text = "Account management",
                onClick = onOpenProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text("Privacy", style = MaterialTheme.typography.titleLarge)
            Text(
                "Strength Spotter stores assessments, goals, habits and preferences locally on this device. No account data is required to use the core experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text("App information", style = MaterialTheme.typography.titleLarge)
            Text(
                "Strength Spotter",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                "Version 1.0",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.xs)
            )
            Text(
                "A positive psychology app for discovering strengths and building meaningful habits.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
        }
    }
}

@Composable
fun NotificationPreferencesScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(
            "strength_spotter_notification_preferences",
            android.content.Context.MODE_PRIVATE
        )
    }
    var motivationEnabled by remember {
        mutableStateOf(preferences.getBoolean("motivation", true))
    }
    var activitiesEnabled by remember {
        mutableStateOf(preferences.getBoolean("activities", true))
    }
    var goalsEnabled by remember {
        mutableStateOf(preferences.getBoolean("goals", true))
    }
    var reflectionsEnabled by remember {
        mutableStateOf(preferences.getBoolean("reflections", true))
    }

    fun updatePreference(key: String, enabled: Boolean) {
        preferences.edit()
            .putBoolean(key, enabled)
            .apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Notification preferences",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        val items = listOf(
            "Daily motivation" to motivationEnabled,
            "Daily activities" to activitiesEnabled,
            "Goal reminders" to goalsEnabled,
            "Weekly reflection" to reflectionsEnabled
        )
        items.forEachIndexed { index, (label, enabled) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                androidx.compose.material3.Switch(
                    checked = enabled,
                    onCheckedChange = {
                        when (index) {
                            0 -> {
                                motivationEnabled = it
                                updatePreference("motivation", it)
                            }
                            1 -> {
                                activitiesEnabled = it
                                updatePreference("activities", it)
                            }
                            2 -> {
                                goalsEnabled = it
                                updatePreference("goals", it)
                            }
                            3 -> {
                                reflectionsEnabled = it
                                updatePreference("reflections", it)
                            }
                        }
                    }
                )
            }
        }
    }
}

private data class FavoriteItem(
    val id: String,
    val type: String,
    val title: String,
    val description: String
)

private fun favoritePreferences(context: android.content.Context) =
    context.getSharedPreferences(
        "strength_spotter_favorites",
        android.content.Context.MODE_PRIVATE
    )

private fun loadFavorites(context: android.content.Context): List<FavoriteItem> =
    favoritePreferences(context).getString("items", "")
        .orEmpty()
        .split("\n")
        .filter { it.isNotBlank() }
        .mapNotNull { serialized ->
            val fields = serialized.split("|")
            if (fields.size != 4) null else FavoriteItem(
                id = fields[0],
                type = fields[1],
                title = fields[2],
                description = fields[3]
            )
        }

private fun saveFavorites(
    context: android.content.Context,
    favorites: List<FavoriteItem>
) {
    favoritePreferences(context).edit()
        .putString(
            "items",
            favorites.joinToString("\n") {
                listOf(it.id, it.type, it.title, it.description)
                    .joinToString("|")
            }
        )
        .apply()
}

private fun toggleFavorite(
    context: android.content.Context,
    item: FavoriteItem
): Boolean {
    val favorites = loadFavorites(context).toMutableList()
    val exists = favorites.any { it.id == item.id }
    if (exists) {
        favorites.removeAll { it.id == item.id }
    } else {
        favorites.add(item)
    }
    saveFavorites(context, favorites)
    return !exists
}

private fun isFavorite(
    context: android.content.Context,
    id: String
): Boolean =
    loadFavorites(context).any { it.id == id }

@Composable
fun FavoritesScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var favorites by remember {
        mutableStateOf(loadFavorites(context))
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("All") }
    var sortAscending by remember { mutableStateOf(true) }
    val favoriteTypes = listOf("All", "Strength", "Motivation", "Activity")
    val visibleFavorites = favorites
        .filter {
            selectedType == "All" || it.type == selectedType
        }
        .filter {
            searchQuery.isBlank() ||
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
        .let { list ->
            if (sortAscending) list.sortedBy { it.title } else list.sortedByDescending { it.title }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Favorites",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Your saved strengths, motivations and activities.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search favorites") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.lg)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.sm)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
        ) {
            favoriteTypes.forEach { type ->
                androidx.compose.material3.FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type) }
                )
            }
            androidx.compose.material3.FilterChip(
                selected = sortAscending,
                onClick = { sortAscending = true },
                label = { Text("A-Z") }
            )
            androidx.compose.material3.FilterChip(
                selected = !sortAscending,
                onClick = { sortAscending = false },
                label = { Text("Z-A") }
            )
        }

        if (visibleFavorites.isEmpty()) {
            StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.xl)) {
                Text(
                    text = "No favorites yet",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Bookmark items from strengths, motivation and daily activities.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
            }
        } else {
            visibleFavorites.forEach { item ->
                StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                    Text(
                        text = item.type,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = StrengthSpacing.xs)
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = StrengthSpacing.sm)
                    )
                    StrengthSecondaryButton(
                        text = "Remove",
                        onClick = {
                            favorites = favorites.filter { it.id != item.id }
                            saveFavorites(context, favorites)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = StrengthSpacing.md)
                    )
                }
            }
        }
    }
}

private data class ProgressReport(
    val title: String,
    val assessmentCount: Int,
    val topStrengths: List<Pair<String, Int>>,
    val completedActivities: Int,
    val completedGoals: Int,
    val habitCompletions: Int,
    val generatedAt: String
)

private fun generateProgressReport(
    context: android.content.Context,
    monthly: Boolean
): ProgressReport {
    val quizPreferences = context.getSharedPreferences(
        "strength_spotter_quiz",
        android.content.Context.MODE_PRIVATE
    )
    val activityPreferences = context.getSharedPreferences(
        "strength_spotter_activities",
        android.content.Context.MODE_PRIVATE
    )
    val goalPreferences = context.getSharedPreferences(
        "strength_spotter_goals",
        android.content.Context.MODE_PRIVATE
    )
    val habitPreferences = context.getSharedPreferences(
        "strength_spotter_habits",
        android.content.Context.MODE_PRIVATE
    )

    val calendar = java.util.Calendar.getInstance()
    val periodDays = if (monthly) 30 else 7
    val dateFormatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    val periodDates = (0 until periodDays).map {
        val date = dateFormatter.format(calendar.time)
        calendar.add(java.util.Calendar.DAY_OF_YEAR, -1)
        date
    }
    val history = loadAssessmentHistory(quizPreferences)
    val topStrengths = history.firstOrNull()?.topStrengths?.take(5).orEmpty()
    val completedActivities = periodDates.sumOf { date ->
        activityPreferences.getStringSet("completed_$date", emptySet())?.size ?: 0
    }
    val completedGoals = loadPersonalGoals(goalPreferences).count { it.completed }
    val habitCompletions = periodDates.sumOf { date ->
        habitPreferences.getStringSet("completed_$date", emptySet())?.size ?: 0
    }
    val reportTitle = if (monthly) "Monthly progress report" else "Weekly progress report"
    val generatedAt = java.text.SimpleDateFormat(
        "MMM d, yyyy 'at' h:mm a",
        java.util.Locale.getDefault()
    ).format(java.util.Date())

    return ProgressReport(
        title = reportTitle,
        assessmentCount = history.size,
        topStrengths = topStrengths,
        completedActivities = completedActivities,
        completedGoals = completedGoals,
        habitCompletions = habitCompletions,
        generatedAt = generatedAt
    )
}

private fun reportAsText(report: ProgressReport): String =
    buildString {
        appendLine(report.title)
        appendLine("Generated: ${report.generatedAt}")
        appendLine()
        appendLine("Assessment history: ${report.assessmentCount} completed")
        appendLine("Top strengths:")
        if (report.topStrengths.isEmpty()) {
            appendLine("- No assessment results yet")
        } else {
            report.topStrengths.forEachIndexed { index, (strength, score) ->
                appendLine("${index + 1}. $strength - $score points")
            }
        }
        appendLine("Completed activities: ${report.completedActivities}")
        appendLine("Completed goals: ${report.completedGoals}")
        appendLine("Habit completions: ${report.habitCompletions}")
    }

@Composable
fun ProgressReportsScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var reportPeriod by remember { mutableStateOf("Weekly") }
    var report by remember {
        mutableStateOf(generateProgressReport(context, monthly = false))
    }
    var exportMessage by remember { mutableStateOf<String?>(null) }
    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument(
            "text/plain"
        )
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(reportAsText(report).toByteArray())
                }
            }.onSuccess {
                exportMessage = "Report exported successfully."
            }.onFailure {
                exportMessage = "Unable to export the report."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Progress reports",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Review and export your strength progress.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.md)
        ) {
            androidx.compose.material3.FilterChip(
                selected = reportPeriod == "Weekly",
                onClick = {
                    reportPeriod = "Weekly"
                    report = generateProgressReport(context, monthly = false)
                },
                label = { Text("Weekly") }
            )
            androidx.compose.material3.FilterChip(
                selected = reportPeriod == "Monthly",
                onClick = {
                    reportPeriod = "Monthly"
                    report = generateProgressReport(context, monthly = true)
                },
                label = { Text("Monthly") }
            )
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.lg)) {
            Text(report.title, style = MaterialTheme.typography.titleLarge)
            Text(
                "Generated ${report.generatedAt}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                "Assessment history: ${report.assessmentCount}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.lg)
            )
            Text(
                "Completed activities: ${report.completedActivities}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                "Completed goals: ${report.completedGoals}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                "Habit completions: ${report.habitCompletions}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                "Top strengths",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = StrengthSpacing.lg)
            )
            if (report.topStrengths.isEmpty()) {
                Text(
                    "No assessment results yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
            } else {
                report.topStrengths.forEachIndexed { index, (strength, score) ->
                    Text(
                        "${index + 1}. $strength - $score points",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = StrengthSpacing.sm)
                    )
                }
            }
        }

        StrengthPrimaryButton(
            text = "Export report",
            onClick = {
                val fileName = "${reportPeriod.lowercase()}-progress-report.txt"
                exportLauncher.launch(fileName)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.lg)
        )
        exportMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
        }
    }
}

private data class WeeklyReflection(
    val weekLabel: String,
    val strengthsUsed: String,
    val achievements: String,
    val completedActivities: String,
    val personalLearning: String
)

private fun currentWeekLabel(): String {
    val formatter = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.US)
    val calendar = java.util.Calendar.getInstance()
    calendar.set(java.util.Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
    val start = calendar.time
    calendar.add(java.util.Calendar.DAY_OF_YEAR, 6)
    val end = calendar.time
    return "${formatter.format(start)} - ${formatter.format(end)}"
}

private fun loadWeeklyReflections(
    preferences: android.content.SharedPreferences
): List<WeeklyReflection> =
    preferences.getString("reflections", "")
        .orEmpty()
        .split("\n")
        .filter { it.isNotBlank() }
        .mapNotNull { serialized ->
            val fields = serialized.split("~")
            if (fields.size != 5) null else WeeklyReflection(
                weekLabel = fields[0],
                strengthsUsed = fields[1],
                achievements = fields[2],
                completedActivities = fields[3],
                personalLearning = fields[4]
            )
        }

private fun serializeWeeklyReflections(
    reflections: List<WeeklyReflection>
): String =
    reflections.joinToString("\n") { reflection ->
        listOf(
            reflection.weekLabel,
            reflection.strengthsUsed,
            reflection.achievements,
            reflection.completedActivities,
            reflection.personalLearning
        ).joinToString("~")
            .replace("\n", " ")
            .replace("~", " ")
    }

@Composable
fun WeeklyReflectionScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(
            "strength_spotter_reflections",
            android.content.Context.MODE_PRIVATE
        )
    }
    val weekLabel = remember { currentWeekLabel() }
    var reflections by remember {
        mutableStateOf(loadWeeklyReflections(preferences))
    }
    var strengthsUsed by remember { mutableStateOf("") }
    var achievements by remember { mutableStateOf("") }
    var completedActivities by remember { mutableStateOf("") }
    var personalLearning by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    fun saveReflections() {
        preferences.edit()
            .putString("reflections", serializeWeeklyReflections(reflections))
            .apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Weekly reflection",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = weekLabel,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.lg)) {
            Text(
                text = "This week's reflection",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = strengthsUsed,
                onValueChange = {
                    strengthsUsed = it
                    validationMessage = null
                },
                label = { Text("Character strengths used") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            OutlinedTextField(
                value = achievements,
                onValueChange = {
                    achievements = it
                    validationMessage = null
                },
                label = { Text("Achievements") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            OutlinedTextField(
                value = completedActivities,
                onValueChange = {
                    completedActivities = it
                    validationMessage = null
                },
                label = { Text("Completed activities") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            OutlinedTextField(
                value = personalLearning,
                onValueChange = {
                    personalLearning = it
                    validationMessage = null
                },
                label = { Text("Personal learning") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            StrengthPrimaryButton(
                text = "Save reflection",
                enabled = strengthsUsed.isNotBlank() &&
                    achievements.isNotBlank() &&
                    completedActivities.isNotBlank() &&
                    personalLearning.isNotBlank(),
                onClick = {
                    val reflection = WeeklyReflection(
                        weekLabel = weekLabel,
                        strengthsUsed = strengthsUsed.trim(),
                        achievements = achievements.trim(),
                        completedActivities = completedActivities.trim(),
                        personalLearning = personalLearning.trim()
                    )
                    reflections = listOf(reflection) +
                        reflections.filter { it.weekLabel != weekLabel }
                    saveReflections()
                    validationMessage = "Weekly reflection saved."
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg)
            )
            validationMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
            }
        }

        if (reflections.isNotEmpty()) {
            Text(
                text = "Past reflections",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = StrengthSpacing.xl)
            )
            reflections.forEach { reflection ->
                StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                    Text(
                        text = reflection.weekLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Strengths used: ${reflection.strengthsUsed}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = StrengthSpacing.sm)
                    )
                    Text(
                        text = "Achievements: ${reflection.achievements}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = StrengthSpacing.sm)
                    )
                    Text(
                        text = "Completed activities: ${reflection.completedActivities}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = StrengthSpacing.sm)
                    )
                    Text(
                        text = "Personal learning: ${reflection.personalLearning}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = StrengthSpacing.sm)
                    )
                }
            }
        }
    }
}

private data class StrengthHabit(
    val id: String,
    val name: String,
    val strength: String,
    val description: String
)

private val strengthHabits = listOf(
    StrengthHabit("gratitude", "Write one gratitude note", "Gratitude", "Notice a good thing and thank the person or experience behind it."),
    StrengthHabit("curiosity", "Ask a thoughtful question", "Curiosity", "Explore an unfamiliar idea or ask for a deeper explanation."),
    StrengthHabit("kindness", "Complete one kind act", "Kindness", "Help or encourage someone in a small, meaningful way."),
    StrengthHabit("perseverance", "Practice for 10 minutes", "Perseverance", "Continue a worthwhile task even when progress feels slow."),
    StrengthHabit("teamwork", "Support a teammate", "Teamwork", "Share an update, offer help or invite another perspective.")
)

private fun weekDateKeys(): List<String> {
    val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    val calendar = java.util.Calendar.getInstance()
    calendar.set(java.util.Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
    return (0 until 7).map {
        val date = formatter.format(calendar.time)
        calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        date
    }
}

@Composable
fun HabitTrackerScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(
            "strength_spotter_habits",
            android.content.Context.MODE_PRIVATE
        )
    }
    val todayKey = remember {
        java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.US
        ).format(java.util.Date())
    }
    val weekKeys = remember { weekDateKeys() }
    var completionsByDay by remember {
        mutableStateOf<Map<String, MutableSet<String>>>(
            weekKeys.associateWith { date ->
                preferences.getStringSet("completed_$date", emptySet())
                    ?.map { it }
                    ?.toMutableSet()
                    ?: mutableSetOf()
            }
        )
    }

    fun saveCompletions() {
        val editor = preferences.edit()
        completionsByDay.forEach { (date, completions) ->
            editor.putStringSet("completed_$date", completions)
        }
        editor.apply()
    }

    val completedToday = completionsByDay[todayKey]?.size ?: 0
    val weeklyCompletions = completionsByDay.values.sumOf { it.size }
    val weeklyTarget = strengthHabits.size * weekKeys.size
    val dailyProgress = completedToday.toFloat() / strengthHabits.size
    val weeklyProgress = weeklyCompletions.toFloat() / weeklyTarget

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Strength habits",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Practice small actions connected to your character strengths.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.lg)) {
            Text("Today", style = MaterialTheme.typography.titleLarge)
            Text(
                "$completedToday of ${strengthHabits.size} habits completed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            LinearProgressIndicator(
                progress = dailyProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.sm)
            )
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text("This week", style = MaterialTheme.typography.titleLarge)
            Text(
                "$weeklyCompletions of $weeklyTarget possible completions",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            LinearProgressIndicator(
                progress = weeklyProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.sm)
            )
        }

        strengthHabits.forEach { habit ->
            val habitFavoriteId = "habit:${habit.id}"
            val completedTodayForHabit =
                completionsByDay[todayKey]?.contains(habit.id) == true
            StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                Text(habit.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    habit.strength,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = StrengthSpacing.xs)
                )
                Text(
                    habit.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
                StrengthPrimaryButton(
                    text = if (completedTodayForHabit) "Completed today" else "Mark complete",
                    enabled = !completedTodayForHabit,
                    onClick = {
                        val updated = completionsByDay[todayKey]
                            ?.toMutableSet()
                            ?: mutableSetOf()
                        updated.add(habit.id)
                        completionsByDay = completionsByDay.toMutableMap().also {
                            it[todayKey] = updated
                        }
                        saveCompletions()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.md)
                )
                StrengthSecondaryButton(
                    text = if (isFavorite(context, habitFavoriteId)) {
                        "Remove favorite"
                    } else {
                        "Favorite activity"
                    },
                    onClick = {
                        toggleFavorite(
                            context,
                            FavoriteItem(
                                id = habitFavoriteId,
                                type = "Activity",
                                title = habit.name,
                                description = habit.description
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.sm)
                )
            }
        }

        Text(
            text = "Weekly completion",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.xl)
        )
        weekKeys.forEach { date ->
            val count = completionsByDay[date]?.size ?: 0
            Text(
                text = "$date: $count/${strengthHabits.size}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
        }
    }
}

private data class PersonalGoal(
    val id: Long,
    val title: String,
    val category: String,
    val deadline: String,
    val completed: Boolean = false
)

private val goalCategories = listOf(
    "Study",
    "Career",
    "Health",
    "Personal",
    "Relationships"
)

@Composable
fun PersonalGoalsScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(
            "strength_spotter_goals",
            android.content.Context.MODE_PRIVATE
        )
    }
    var goals by remember {
        mutableStateOf(loadPersonalGoals(preferences))
    }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(goalCategories.first()) }
    var deadline by remember { mutableStateOf("") }
    var editingGoalId by remember { mutableStateOf<Long?>(null) }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    fun saveGoals() {
        preferences.edit()
            .putString("goals", serializePersonalGoals(goals))
            .apply()
    }

    fun resetForm() {
        title = ""
        category = goalCategories.first()
        deadline = ""
        editingGoalId = null
        validationMessage = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Personal goals",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Create clear goals, set deadlines and track completion.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.lg)) {
            Text(
                text = if (editingGoalId == null) "Create a goal" else "Edit goal",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    validationMessage = null
                },
                label = { Text("Goal") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = StrengthSpacing.md)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
            ) {
                goalCategories.forEach { goalCategory ->
                    androidx.compose.material3.FilterChip(
                        selected = category == goalCategory,
                        onClick = { category = goalCategory },
                        label = { Text(goalCategory) }
                    )
                }
            }
            OutlinedTextField(
                value = deadline,
                onValueChange = {
                    deadline = it
                    validationMessage = null
                },
                label = { Text("Deadline (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            StrengthPrimaryButton(
                text = if (editingGoalId == null) "Add goal" else "Save changes",
                enabled = title.isNotBlank() && deadline.isNotBlank(),
                onClick = {
                    if (!isValidDeadline(deadline)) {
                        validationMessage = "Enter a valid deadline in YYYY-MM-DD format."
                        return@StrengthPrimaryButton
                    }
                    if (editingGoalId == null) {
                        goals = goals + PersonalGoal(
                            id = System.currentTimeMillis(),
                            title = title.trim(),
                            category = category,
                            deadline = deadline.trim()
                        )
                    } else {
                        goals = goals.map {
                            if (it.id == editingGoalId) {
                                it.copy(
                                    title = title.trim(),
                                    category = category,
                                    deadline = deadline.trim()
                                )
                            } else {
                                it
                            }
                        }
                    }
                    saveGoals()
                    resetForm()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            validationMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
            }
        }

        val completedCount = goals.count { it.completed }
        Text(
            text = "Goal progress",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.xl)
        )
        Text(
            text = "$completedCount of ${goals.size} completed",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )
        LinearProgressIndicator(
            progress = if (goals.isEmpty()) 0f else completedCount.toFloat() / goals.size,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.sm)
        )

        goals.forEach { goal ->
            StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                Text(goal.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${goal.category} • Due ${goal.deadline}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = StrengthSpacing.xs)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
                ) {
                    StrengthSecondaryButton(
                        text = if (goal.completed) "Completed" else "Complete",
                        enabled = !goal.completed,
                        onClick = {
                            goals = goals.map {
                                if (it.id == goal.id) it.copy(completed = true) else it
                            }
                            saveGoals()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    StrengthSecondaryButton(
                        text = "Edit",
                        onClick = {
                            title = goal.title
                            category = goal.category
                            deadline = goal.deadline
                            editingGoalId = goal.id
                            validationMessage = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                StrengthSecondaryButton(
                    text = "Delete",
                    onClick = {
                        goals = goals.filter { it.id != goal.id }
                        saveGoals()
                        if (editingGoalId == goal.id) resetForm()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.sm)
                )
            }
        }
    }
}

private fun isValidDeadline(deadline: String): Boolean =
    deadline.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) &&
        runCatching {
            java.time.LocalDate.parse(deadline)
        }.isSuccess

private fun serializePersonalGoals(goals: List<PersonalGoal>): String =
    goals.joinToString("|") { goal ->
        listOf(
            goal.id.toString(),
            goal.title.replace(":", " "),
            goal.category,
            goal.deadline,
            goal.completed.toString()
        ).joinToString(":")
    }

private fun loadPersonalGoals(
    preferences: android.content.SharedPreferences
): List<PersonalGoal> =
    preferences.getString("goals", "")
        .orEmpty()
        .split("|")
        .filter { it.isNotBlank() }
        .mapNotNull { serialized ->
            val fields = serialized.split(":")
            if (fields.size != 5) {
                null
            } else {
                PersonalGoal(
                    id = fields[0].toLongOrNull() ?: return@mapNotNull null,
                    title = fields[1],
                    category = fields[2],
                    deadline = fields[3],
                    completed = fields[4].toBooleanStrictOrNull() ?: false
                )
            }
        }

private data class WorkplaceSkill(
    val name: String,
    val description: String,
    val practice: String,
    val reflectionPrompt: String
)

private val workplaceSkills = listOf(
    WorkplaceSkill(
        "Teamwork",
        "Collaborate openly, share responsibility and help the group succeed.",
        "Offer support to a teammate and ask how you can contribute.",
        "What helped the team communicate and make progress?"
    ),
    WorkplaceSkill(
        "Leadership",
        "Set a clear direction, encourage others and create accountability.",
        "Clarify one goal and invite the team to contribute ideas.",
        "How did your guidance help others feel supported?"
    ),
    WorkplaceSkill(
        "Creativity",
        "Generate useful ideas and improve existing approaches.",
        "List three alternative ways to solve a current work challenge.",
        "Which idea could create the most practical value?"
    ),
    WorkplaceSkill(
        "Communication",
        "Share ideas clearly, listen actively and confirm understanding.",
        "Summarize a message, ask a clarifying question and confirm the next step.",
        "Was your message clear and did you listen without interruption?"
    ),
    WorkplaceSkill(
        "Problem Solving",
        "Define the issue, evaluate evidence and choose a practical solution.",
        "Break a problem into facts, causes, options and a first action.",
        "What evidence supports your next action?"
    )
)

@Composable
fun WorkplaceDevelopmentScreen(onBack: () -> Unit) {
    var selectedSkill by remember { mutableStateOf(workplaceSkills.first()) }
    var completedSkills by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Workplace development",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Build practical skills for stronger teamwork and professional growth.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.lg)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
        ) {
            workplaceSkills.forEach { skill ->
                androidx.compose.material3.FilterChip(
                    selected = skill.name == selectedSkill.name,
                    onClick = { selectedSkill = skill },
                    label = { Text(skill.name) }
                )
            }
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.lg)) {
            Text(
                text = selectedSkill.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = selectedSkill.description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                text = "Practice",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = StrengthSpacing.lg)
            )
            Text(
                text = selectedSkill.practice,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                text = "Reflection",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = StrengthSpacing.lg)
            )
            Text(
                text = selectedSkill.reflectionPrompt,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            StrengthPrimaryButton(
                text = if (completedSkills.contains(selectedSkill.name)) {
                    "Practice completed"
                } else {
                    "Mark practice complete"
                },
                enabled = !completedSkills.contains(selectedSkill.name),
                onClick = {
                    completedSkills = completedSkills + selectedSkill.name
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg)
            )
        }

        Text(
            text = "Development progress",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.xl)
        )
        Text(
            text = "${completedSkills.size} of ${workplaceSkills.size} skills practiced",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )
        LinearProgressIndicator(
            progress = completedSkills.size.toFloat() / workplaceSkills.size,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.sm)
        )
    }
}

private data class StudyActivity(
    val title: String,
    val description: String,
    val minutes: Int
)

private val studyConcentrationActivities = listOf(
    StudyActivity(
        "Focus timer",
        "Study one topic for 25 minutes, then take a 5-minute break.",
        25
    ),
    StudyActivity(
        "Distraction reset",
        "Put away notifications and write down any distracting thought for later.",
        5
    ),
    StudyActivity(
        "Active recall",
        "Close your notes and explain one concept without looking.",
        10
    )
)

private val studyLearningSuggestions = listOf(
    "Explain a difficult concept in simple language.",
    "Use spaced repetition to review earlier material.",
    "Create a small example for every new formula or idea.",
    "Teach a topic to a friend or study partner.",
    "Review mistakes and write the reason for each correction."
)

@Composable
fun StudyImprovementScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences(
            "strength_spotter_study",
            android.content.Context.MODE_PRIVATE
        )
    }
    var goalMinutes by remember {
        mutableStateOf(preferences.getInt("goal_minutes", 60))
    }
    var completedMinutes by remember {
        mutableStateOf(preferences.getInt("completed_minutes", 0))
    }
    var completedActivities by remember {
        mutableStateOf<Set<String>>(
            preferences.getStringSet("completed_activities", emptySet())
                ?.toSet()
                ?: emptySet()
        )
    }
    var goalInput by remember { mutableStateOf(goalMinutes.toString()) }
    var message by remember { mutableStateOf<String?>(null) }

    fun saveProgress() {
        preferences.edit()
            .putInt("goal_minutes", goalMinutes)
            .putInt("completed_minutes", completedMinutes)
            .putStringSet("completed_activities", completedActivities)
            .apply()
    }

    val progress = (completedMinutes.toFloat() / goalMinutes.coerceAtLeast(1))
        .coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Study improvement",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Build focus, learn with purpose and track meaningful study progress.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.lg)) {
            Text("Today's study goal", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = goalInput,
                onValueChange = { goalInput = it },
                label = { Text("Minutes") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            StrengthSecondaryButton(
                text = "Save goal",
                onClick = {
                    val minutes = goalInput.toIntOrNull()
                    if (minutes == null || minutes !in 15..480) {
                        message = "Enter a goal from 15 to 480 minutes."
                    } else {
                        goalMinutes = minutes
                        saveProgress()
                        message = "Study goal saved."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            Text(
                text = "$completedMinutes of $goalMinutes minutes",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = StrengthSpacing.lg)
            )
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.sm)
            )
        }

        Text(
            text = "Concentration activities",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.xl)
        )
        studyConcentrationActivities.forEach { activity ->
            val completed = completedActivities.contains(activity.title)
            StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                Text(activity.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    activity.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
                Text(
                    "${activity.minutes} minutes",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
                StrengthPrimaryButton(
                    text = if (completed) "Completed" else "Complete activity",
                    enabled = !completed,
                    onClick = {
                        completedActivities = completedActivities + activity.title
                        completedMinutes += activity.minutes
                        saveProgress()
                        message = "${activity.title} completed."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.md)
                )
            }
        }

        Text(
            text = "Learning suggestions",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.xl)
        )
        studyLearningSuggestions.forEach { suggestion ->
            StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                Text(
                    suggestion,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.lg)
            )
        }
    }
}

private var selectedStrengthName = characterStrengths.first().name

@Composable
fun StrengthDetailScreen(
    strengthName: String,
    onBack: () -> Unit
) {
    val strength = characterStrengths.first { it.name == strengthName }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Box(
            modifier = Modifier
                .padding(top = StrengthSpacing.lg)
                .size(72.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = strength.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Text(
            text = strength.name,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.lg)
        )
        Text(
            text = strength.category,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = StrengthSpacing.xs)
        )
        DetailSection("Meaning", strength.meaning)
        DetailSection("Example", strength.example)
        DetailSection("Daily life", strength.dailyLife)
        DetailSection("Studies", strength.studies)
        DetailSection("Work", strength.work)
    }
}

@Composable
private fun DetailSection(title: String, content: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = StrengthSpacing.lg)
    )
    Text(
        text = content,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = StrengthSpacing.sm)
    )
}

private data class QuizQuestion(
    val prompt: String,
    val choices: List<String>,
    val strength: String,
    val choiceWeights: List<Int>
)

private val quizQuestions = listOf(
    QuizQuestion(
        "When facing a difficult problem, I usually:",
        listOf("Try a new approach", "Look for proven solutions", "Ask others for input", "Take time to reflect"),
        "Creativity",
        listOf(4, 2, 3, 1)
    ),
    QuizQuestion(
        "I feel most energized when:",
        listOf("Learning something unfamiliar", "Helping a friend", "Working toward a goal", "Enjoying a beautiful moment"),
        "Zest",
        listOf(3, 2, 4, 1)
    ),
    QuizQuestion(
        "When a friend makes a mistake, I tend to:",
        listOf("Understand their perspective", "Encourage them to improve", "Give them another chance", "Keep my feelings private"),
        "Forgiveness",
        listOf(3, 2, 4, 1)
    ),
    QuizQuestion(
        "In a group project, I naturally:",
        listOf("Help everyone contribute", "Organize the plan", "Make sure rules are fair", "Create imaginative ideas"),
        "Teamwork",
        listOf(4, 3, 3, 2)
    ),
    QuizQuestion(
        "My strongest response to a setback is to:",
        listOf("Keep working toward the goal", "Find meaning in the experience", "Ask for support", "Try a different strategy"),
        "Perseverance",
        listOf(4, 3, 2, 3)
    ),
    QuizQuestion(
        "I am most grateful for:",
        listOf("People who support me", "Opportunities to learn", "Moments of beauty", "The ability to grow"),
        "Gratitude",
        listOf(4, 3, 3, 2)
    )
)

private data class AssessmentHistoryEntry(
        val completedAt: String,
        val topStrengths: List<Pair<String, Int>>
    )

private data class DailyStrengthActivity(
        val title: String,
        val description: String,
        val strength: String
    ) {
        val id: String = "$strength:$title"
    }

private fun formatAssessmentDate(timestamp: Long): String =
        java.text.SimpleDateFormat(
            "MMM d, yyyy 'at' h:mm a",
            java.util.Locale.getDefault()
        ).format(java.util.Date(timestamp))

private fun buildDailyMotivation(context: android.content.Context): String {
        val preferences = context.getSharedPreferences(
            "strength_spotter_quiz",
            android.content.Context.MODE_PRIVATE
        )
        val today = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.US
        ).format(java.util.Date())
        val storedDate = preferences.getString("daily_motivation_date", null)
        val storedMessage = preferences.getString("daily_motivation_message", null)

        if (storedDate == today && !storedMessage.isNullOrBlank()) {
            return storedMessage
        }

        val history = loadAssessmentHistory(preferences)
        val topStrengthNames = history.firstOrNull()?.topStrengths
            ?.take(3)
            ?.map { it.first }
            .orEmpty()

        val fallbackStrengths = listOf("Creativity", "Curiosity", "Perseverance")
        val selectedStrengths = topStrengthNames.ifEmpty { fallbackStrengths }
        val daySeed = today.hashCode()
        val selectedStrength = selectedStrengths[
            kotlin.math.abs(daySeed % selectedStrengths.size)
        ]
        val messages = mapOf(
            "Creativity" to listOf(
                "Use your creativity today: turn one ordinary challenge into an opportunity to try a fresh approach.",
                "Let creativity guide you. Look for a new angle, a better question or a small idea worth exploring."
            ),
            "Curiosity" to listOf(
                "Let curiosity lead today. Ask one thoughtful question and follow where it takes you.",
                "Explore something unfamiliar today. Your curiosity can reveal a useful new perspective."
            ),
            "Perseverance" to listOf(
                "Your perseverance matters. Take one steady step forward, even if progress feels small.",
                "Keep going with purpose today. Consistent effort will move you closer to what matters."
            ),
            "Zest" to listOf(
                "Bring zest to today's plans. Choose one activity that energizes you and give it your full attention.",
                "Approach today with enthusiasm. Your energy can make meaningful progress feel possible."
            ),
            "Gratitude" to listOf(
                "Notice one good thing today and express gratitude to someone who contributes to it.",
                "Let gratitude shape your perspective. Pause to appreciate a benefit you might otherwise overlook."
            ),
            "Teamwork" to listOf(
                "Use teamwork today. Offer support, invite another perspective and move toward a shared goal.",
                "Strengthen a relationship by contributing openly and helping someone reach a shared goal."
            ),
            "Forgiveness" to listOf(
                "Let forgiveness lighten today's load. Release a small resentment while keeping healthy boundaries.",
                "Choose one constructive way to repair or release tension today."
            )
        )
        val strengthMessages = messages[selectedStrength]
            ?: listOf(
                "Let $selectedStrength guide today's choices and help you act with intention.",
                "Use $selectedStrength in one meaningful moment today."
            )
        val message = strengthMessages[
            kotlin.math.abs(daySeed / 7 % strengthMessages.size)
        ]

        preferences.edit()
            .putString("daily_motivation_date", today)
            .putString("daily_motivation_message", message)
            .apply()
        return message
}

    private fun assessmentHistoryKey(index: Int): String =
        "assessment_history_$index"

    private fun loadAssessmentHistory(
        preferences: android.content.SharedPreferences
    ): List<AssessmentHistoryEntry> {
        val count = preferences.getInt("assessment_history_count", 0)
        return (0 until count).mapNotNull { index ->
            val serialized = preferences.getString(assessmentHistoryKey(index), null)
                ?: return@mapNotNull null
            val parts = serialized.split("|")
            if (parts.size < 2) {
                null
            } else {
                val date = parts.first()
                val strengthParts = parts.drop(1).mapNotNull {
                    val pair = it.split(":")
                    if (pair.size == 2) pair[0] to (pair[1].toIntOrNull() ?: 0) else null
                }
                AssessmentHistoryEntry(date, strengthParts)
            }
        }
    }

    private fun saveAssessmentHistory(
        preferences: android.content.SharedPreferences,
        history: List<AssessmentHistoryEntry>
    ) {
        val editor = preferences.edit()
        editor.putInt("assessment_history_count", history.size)
        history.forEachIndexed { index, entry ->
            val strengths = entry.topStrengths.joinToString("|") {
                "${it.first}:${it.second}"
            }
            editor.putString(
                assessmentHistoryKey(index),
                "${entry.completedAt}|$strengths"
            )
        }
        editor.apply()
    }

    private fun archiveCurrentAssessment(
        preferences: android.content.SharedPreferences,
        strengths: List<Pair<String, Int>>
    ) {
        val history = loadAssessmentHistory(preferences).toMutableList()
        history.add(
            0,
            AssessmentHistoryEntry(
                completedAt = formatAssessmentDate(System.currentTimeMillis()),
                topStrengths = strengths.take(5)
            )
        )
        saveAssessmentHistory(preferences, history.take(20))
    }

@Composable
fun StrengthQuizScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("strength_spotter_quiz", android.content.Context.MODE_PRIVATE)
    }
    var currentQuestion by remember {
        mutableStateOf(preferences.getInt("current_question", 0))
    }
    var answers by remember {
        mutableStateOf(
            preferences.getString("answers", "")!!
                .split("|")
                .filter { it.isNotBlank() }
                .toMutableList()
        )
    }
    var completed by remember {
        mutableStateOf(preferences.getBoolean("completed", false))
    }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    var history by remember {
        mutableStateOf(loadAssessmentHistory(preferences))
    }

    val strengthScores: List<Pair<String, Int>> = remember(answers, completed) {
        if (!completed) {
            emptyList()
        } else {
            quizQuestions.indices
                .filter { answers.getOrNull(it) != null }
                .groupBy { quizQuestions[it].strength }
                .mapValues { (_, indexes) ->
                    indexes.sumOf { index ->
                        val choiceIndex = quizQuestions[index].choices.indexOf(answers[index])
                        quizQuestions[index].choiceWeights.getOrElse(choiceIndex) { 0 }
                    }
                }
                .toList()
                .sortedByDescending { it.second }
        }
    }

    fun saveProgress() {
        preferences.edit()
            .putInt("current_question", currentQuestion)
            .putString("answers", answers.joinToString("|"))
            .putBoolean("completed", completed)
            .apply()
    }

    fun finishAssessment() {
        archiveCurrentAssessment(preferences, strengthScores)
        history = loadAssessmentHistory(preferences)
        completed = true
        saveProgress()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Character strength assessment",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text(
            text = "Choose the answer that feels most like you.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        if (completed) {
            StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.xl)) {
                Text(
                    text = "Assessment complete",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Your answers are saved on this device. Revisit the quiz anytime to reflect on your strengths.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
                strengthScores.take(5).forEachIndexed { index, (strength, score) ->
                    val strengthDetails = characterStrengths.firstOrNull {
                        it.name == strength
                    }
                    StrengthCard(
                        modifier = Modifier.padding(top = StrengthSpacing.md)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(StrengthSpacing.md))
                            Icon(
                                imageVector = strengthDetails?.icon
                                    ?: Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .padding(start = StrengthSpacing.md)
                                    .weight(1f)
                            ) {
                                Text(
                                    text = strength,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "${score} assessment points",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = strengthDetails?.description
                                ?: "A personal strength reflected in your assessment answers.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = StrengthSpacing.md)
                        )
                        Text(
                            text = personalizedStrengthExplanation(
                                strength = strength,
                                rank = index + 1
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = StrengthSpacing.sm)
                        )
                    }
                }
                val previousAssessment = history.getOrNull(1)
                if (previousAssessment != null) {
                    Text(
                        text = "Compared with your previous assessment",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = StrengthSpacing.xl)
                    )
                    StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                        strengthScores.take(5).forEach { (strength, score) ->
                            val previousScore = previousAssessment.topStrengths
                                .firstOrNull { it.first == strength }
                                ?.second
                            val comparison = if (previousScore == null) {
                                "New in your top five"
                            } else {
                                val difference = score - previousScore
                                when {
                                    difference > 0 -> "+$difference points"
                                    difference < 0 -> "$difference points"
                                    else -> "No change"
                                }
                            }
                            Text(
                                text = "$strength: $comparison",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = StrengthSpacing.xs)
                            )
                        }
                    }
                }
                if (history.isNotEmpty()) {
                    Text(
                        text = "Previous assessments",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = StrengthSpacing.xl)
                    )
                    history.forEachIndexed { index, entry ->
                        StrengthCard(
                            modifier = Modifier.padding(top = StrengthSpacing.md)
                        ) {
                            Text(
                                text = entry.completedAt,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = entry.topStrengths.joinToString(" • ") {
                                    "${it.first} (${it.second})"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = StrengthSpacing.sm)
                            )
                            if (index == 0) {
                                Text(
                                    text = "Latest previous result",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                                )
                            }
                        }
                    }
                }
                StrengthSecondaryButton(
                    text = "Retake quiz",
                    onClick = {
                        currentQuestion = 0
                        answers = mutableListOf()
                        completed = false
                        validationMessage = null
                        saveProgress()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.lg)
                )
            }

            return
        }

        val question = quizQuestions[currentQuestion]
        val progress = (currentQuestion + 1).toFloat() / quizQuestions.size
        Text(
            text = "Question ${currentQuestion + 1} of ${quizQuestions.size}",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = StrengthSpacing.lg)
        )
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.sm)
        )
        Text(
            text = question.prompt,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.xl)
        )

        question.choices.forEach { choice ->
            val selected = answers.getOrNull(currentQuestion) == choice
            androidx.compose.material3.OutlinedCard(
                onClick = {
                    if (answers.size <= currentQuestion) {
                        answers = (answers + choice).toMutableList()
                    } else {
                        answers = answers.toMutableList().also {
                            it[currentQuestion] = choice
                        }
                    }

                    saveProgress()
                },
                border = androidx.compose.foundation.BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            ) {
                Text(
                    text = choice,
                    modifier = Modifier.padding(StrengthSpacing.md),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.xl),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.md)
        ) {
            StrengthSecondaryButton(
                text = "Previous",
                onClick = {
                    if (currentQuestion > 0) currentQuestion--
                    saveProgress()
                },
                enabled = currentQuestion > 0,
                modifier = Modifier.weight(1f)
            )
            StrengthPrimaryButton(
                text = if (currentQuestion == quizQuestions.lastIndex) "Finish" else "Next",
                enabled = answers.getOrNull(currentQuestion) != null,
                onClick = {
                    if (currentQuestion < quizQuestions.lastIndex) {
                        currentQuestion++
                    } else {
                        val incompleteCount = quizQuestions.indices.count {
                            answers.getOrNull(it) == null
                        }
                        if (incompleteCount > 0) {
                            validationMessage =
                                "Complete all $incompleteCount remaining question(s) before finishing."
                            return@StrengthPrimaryButton
                        }
                        finishAssessment()
                        validationMessage = null
                    }
                    saveProgress()
                },
                modifier = Modifier.weight(1f)
            )
        }
        validationMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.md)
            )
        }
    }
}

@Composable
fun StrengthCategoriesScreen(
    onBack: () -> Unit,
    onOpenStrength: () -> Unit = {}
) {
    var selectedCategory by remember {
        mutableStateOf(characterStrengthCategories.first())
    }
    var searchQuery by remember { mutableStateOf("") }
    var sortAscending by remember { mutableStateOf(true) }

    val strengths = characterStrengths
        .filter { it.category == selectedCategory }
        .filter {
            searchQuery.isBlank() ||
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
        .let { list ->
            if (sortAscending) list.sortedBy { it.name } else list.sortedByDescending { it.name }
        }
    val context = androidx.compose.ui.platform.LocalContext.current
    var favoriteIds by remember {
        mutableStateOf(loadFavorites(context).map { it.id }.toSet())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = StrengthSpacing.md)
            .verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Text(
            text = "Character strengths",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "Explore all 24 VIA character strengths across six categories.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search strengths") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.lg)
        )
        Row(
            modifier = Modifier.padding(top = StrengthSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
        ) {
            androidx.compose.material3.FilterChip(
                selected = sortAscending,
                onClick = { sortAscending = true },
                label = { Text("Name A-Z") }
            )
            androidx.compose.material3.FilterChip(
                selected = !sortAscending,
                onClick = { sortAscending = false },
                label = { Text("Name Z-A") }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.lg)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
        ) {
            characterStrengthCategories.forEach { category ->
                val selected = category == selectedCategory
                androidx.compose.material3.FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = category },
                    label = { Text(category) }
                )
            }
        }

        Text(
            text = selectedCategory,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.lg)
        )
        strengths.forEach { strength ->
            androidx.compose.material3.OutlinedCard(
                onClick = {
                    selectedStrengthName = strength.name
                    onOpenStrength()
                },
                modifier = Modifier.padding(top = StrengthSpacing.md)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = strength.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(
                        modifier = Modifier
                            .padding(start = StrengthSpacing.md)
                            .weight(1f)
                    ) {
                        Text(
                            text = strength.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = strength.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = StrengthSpacing.xs)
                        )
                    }
                }
                StrengthSecondaryButton(
                    text = if (favoriteIds.contains("strength:${strength.name}")) {
                        "Remove favorite"
                    } else {
                        "Add favorite"
                    },
                    onClick = {
                        val item = FavoriteItem(
                            id = "strength:${strength.name}",
                            type = "Strength",
                            title = strength.name,
                            description = strength.description
                        )
                        toggleFavorite(context, item)
                        favoriteIds = loadFavorites(context).map { it.id }.toSet()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.md)
                )
            }
        }
    }
}

private fun personalizedStrengthExplanation(
    strength: String,
    rank: Int
): String {
    val rankContext = if (rank == 1) {
        "This is your leading strength."
    } else {
        "This is one of your strongest supporting strengths."
    }
    return "$rankContext Use $strength intentionally in your goals, relationships and daily decisions."
}

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    var name by remember { mutableStateOf("Alex Morgan") }
    var email by remember { mutableStateOf("alex@example.com") }
    var bio by remember { mutableStateOf("Building confidence one strength at a time.") }
    var profileImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val notificationPreferences = remember {
        context.getSharedPreferences(
            "strength_spotter_notification_preferences",
            android.content.Context.MODE_PRIVATE
        )
    }
    var motivationEnabled by remember {
        mutableStateOf(notificationPreferences.getBoolean("motivation", true))
    }
    var activitiesEnabled by remember {
        mutableStateOf(notificationPreferences.getBoolean("activities", true))
    }
    var goalsEnabled by remember {
        mutableStateOf(notificationPreferences.getBoolean("goals", true))
    }
    var reflectionsEnabled by remember {
        mutableStateOf(notificationPreferences.getBoolean("reflections", true))
    }

    fun saveNotificationPreference(key: String, enabled: Boolean) {
        notificationPreferences.edit()
            .putBoolean(key, enabled)
            .apply()
    }

    fun applyReminderPreference(
        key: String,
        enabled: Boolean,
        title: String,
        message: String,
        notificationId: Int
    ) {
        saveNotificationPreference(key, enabled)
        if (enabled) {
            scheduleReminder(context, title, message, notificationId)
        } else {
            cancelReminder(context, notificationId)
        }
    }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> profileImageUri = uri }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("Back")
            }
            TextButton(onClick = { isEditing = !isEditing }) {
                Icon(Icons.Rounded.Edit, contentDescription = null)
                Spacer(modifier = Modifier.width(StrengthSpacing.xs))
                Text(if (isEditing) "Done" else "Edit")
            }
        }

        Box(
            modifier = Modifier
                .padding(top = StrengthSpacing.lg)
                .size(112.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (profileImageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(profileImageUri),
                    contentDescription = "Profile photo",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = "Profile photo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(96.dp)
                )
            }
        }
        TextButton(onClick = { imagePicker.launch("image/*") }) {
            Text("Change photo")
        }

        if (isEditing) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg)
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
        } else {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = StrengthSpacing.lg)
            )
            Text(
                text = email,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = bio,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.md)
            )
        }

        Spacer(modifier = Modifier.height(StrengthSpacing.xl))
        Text(
            text = "Account",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Reminder preferences",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.lg)
        )
        androidx.compose.material3.Switch(
            checked = motivationEnabled,
            onCheckedChange = {
                motivationEnabled = it
                applyReminderPreference(
                    "motivation",
                    it,
                    "Daily motivation",
                    "Take a moment to read today's strength-based motivation.",
                    2001
                )
            },
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )
        Text("Daily motivation")
        androidx.compose.material3.Switch(
            checked = activitiesEnabled,
            onCheckedChange = {
                activitiesEnabled = it
                applyReminderPreference(
                    "activities",
                    it,
                    "Daily activities",
                    "Complete today's strength activities.",
                    2002
                )
            }
        )
        Text("Daily activities")
        androidx.compose.material3.Switch(
            checked = goalsEnabled,
            onCheckedChange = {
                goalsEnabled = it
                applyReminderPreference(
                    "goals",
                    it,
                    "Personal goals",
                    "Review your goals and next steps.",
                    2003
                )
            }
        )
        Text("Goal reminders")
        androidx.compose.material3.Switch(
            checked = reflectionsEnabled,
            onCheckedChange = {
                reflectionsEnabled = it
                applyReminderPreference(
                    "reflections",
                    it,
                    "Weekly reflection",
                    "Record this week's strengths and learning.",
                    2004
                )
            }
        )
        Text("Weekly reflection")
        StrengthSecondaryButton(
            text = "Log out",
            icon = Icons.Rounded.Logout,
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.md)
        )
        StrengthSecondaryButton(
            text = "Delete account",
            icon = Icons.Rounded.Delete,
            onClick = { showDeleteDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.sm)
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete account?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onLogout()
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            "Discover your strengths",
            "Explore the character strengths that make you uniquely capable, confident and resilient.",
            Icons.Rounded.Psychology
        ),
        OnboardingPage(
            "Grow with positive psychology",
            "Use evidence-based practices to build wellbeing, gratitude and a more optimistic mindset.",
            Icons.Rounded.Spa
        ),
        OnboardingPage(
            "Turn insight into action",
            "Set meaningful goals, celebrate progress and use your strengths in everyday life.",
            Icons.Rounded.SelfImprovement
        )
    )
    var currentPage by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        Text(
            text = "Strength Spotter",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(StrengthSpacing.xxl))

        val page = pages[currentPage]
        Box(
            modifier = Modifier
                .size(144.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = page.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )
        }
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.xl)
        )
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.md)
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.padding(bottom = StrengthSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
        ) {
            pages.indices.forEach { index ->
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(if (index == currentPage) 28.dp else 8.dp)
                        .background(
                            color = if (index == currentPage) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            shape = RoundedCornerShape(50)
                        )
                )
            }
        }

        if (currentPage < pages.lastIndex) {
            StrengthPrimaryButton(
                text = "Continue",
                onClick = { currentPage += 1 },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Already have an account? Log in")
            }
        } else {
            StrengthPrimaryButton(
                text = "Get Started",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Log in")
            }
        }
    }
}

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    onLoggedIn: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Spacer(modifier = Modifier.height(StrengthSpacing.xl))
        Text(
            text = "Welcome back",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "Log in to continue building your strengths.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.xl)
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.md)
        )
        TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Forgot password?")
        }
        StrengthPrimaryButton(
            text = "Log in",
            onClick = onLoggedIn,
            enabled = email.isNotBlank() && password.length >= 6,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.lg)
        )
    }
}

private fun isValidEmail(email: String): Boolean =
    android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onResetComplete: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var resetCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StrengthSpacing.lg, vertical = StrengthSpacing.xl)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }
        Box(
            modifier = Modifier
                .padding(top = StrengthSpacing.lg)
                .size(72.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LockReset,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Text(
            text = if (codeSent) "Set a new password" else "Forgot password?",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = StrengthSpacing.lg)
        )
        Text(
            text = if (codeSent) {
                "Enter the secure reset code and choose a strong password."
            } else {
                "Enter your account email to request a password reset."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.sm)
        )

        if (!codeSent) {
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                },
                label = { Text("Email") },
                singleLine = true,
                isError = errorMessage != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.xl)
            )
            StrengthPrimaryButton(
                text = "Send reset code",
                enabled = email.isNotBlank(),
                onClick = {
                    if (!isValidEmail(email)) {
                        errorMessage = "Enter a valid email address."
                    } else {
                        codeSent = true
                        errorMessage = null
                        successMessage = "If an account exists for this email, a reset code will be sent."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg)
            )
        } else {
            OutlinedTextField(
                value = resetCode,
                onValueChange = {
                    resetCode = it
                    errorMessage = null
                },
                label = { Text("Reset code") },
                singleLine = true,
                isError = errorMessage != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.xl)
            )
            OutlinedTextField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    errorMessage = null
                },
                label = { Text("New password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    errorMessage = null
                },
                label = { Text("Confirm password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
            StrengthPrimaryButton(
                text = "Reset password",
                enabled = resetCode.length == 6 &&
                    newPassword.length >= 8 &&
                    confirmPassword == newPassword,
                onClick = {
                    errorMessage = if (newPassword != confirmPassword) {
                        "Passwords do not match."
                    } else if (newPassword.length < 8) {
                        "Password must contain at least 8 characters."
                    } else {
                        successMessage = "Password reset completed."
                        onResetComplete()
                        null
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg)
            )
        }

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
        }
        successMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.72f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500)
        )
        kotlinx.coroutines.delay(700)
        onFinished()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.primary
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .scale(logoScale.value)
                    .background(MaterialTheme.colorScheme.onPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = "Strength Spotter logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
            }
            Column(
                modifier = Modifier
                    .padding(top = StrengthSpacing.lg)
                    .alpha(contentAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Strength Spotter",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Track every rep. Spot your strength.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onOpenProfile: () -> Unit = {},
    onOpenStrengths: () -> Unit = {},
    onOpenQuiz: () -> Unit = {},
    onOpenStudy: () -> Unit = {},
    onOpenWork: () -> Unit = {},
    onOpenGoals: () -> Unit = {},
    onOpenHabits: () -> Unit = {},
    onOpenReflection: () -> Unit = {},
    onOpenReports: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val motivationalMessage = remember {
        buildDailyMotivation(context)
    }
    var favoriteIds by remember {
        mutableStateOf(loadFavorites(context).map { it.id }.toSet())
    }
    val activityPreferences = remember {
        context.getSharedPreferences(
            "strength_spotter_activities",
            android.content.Context.MODE_PRIVATE
        )
    }
    val activityDate = remember {
        java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.US
        ).format(java.util.Date())
    }
    val defaultActivities = remember {
        listOf(
            DailyStrengthActivity(
                "Notice creativity",
                "Use a new approach to solve one ordinary problem.",
                "Creativity"
            ),
            DailyStrengthActivity(
                "Practice curiosity",
                "Ask a thoughtful question and learn one unfamiliar fact.",
                "Curiosity"
            ),
            DailyStrengthActivity(
                "Show kindness",
                "Do one small helpful action for someone else.",
                "Kindness"
            )
        )
    }
    var activitySearch by remember { mutableStateOf("") }
    var activityCategory by remember { mutableStateOf("All") }
    var activitySortAscending by remember { mutableStateOf(true) }
    val activityCategories = listOf("All", "Creativity", "Curiosity", "Kindness")
    val visibleActivities = defaultActivities
        .filter {
            activityCategory == "All" || it.strength == activityCategory
        }
        .filter {
            activitySearch.isBlank() ||
                it.title.contains(activitySearch, ignoreCase = true) ||
                it.description.contains(activitySearch, ignoreCase = true)
        }
        .let { list ->
            if (activitySortAscending) list.sortedBy { it.title } else list.sortedByDescending { it.title }
        }
    val completedActivityIds = remember(activityDate) {
        activityPreferences.getStringSet(
            "completed_$activityDate",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()
    }
    var completedIds by remember {
        mutableStateOf(completedActivityIds)
    }
    val completionProgress = completedIds.size.toFloat() / defaultActivities.size
    val quizPreferences = remember {
        context.getSharedPreferences(
            "strength_spotter_quiz",
            android.content.Context.MODE_PRIVATE
        )
    }
    val goalPreferences = remember {
        context.getSharedPreferences(
            "strength_spotter_goals",
            android.content.Context.MODE_PRIVATE
        )
    }
    val habitPreferences = remember {
        context.getSharedPreferences(
            "strength_spotter_habits",
            android.content.Context.MODE_PRIVATE
        )
    }
    val latestTopStrengths = remember {
        loadAssessmentHistory(quizPreferences)
            .firstOrNull()
            ?.topStrengths
            ?.take(3)
            .orEmpty()
    }
    val personalGoals = remember {
        loadPersonalGoals(goalPreferences)
    }
    val goalsCompleted = personalGoals.count { it.completed }
    val goalProgress = if (personalGoals.isEmpty()) {
        0f
    } else {
        goalsCompleted.toFloat() / personalGoals.size
    }
    val weekKeysForDashboard = remember { weekDateKeys() }
    val habitWeeklyCount = weekKeysForDashboard.sumOf { date ->
        habitPreferences.getStringSet("completed_$date", emptySet())?.size ?: 0
    }
    val habitWeeklyProgress =
        habitWeeklyCount.toFloat() / (strengthHabits.size * weekKeysForDashboard.size)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(StrengthSpacing.md)
    ) {
        Text(
            text = "Strength Spotter",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Ready to build your strongest self?",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.xs)
        )
        TextButton(onClick = onOpenProfile) {
            Text("Open profile")
        }
        TextButton(onClick = onOpenStrengths) {
            Text("Explore character strengths")
        }
        TextButton(onClick = onOpenQuiz) {
            Text("Take character strength quiz")
        }
        TextButton(onClick = onOpenStudy) {
            Text("Study improvement")
        }
        TextButton(onClick = onOpenWork) {
            Text("Workplace development")
        }
        TextButton(onClick = onOpenGoals) {
            Text("Personal goals")
        }
        TextButton(onClick = onOpenHabits) {
            Text("Strength habits")
        }
        TextButton(onClick = onOpenReflection) {
            Text("Weekly reflection")
        }
        TextButton(onClick = onOpenReports) {
            Text("Progress reports")
        }
        TextButton(onClick = onOpenFavorites) {
            Text("Favorites")
        }
        TextButton(onClick = onOpenSettings) {
            Text("Settings")
        }

        Spacer(modifier = Modifier.height(StrengthSpacing.lg))

        Text(
            text = "Progress overview",
            style = MaterialTheme.typography.headlineMedium
        )
        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text(
                text = "Top strengths",
                style = MaterialTheme.typography.titleLarge
            )
            if (latestTopStrengths.isEmpty()) {
                Text(
                    text = "Complete an assessment to see your top strengths.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
            } else {
                latestTopStrengths.forEachIndexed { index, (strength, score) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = StrengthSpacing.sm),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${index + 1} $strength",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "$score pts",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text(
                text = "Daily activities",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "${completedIds.size} of ${defaultActivities.size} completed",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            LinearProgressIndicator(
                progress = completionProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.sm)
            )
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text(
                text = "Personal goals",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "$goalsCompleted of ${personalGoals.size} completed",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            LinearProgressIndicator(
                progress = goalProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.sm)
            )
        }

        StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
            Text(
                text = "Weekly habits",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "$habitWeeklyCount of ${strengthHabits.size * weekKeysForDashboard.size} completions",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            LinearProgressIndicator(
                progress = habitWeeklyProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.sm)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.xs)
            ) {
                weekKeysForDashboard.forEach { date ->
                    val count = habitPreferences.getStringSet(
                        "completed_$date",
                        emptySet()
                    )?.size ?: 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .background(
                                color = if (count > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = count.toString(),
                            color = if (count > 0) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        StrengthCard {
            Text(
                text = "Daily motivation",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = motivationalMessage,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Text(
                text = "A fresh message is shown each day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            StrengthSecondaryButton(
                text = if (favoriteIds.contains("motivation:$activityDate")) {
                    "Remove motivation favorite"
                } else {
                    "Favorite motivation"
                },
                onClick = {
                    toggleFavorite(
                        context,
                        FavoriteItem(
                            id = "motivation:$activityDate",
                            type = "Motivation",
                            title = "Daily motivation",
                            description = motivationalMessage
                        )
                    )
                    favoriteIds = loadFavorites(context).map { it.id }.toSet()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
        }

        Text(
            text = "Today's strength activities",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = StrengthSpacing.lg)
        )
        OutlinedTextField(
            value = activitySearch,
            onValueChange = { activitySearch = it },
            label = { Text("Search activities") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.md)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.sm)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(StrengthSpacing.sm)
        ) {
            activityCategories.forEach { category ->
                androidx.compose.material3.FilterChip(
                    selected = activityCategory == category,
                    onClick = { activityCategory = category },
                    label = { Text(category) }
                )
            }
            androidx.compose.material3.FilterChip(
                selected = activitySortAscending,
                onClick = { activitySortAscending = true },
                label = { Text("A-Z") }
            )
            androidx.compose.material3.FilterChip(
                selected = !activitySortAscending,
                onClick = { activitySortAscending = false },
                label = { Text("Z-A") }
            )
        }
        Text(
            text = "${completedIds.size} of ${defaultActivities.size} completed",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = StrengthSpacing.xs)
        )
        LinearProgressIndicator(
            progress = completionProgress,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = StrengthSpacing.sm)
        )
        visibleActivities.forEach { activity ->
            val completed = completedIds.contains(activity.id)
            StrengthCard(modifier = Modifier.padding(top = StrengthSpacing.md)) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = activity.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
                Text(
                    text = activity.strength,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = StrengthSpacing.sm)
                )
                StrengthPrimaryButton(
                    text = if (completed) "Completed" else "Mark complete",
                    enabled = !completed,
                    onClick = {
                        completedIds = completedIds.toMutableSet().also {
                            it.add(activity.id)
                        }
                        activityPreferences.edit()
                            .putStringSet(
                                "completed_$activityDate",
                                completedIds
                            )
                            .apply()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = StrengthSpacing.md)
                )
            }
        }

        StrengthCard {
            Text(
                text = "Today's workout",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Upper body strength",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricItem(Icons.Rounded.Timer, "Duration", "45 min")
                MetricItem(Icons.Rounded.FitnessCenter, "Exercises", "6")
                MetricItem(Icons.Rounded.LocalFireDepartment, "Calories", "320")
            }
            StrengthPrimaryButton(
                text = "Start workout",
                icon = Icons.Rounded.PlayArrow,
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.lg)
            )
        }

        Spacer(modifier = Modifier.height(StrengthSpacing.md))

        StrengthCard {
            Text(
                text = "Weekly progress",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "You are 80% toward this week's goal.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = StrengthSpacing.sm)
            )
            StrengthSecondaryButton(
                text = "View progress",
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StrengthSpacing.md)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardPreview() {
    StrengthSpotterTheme {
        DashboardScreen()
    }
}
