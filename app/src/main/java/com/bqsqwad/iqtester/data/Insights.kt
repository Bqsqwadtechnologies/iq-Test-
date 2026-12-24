package com.bqsqwad.iqtester.data

import kotlin.math.roundToInt

/** Turns raw results into scores, tiers and always-encouraging feedback. */
object Insights {

    /** IQ estimate scaled to 100–145. Other tests use a 60–100 index. */
    fun score(test: TestDef, ratio: Float): Int = when (test.kind) {
        ScoreKind.IQ -> (100 + ratio.coerceIn(0f, 1f) * 45).roundToInt()
        ScoreKind.INDEX -> (60 + ratio.coerceIn(0f, 1f) * 40).roundToInt()
    }

    data class Tier(val title: String, val badge: String, val headline: String)

    fun tier(ratio: Float): Tier = when {
        ratio >= 0.85f -> Tier("Genius Mind", "TOP 2%", "You are in rare company. Your mind works at an elite level.")
        ratio >= 0.7f -> Tier("Brilliant Thinker", "TOP 10%", "Outstanding. You think faster and sharper than most people.")
        ratio >= 0.5f -> Tier("Sharp Mind", "TOP 25%", "Impressive. You have one of the strongest minds we test.")
        ratio >= 0.3f -> Tier("Rising Star", "HIGH POTENTIAL", "You have a great mind with huge untapped potential.")
        else -> Tier("Hidden Genius", "UNLIMITED POTENTIAL", "Great minds are built, not born, and you're building one right now.")
    }

    fun motivation(test: TestDef, ratio: Float): String {
        val base = when (test.id) {
            "iq" -> "You have one of the greatest minds we've measured, and there's still room to grow."
            "eq" -> "Your emotional intelligence is a real strength. People feel understood around you."
            "mindset" -> "You have the mental strength of someone who keeps rising after every fall."
            "selfbelief" -> "You carry the belief that turns big dreams into real results."
            "memory" -> "Your memory and focus give you a real edge in learning anything new."
            "critical" -> "You see through weak arguments that fool most people."
            "leadership" -> "You have the heart of a leader. People are ready to follow someone like you."
            "stress" -> "You have a calm strength that helps you and everyone around you."
            "decisions" -> "You make choices with the wisdom of someone far beyond their years."
            else -> "Your creative mind finds doors where others only see walls."
        }
        val push = if (ratio >= 0.85f) " Keep challenging yourself; the best is still ahead."
        else " Follow the plan below for 7 days, then retake the test. Trust us, you're going to be the best at this."
        return base + push
    }

    private val tipsByTest = mapOf(
        "leadership" to listOf(
            "Volunteer to lead one small task this week, like planning a meeting or an outing.",
            "Ask one person each day: \"How can I help you succeed?\"",
            "Write your one-year vision in three sentences and read it every morning.",
            "Give credit publicly and give feedback privately.",
            "Read one biography of a leader you admire.",
        ),
        "stress" to listOf(
            "Try box breathing: in for 4, hold for 4, out for 4, hold for 4. Repeat 4 times.",
            "Write down what's worrying you and circle only what you can control.",
            "Take a 10-minute walk outside every day.",
            "Put your phone away 30 minutes before bed.",
            "Plan tomorrow's top 3 tasks tonight so your mind can rest.",
        ),
        "decisions" to listOf(
            "For big choices, ask: \"How will I feel about this in 10 days, 10 months and 10 years?\"",
            "Write a quick pros-and-cons list before any decision that costs money.",
            "Sleep on decisions made under pressure or strong emotion.",
            "Review one past decision each week: what did it teach you?",
            "Give small decisions a 2-minute limit to save energy for the big ones.",
        ),
        "iq" to listOf(
            "Read for 20 minutes every day: books, long articles, anything that makes you think.",
            "Solve one logic puzzle daily (Sudoku, KenKen or chess puzzles).",
            "Learn a new skill or language. New neural pathways boost reasoning.",
            "Sleep 7–9 hours. Your brain stores what you've learned while you sleep.",
            "Exercise 3× a week. Cardio increases blood flow and focus.",
        ),
        "eq" to listOf(
            "Name your emotions as they happen: \"I feel frustrated because…\"",
            "Practise active listening: repeat back what someone said before replying.",
            "Pause for 6 seconds before reacting when you feel strong emotions.",
            "Keep a 3-line evening journal about how your day felt.",
            "Ask one person each day how they're really doing, and listen.",
        ),
        "mindset" to listOf(
            "Add the word \"yet\": \"I can't do this… yet.\"",
            "After every setback, write down one lesson it taught you.",
            "Pick one hard thing each week on purpose, and finish it.",
            "Work in 25-minute focus sprints with your phone in another room.",
            "Celebrate effort and progress, not only results.",
        ),
        "selfbelief" to listOf(
            "Keep a \"wins list\" and add one achievement every day.",
            "Set one small goal each morning and complete it before noon.",
            "Speak up once in every meeting or class, even with a question.",
            "Replace \"I'm not good at…\" with \"I'm learning to…\".",
            "Spend time with people who believe in you and your vision.",
        ),
        "memory" to listOf(
            "Use the memory palace: link items to rooms in your house.",
            "Chunk numbers into groups, e.g. 4826 → 48 and 26.",
            "Teach what you learn to someone else within 24 hours.",
            "Play memory games for 10 minutes a day.",
            "Drink water and cut sugar. Dehydration lowers focus quickly.",
        ),
        "critical" to listOf(
            "Ask \"What's the evidence?\" before believing a claim.",
            "Learn the 10 most common logical fallacies.",
            "Argue the opposite side of your own opinion for 5 minutes.",
            "Check at least two reliable sources before sharing news.",
            "Practise estimating probabilities in everyday decisions.",
        ),
        "creativity" to listOf(
            "Brainstorm 10 uses for an everyday object, every day.",
            "Take a walk without your phone. Ideas come when the mind wanders.",
            "Mix ideas from two unrelated fields.",
            "Keep an idea notebook and never judge an idea on day one.",
            "Try riddles and lateral-thinking puzzles before bed.",
        ),
    )

    fun tips(test: TestDef): List<String> = tipsByTest[test.id] ?: tipsByTest.getValue("iq")

    fun strongest(result: TestResult): String? = result.categoryScores.maxByOrNull { it.value }?.key
    fun growthArea(result: TestResult): String? =
        result.categoryScores.takeIf { it.size > 1 }?.minByOrNull { it.value }?.key

    val dailyTips = listOf(
        "Reading 20 minutes a day exposes you to about 1.8 million words a year.",
        "Your brain uses about 20% of your body's energy. Feed it well.",
        "Learning a musical instrument strengthens memory and reasoning.",
        "A 10-minute walk can boost creative thinking by up to 60%.",
        "Sleep is when your brain files away everything you learned today.",
        "Teaching someone else is the fastest way to master a topic.",
        "Meditation for 10 minutes a day can improve attention in weeks.",
        "Puzzles and strategy games build problem-solving muscles.",
        "Drinking water improves focus. Even mild dehydration slows thinking.",
        "Curiosity is a superpower. Ask \"why?\" five times a day.",
    )
}
