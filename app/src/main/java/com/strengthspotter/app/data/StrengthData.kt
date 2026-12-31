package com.strengthspotter.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

data class CharacterStrength(
    val name: String,
    val category: String,
    val description: String,
    val icon: ImageVector,
    val meaning: String,
    val example: String,
    val dailyLife: String,
    val studies: String,
    val work: String
)

val characterStrengthCategories = listOf(
    "Wisdom",
    "Courage",
    "Humanity",
    "Justice",
    "Temperance",
    "Transcendence"
)

val characterStrengths = listOf(
    strength("Creativity", "Wisdom", "Thinking of novel and productive ways to solve problems.", Icons.Rounded.Lightbulb, "Generating original ideas and useful approaches.", "Designing a fresh way to organize a community event.", "Try a new routine or solve a household problem creatively.", "Use mind maps and original examples to explore assignments.", "Suggest practical improvements to a process."),
    strength("Curiosity", "Wisdom", "Taking an interest in ongoing experience and exploring the unfamiliar.", Icons.Rounded.Search, "Wanting to understand people, ideas and experiences.", "Asking thoughtful questions on a topic you do not know.", "Explore a new neighborhood or learn a new skill.", "Read beyond required material and ask clarifying questions.", "Investigate customer needs before proposing a solution."),
    strength("Judgment", "Wisdom", "Examining things from all sides and weighing evidence fairly.", Icons.Rounded.Balance, "Thinking critically and making evidence-based decisions.", "Comparing several options before making a choice.", "Pause to check facts before reacting to claims.", "Evaluate sources and consider alternative viewpoints.", "Review evidence before approving a project direction."),
    strength("Love of Learning", "Wisdom", "Mastering new skills and topics for the joy of learning.", Icons.Rounded.Psychology, "Enjoying the process of gaining knowledge and skill.", "Taking an evening course simply because it interests you.", "Keep a list of topics you want to understand better.", "Connect assignments to questions that genuinely interest you.", "Build expertise through deliberate practice."),
    strength("Perspective", "Wisdom", "Offering wise counsel and seeing the bigger picture.", Icons.Rounded.Visibility, "Understanding complex situations and offering useful insight.", "Helping a friend see several ways to approach a challenge.", "Step back and consider long-term consequences.", "Relate concepts across subjects to understand context.", "Help teams align priorities with the larger goal."),
    strength("Bravery", "Courage", "Acting despite fear and standing up for what is right.", Icons.Rounded.SportsMartialArts, "Taking courageous action even when uncomfortable.", "Speaking up respectfully against unfair treatment.", "Address a concern even when the conversation feels difficult.", "Present an idea despite uncertainty.", "Raise a risk honestly and take responsible action."),
    strength("Perseverance", "Courage", "Persisting toward goals despite obstacles and setbacks.", Icons.Rounded.Terrain, "Continuing purposeful effort when progress is slow.", "Returning to practice after an unsuccessful attempt.", "Break a difficult goal into manageable steps.", "Keep working after a disappointing grade.", "Finish important tasks despite obstacles."),
    strength("Honesty", "Courage", "Speaking truthfully and living with authenticity.", Icons.Rounded.Verified, "Being sincere and acting in accordance with your values.", "Admitting a mistake and repairing its impact.", "Communicate openly about limits and needs.", "Submit accurate work and acknowledge sources.", "Give clear, truthful progress updates."),
    strength("Zest", "Courage", "Approaching life enthusiastically and with vitality.", Icons.Rounded.WbSunny, "Engaging in activities with energy and excitement.", "Starting the day with an enjoyable, purposeful routine.", "Bring enthusiasm to shared activities.", "Use active study methods and celebrate progress.", "Contribute positive energy to a team."),
    strength("Love", "Humanity", "Valuing close relationships and caring deeply for others.", Icons.Rounded.Favorite, "Building deep, trusting and caring bonds.", "Making time for meaningful conversation.", "Express appreciation to people you care about.", "Form supportive study partnerships.", "Build trusting professional relationships."),
    strength("Kindness", "Humanity", "Being generous and doing good for others.", Icons.Rounded.VolunteerActivism, "Showing care through helpful and generous actions.", "Helping a neighbor or checking in on someone.", "Offer practical help without expecting a reward.", "Support classmates with encouragement.", "Make collaboration welcoming and helpful."),
    strength("Social Intelligence", "Humanity", "Understanding others' feelings, motives and needs.", Icons.Rounded.Groups, "Noticing social cues and responding thoughtfully.", "Recognizing when a friend needs support.", "Listen closely and adjust communication.", "Understand how group dynamics affect learning.", "Read the room and respond to colleagues' needs."),
    strength("Teamwork", "Justice", "Working well with others toward a shared goal.", Icons.Rounded.Groups, "Contributing responsibly to a group.", "Sharing tasks fairly during a family project.", "Coordinate responsibilities in a household.", "Work collaboratively on group assignments.", "Build consensus and fulfill commitments."),
    strength("Fairness", "Justice", "Treating people justly and giving everyone an equal chance.", Icons.Rounded.Balance, "Applying consistent and impartial principles.", "Listening to every side before deciding.", "Use consistent rules in shared decisions.", "Evaluate work by clear criteria.", "Create equitable opportunities and processes."),
    strength("Leadership", "Justice", "Encouraging a group while maintaining good relationships.", Icons.Rounded.Flag, "Organizing, motivating and supporting others.", "Helping a group agree on responsibilities.", "Help peers coordinate a shared objective.", "Lead a study group constructively.", "Clarify goals and support team members."),
    strength("Forgiveness", "Temperance", "Letting go of resentment and giving others a second chance.", Icons.Rounded.Healing, "Moving beyond hurt while protecting healthy boundaries.", "Choosing to repair a disagreement.", "Let go of minor frustrations.", "Respond constructively after conflict.", "Resolve workplace tension respectfully."),
    strength("Humility", "Temperance", "Letting accomplishments speak for themselves.", Icons.Rounded.SelfImprovement, "Recognizing limits and remaining open to feedback.", "Acknowledging others' contributions.", "Avoid exaggerating achievements.", "Accept feedback and revise ideas.", "Share credit and stay open to learning."),
    strength("Prudence", "Temperance", "Making careful choices and planning for the future.", Icons.Rounded.Schedule, "Thinking ahead and avoiding unnecessary risk.", "Planning ahead for an important expense.", "Prepare carefully for upcoming responsibilities.", "Create realistic study schedules.", "Evaluate risks before acting."),
    strength("Self-Regulation", "Temperance", "Managing emotions, desires and impulses effectively.", Icons.Rounded.Psychology, "Using discipline to guide behavior and emotion.", "Pausing before responding in anger.", "Use routines to support healthy habits.", "Manage distractions during study time.", "Stay focused under pressure."),
    strength("Appreciation of Beauty", "Transcendence", "Noticing excellence and beauty in everyday experience.", Icons.Rounded.Spa, "Recognizing excellence, artistry and wonder.", "Noticing a beautiful sunrise or thoughtful design.", "Notice details that bring joy.", "Connect art and nature with course ideas.", "Value thoughtful design in products."),
    strength("Gratitude", "Transcendence", "Recognizing and appreciating the good in life.", Icons.Rounded.FavoriteBorder, "Appreciating benefits and expressing thanks.", "Writing a daily note of thanks.", "Thank people who contribute to your day.", "Recognize support that makes learning possible.", "Show appreciation to colleagues."),
    strength("Hope", "Transcendence", "Expecting the future to be good and working toward it.", Icons.Rounded.WbSunny, "Maintaining optimism and purposeful action.", "Planning a realistic next step during difficulty.", "Focus on goals and possibilities.", "Use encouragement after setbacks.", "Frame challenges as opportunities for progress."),
    strength("Humor", "Transcendence", "Enjoying laughter and bringing smiles to others.", Icons.Rounded.AutoAwesome, "Seeing the lighter side and sharing appropriate humor.", "Using a kind joke to lighten a tense moment.", "Find healthy ways to laugh together.", "Use humor to reduce study stress.", "Build rapport while respecting boundaries."),
    strength("Spirituality", "Transcendence", "Seeking meaning and purpose in the larger universe.", Icons.Rounded.SelfImprovement, "Finding purpose and connection beyond the individual.", "Reflecting on values and what gives life meaning.", "Create quiet time for reflection.", "Connect learning with your values.", "Align work with a meaningful purpose.")
)

private fun strength(
    name: String,
    category: String,
    description: String,
    icon: ImageVector,
    meaning: String,
    example: String,
    dailyLife: String,
    studies: String,
    work: String
) = CharacterStrength(
    name = name,
    category = category,
    description = description,
    icon = icon,
    meaning = meaning,
    example = example,
    dailyLife = dailyLife,
    studies = studies,
    work = work
)
