package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademicTrack
import com.example.data.model.Course
import com.example.data.model.LectureNote
import com.example.data.model.QuizAttempt
import com.example.data.model.StudentAccount

enum class CampusDestination(val title: String) {
    HOME("Home Dashboard"),
    JAMB("JAMB Preparation"),
    SECONDARY("Secondary School Lessons"),
    UNIVERSITY("University Courses"),
    ENGINEERING("Engineering Tutorials"),
    PAST_QUESTIONS("Past Questions"),
    PREMIUM("Premium Courses"),
    PROFILE_EDIT("Student Registration")
}

private data class PortalModuleCard(
    val destination: CampusDestination,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

@Composable
fun HomeDashboardScreen(
    student: StudentAccount?,
    courses: List<Course>,
    notes: List<LectureNote>,
    attempts: List<QuizAttempt>,
    onNavigate: (CampusDestination) -> Unit,
    onOpenNote: (LectureNote) -> Unit,
    modifier: Modifier = Modifier
) {
    val enrolledCourses = courses.filter { it.enrolled }
    val completedNotesCount = notes.count { it.completed }
    val avgQuizPercent = if (attempts.isEmpty()) 0 else attempts.map { it.percentage }.average().toInt()
    val bookmarkedNotes = notes.filter { it.bookmarked }.ifEmpty { notes.take(3) }

    val modules = listOf(
        PortalModuleCard(
            destination = CampusDestination.JAMB,
            title = "JAMB Preparation",
            subtitle = "UTME syllabus, speed drills & subjects",
            badge = "${courses.count { it.trackEnum == AcademicTrack.JAMB }} Courses",
            icon = Icons.Default.School,
            tint = MaterialTheme.colorScheme.primary,
            container = MaterialTheme.colorScheme.primaryContainer
        ),
        PortalModuleCard(
            destination = CampusDestination.SECONDARY,
            title = "Secondary School Lessons",
            subtitle = "JSS & SSS notes, WAEC & NECO prep",
            badge = "${courses.count { it.trackEnum == AcademicTrack.SECONDARY }} Courses",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            tint = MaterialTheme.colorScheme.tertiary,
            container = MaterialTheme.colorScheme.tertiaryContainer
        ),
        PortalModuleCard(
            destination = CampusDestination.UNIVERSITY,
            title = "University Courses",
            subtitle = "Degree lectures, CSC & Mathematics",
            badge = "${courses.count { it.trackEnum == AcademicTrack.UNIVERSITY }} Courses",
            icon = Icons.Default.AccountBalance,
            tint = MaterialTheme.colorScheme.primary,
            container = MaterialTheme.colorScheme.primaryContainer
        ),
        PortalModuleCard(
            destination = CampusDestination.ENGINEERING,
            title = "Engineering Tutorials",
            subtitle = "Thermodynamics, circuits & mechanics",
            badge = "${courses.count { it.trackEnum == AcademicTrack.ENGINEERING }} Modules",
            icon = Icons.Default.Engineering,
            tint = MaterialTheme.colorScheme.secondary,
            container = MaterialTheme.colorScheme.secondaryContainer
        ),
        PortalModuleCard(
            destination = CampusDestination.PAST_QUESTIONS,
            title = "Past Questions",
            subtitle = "Interactive CBT practice & solutions",
            badge = "Practice Quiz",
            icon = Icons.Default.Quiz,
            tint = MaterialTheme.colorScheme.tertiary,
            container = MaterialTheme.colorScheme.tertiaryContainer
        ),
        PortalModuleCard(
            destination = CampusDestination.PREMIUM,
            title = "Premium Courses",
            subtitle = "Intensive bootcamps & payment receipts",
            badge = "${courses.count { it.premium && it.enrolled }} Unlocked",
            icon = Icons.Default.WorkspacePremium,
            tint = MaterialTheme.colorScheme.secondary,
            container = MaterialTheme.colorScheme.secondaryContainer
        )
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DashboardHeroCard(
                    student = student,
                    enrolledCount = enrolledCourses.size,
                    completedNotes = completedNotesCount,
                    avgQuizPercent = avgQuizPercent,
                    onEditProfile = { onNavigate(CampusDestination.PROFILE_EDIT) }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Study Portals",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "6 Learning Tracks",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(modules.chunked(2)) { rowPair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPair.forEach { card ->
                        PortalModuleTile(
                            card = card,
                            onClick = { onNavigate(card.destination) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            if (enrolledCourses.isNotEmpty()) {
                item {
                    Text(
                        text = "Active Courses",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(enrolledCourses.take(3), key = { it.id }) { course ->
                    ActiveCourseProgressRow(
                        course = course,
                        onClick = {
                            val dest = when (course.trackEnum) {
                                AcademicTrack.JAMB -> CampusDestination.JAMB
                                AcademicTrack.SECONDARY -> CampusDestination.SECONDARY
                                AcademicTrack.UNIVERSITY -> CampusDestination.UNIVERSITY
                                AcademicTrack.ENGINEERING -> CampusDestination.ENGINEERING
                                AcademicTrack.PREMIUM -> CampusDestination.PREMIUM
                            }
                            onNavigate(dest)
                        }
                    )
                }
            }

            if (bookmarkedNotes.isNotEmpty()) {
                item {
                    Text(
                        text = "Recommended Lecture Notes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(bookmarkedNotes.take(3), key = { it.id }) { note ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenNote(note) }
                            .testTag("dashboard_note_${note.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = if (note.bookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${note.courseTitle} • ${note.readMinutes} min read",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open lecture note",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeroCard(
    student: StudentAccount?,
    enrolledCount: Int,
    completedNotes: Int,
    avgQuizPercent: Int,
    onEditProfile: () -> Unit
) {
    val firstName = student?.fullName?.trim()?.substringBefore(" ")?.ifBlank { "Scholar" } ?: "Scholar"
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Image(
                painter = painterResource(id = R.drawable.img_campus_hero),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.16f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.94f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.80f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hello, $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = student?.studyGoal?.ifBlank { "Ready for today's study session" }
                                ?: "Ready for today's study session",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AssistChip(
                        onClick = onEditProfile,
                        label = {
                            Text(
                                text = student?.trackEnum?.shortLabel ?: "JAMB",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit track",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("dashboard_edit_profile_chip")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroMetricPill(
                        value = "$enrolledCount",
                        label = "Enrolled",
                        modifier = Modifier.weight(1f)
                    )
                    HeroMetricPill(
                        value = "$completedNotes",
                        label = "Notes Read",
                        modifier = Modifier.weight(1f)
                    )
                    HeroMetricPill(
                        value = if (avgQuizPercent == 0) "--" else "$avgQuizPercent%",
                        label = "Quiz Avg",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
            )
        }
    }
}

@Composable
private fun PortalModuleTile(
    card: PortalModuleCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.testTag("portal_card_${card.destination.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(card.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = card.icon,
                        contentDescription = null,
                        tint = card.tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Surface(
                    color = card.container,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = card.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = card.tint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = card.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActiveCourseProgressRow(
    course: Course,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_course_${course.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = course.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${course.completedLessons}/${course.lessonCount} lessons",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            LinearProgressIndicator(
                progress = { course.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
            )
        }
    }
}
