package com.bqsqwad.iqtester.data

private fun mc(id: String, cat: String, prompt: String, correct: String, vararg wrong: String, why: String? = null, memorize: String? = null) =
    Question(id, prompt, listOf(correct) + wrong, listOf(1) + wrong.map { 0 }, cat, why, memorize)

private fun sc(id: String, cat: String, prompt: String, vararg options: Pair<String, Int>, why: String? = null) =
    Question(id, prompt, options.map { it.first }, options.map { it.second }, cat, why)

val LIKERT = listOf("Strongly disagree", "Disagree", "Neutral", "Agree", "Strongly agree")
private fun lk(id: String, cat: String, statement: String, reverse: Boolean = false) =
    Question(id, statement, LIKERT, if (reverse) listOf(4, 3, 2, 1, 0) else listOf(0, 1, 2, 3, 4), cat)

object QuestionBank {

    val iq = listOf(
        mc("iq1", "Numerical", "What number comes next?\n\n2, 6, 12, 20, 30, ?", "42", "40", "44", "36", why = "Each term is n × (n + 1): 1×2, 2×3, 3×4 … 6×7 = 42."),
        mc("iq2", "Numerical", "What number comes next?\n\n3, 5, 9, 17, 33, ?", "65", "63", "66", "49", why = "Each term is doubled, then 1 is subtracted: 33 × 2 − 1 = 65."),
        mc("iq3", "Verbal", "Book is to Reading as Fork is to …", "Eating", "Drawing", "Writing", "Stirring", why = "A book is the tool for reading; a fork is the tool for eating."),
        mc("iq4", "Logic", "All Bloops are Razzies. All Razzies are Lazzies.\n\nAre all Bloops definitely Lazzies?", "Yes", "No", "Cannot be determined", "Only some of them", why = "If every Bloop is a Razzie and every Razzie is a Lazzie, every Bloop must be a Lazzie."),
        mc("iq5", "Pattern", "Which letter comes next?\n\nA, C, F, J, O, ?", "U", "T", "V", "S", why = "The gaps grow by one each time: +2, +3, +4, +5, +6. O + 6 = U."),
        mc("iq6", "Spatial", "A cube painted red on every side is cut into 27 equal small cubes.\n\nHow many small cubes have exactly two red faces?", "12", "8", "6", "24", why = "Two-face cubes sit on the edges, one in the middle of each of the cube's 12 edges."),
        mc("iq7", "Numerical", "A bat and a ball cost $1.10 together. The bat costs $1.00 more than the ball.\n\nHow much is the ball?", "$0.05", "$0.10", "$0.15", "$0.01", why = "Ball = x, bat = x + 1.00. 2x + 1.00 = 1.10, so x = 0.05."),
        mc("iq8", "Verbal", "Which word does not belong?", "Carrot", "Apple", "Banana", "Mango", why = "Carrot is a vegetable; the others are fruits."),
        mc("iq9", "Logic", "Some managers are engineers. All engineers are punctual.\n\nWhich statement must be true?", "Some managers are punctual", "All managers are punctual", "No manager is punctual", "Everyone punctual is an engineer", why = "The managers who are engineers must be punctual, so at least some managers are."),
        mc("iq10", "Pattern", "What symbol comes next?\n\n▲  ■  ●  ▲  ■  ●  ▲  ?", "■", "▲", "●", "◆", why = "The three symbols repeat in the same order."),
        mc("iq11", "Numerical", "What number comes next?\n\n1, 1, 2, 3, 5, 8, 13, ?", "21", "18", "20", "26", why = "Each number is the sum of the two before it (Fibonacci): 8 + 13 = 21."),
        mc("iq12", "Spatial", "A clock shows exactly 3:15.\n\nWhat is the angle between the hour and minute hands?", "7.5°", "0°", "15°", "22.5°", why = "The minute hand is at 90°. The hour hand has moved a quarter of the way from 3 to 4: 90° + 7.5°."),
        mc("iq13", "Logic", "Mary's father has five daughters: Nana, Nene, Nini and Nono.\n\nWhat is the fifth daughter's name?", "Mary", "Nunu", "Nina", "Not enough information", why = "The question already tells you: they are Mary's father's daughters."),
        mc("iq14", "Verbal", "Hot is to Cold as Ascend is to …", "Descend", "Climb", "Rise", "Mountain", why = "Both pairs are opposites."),
        mc("iq15", "Numerical", "5 machines make 5 widgets in 5 minutes.\n\nHow long do 100 machines take to make 100 widgets?", "5 minutes", "100 minutes", "20 minutes", "1 minute", why = "Each machine makes one widget in 5 minutes, however many machines there are."),
        mc("iq16", "Pattern", "Which number replaces the question mark?\n\n7, 14, 28, ?, 112", "56", "42", "64", "84", why = "Each number doubles: 28 × 2 = 56, and 56 × 2 = 112."),
        mc("iq17", "Spatial", "You face North, turn 90° right, then turn 180°, then turn 90° left.\n\nWhich way are you facing now?", "South", "North", "East", "West", why = "North → East → West → South."),
        mc("iq18", "Logic", "In a race: A finished before B. D finished before A. B finished before C. E finished last.\n\nWho won?", "D", "A", "B", "C", why = "The order is D, A, B, C, E."),
        mc("iq19", "Verbal", "Which word means the same as \"Benevolent\"?", "Kind", "Wealthy", "Strict", "Clever", why = "Benevolent means well-meaning and kind."),
        mc("iq20", "Numerical", "If 3 pencils cost 45 cents, how much do 8 pencils cost?", "$1.20", "$1.35", "$1.05", "$0.90", why = "One pencil costs 15 cents. 8 × 15 = 120 cents."),
    )

    val eq = listOf(
        sc("eq1", "Self-awareness", "A colleague takes credit for your idea in a meeting. What do you do?",
            "Speak to them calmly in private and clarify the record" to 3,
            "Politely add your part to the discussion in the meeting" to 2,
            "Say nothing, but hold it against them" to 0,
            "Call them out angrily in front of everyone" to 1),
        sc("eq2", "Empathy", "A friend tells you their pet has died. What is your first response?",
            "Listen and acknowledge how much it hurts" to 3,
            "Suggest they get a new pet soon" to 1,
            "Share a story about when your own pet died" to 2,
            "Change the subject to cheer them up" to 0),
        sc("eq3", "Self-regulation", "You get harsh, unfair feedback on work you're proud of. How do you react?",
            "Pause, then look for any useful point in it" to 3,
            "Defend every point straight away" to 1,
            "Decide the person simply dislikes you" to 0,
            "Ask a trusted person for a second opinion first" to 2),
        sc("eq4", "Social skills", "Two teammates are arguing and the team is stuck. What do you do?",
            "Help each side hear the other and find shared goals" to 3,
            "Tell them to sort it out on their own time" to 1,
            "Pick the side you agree with" to 0,
            "Suggest a short break, then return to the problem" to 2),
        sc("eq5", "Motivation", "You fail an important exam. What comes next?",
            "Review what went wrong and build a new study plan" to 3,
            "Take a day to recover, then try again" to 2,
            "Blame the exam for being unfair" to 0,
            "Decide the subject isn't for you" to 1),
        sc("eq6", "Empathy", "A usually cheerful classmate has been quiet for days. What do you do?",
            "Gently ask how they're doing and offer to listen" to 3,
            "Give them space and stay friendly" to 2,
            "Ask others what's wrong with them" to 1,
            "Ignore it; it's not your business" to 0),
        sc("eq7", "Self-regulation", "Someone cuts in front of you in a long queue. You…",
            "Calmly and politely point out the queue" to 3,
            "Let it go; it isn't worth the stress" to 2,
            "Complain loudly to everyone around" to 1,
            "Push back in front of them" to 0),
        sc("eq8", "Self-awareness", "You notice you snap at people when you're tired. What do you do?",
            "Name the pattern and plan rest before tough talks" to 3,
            "Apologise after it happens" to 2,
            "Expect people to understand" to 0,
            "Avoid people when you're tired" to 1),
        sc("eq9", "Social skills", "You join a new team where nobody knows you. You…",
            "Introduce yourself and ask about their work" to 3,
            "Wait for others to approach you" to 1,
            "Focus on your tasks and let your work speak" to 2,
            "Stay distant until you know who matters" to 0),
        sc("eq10", "Motivation", "A long project is getting boring halfway through. You…",
            "Reconnect with why it matters and set small milestones" to 3,
            "Push through on discipline alone" to 2,
            "Start a more exciting project instead" to 0,
            "Do the minimum to finish" to 1),
        sc("eq11", "Empathy", "A customer is shouting at you about a problem you didn't cause. You…",
            "Stay calm, acknowledge their frustration and solve the problem" to 3,
            "Explain firmly that it isn't your fault" to 1,
            "Pass them to someone else straight away" to 0,
            "Listen quietly until they finish, then help" to 2),
        sc("eq12", "Self-regulation", "You receive great news while a friend has just had bad news. You…",
            "Support your friend first and share your news later" to 3,
            "Share your news to lift the mood" to 1,
            "Keep your news to yourself for good" to 0,
            "Mention it briefly, then focus on them" to 2),
    )

    val mindset = listOf(
        lk("ms1", "Growth", "I believe I can get much smarter with effort and practice."),
        lk("ms2", "Growth", "Your talent is something you're born with and can't really change.", reverse = true),
        lk("ms3", "Resilience", "When I fail, I see it as information, not as a judgement of me."),
        lk("ms4", "Resilience", "Setbacks usually make me want to give up.", reverse = true),
        lk("ms5", "Focus", "I can stay focused on a goal even when nobody is watching."),
        lk("ms6", "Growth", "I enjoy challenges that stretch my abilities."),
        lk("ms7", "Resilience", "I recover quickly after stressful events."),
        lk("ms8", "Focus", "I often leave tasks unfinished when they get hard.", reverse = true),
        lk("ms9", "Growth", "Criticism helps me improve, even when it stings."),
        lk("ms10", "Focus", "I plan my day and follow through on my priorities."),
    )

    val selfBelief = listOf(
        lk("sb1", "Confidence", "I can usually find a way to solve difficult problems."),
        lk("sb2", "Confidence", "I trust my own decisions, even under pressure."),
        lk("sb3", "Capability", "If someone opposes me, I can find ways to get what I want."),
        lk("sb4", "Capability", "I am confident I could deal with unexpected events."),
        lk("sb5", "Confidence", "I often doubt that I'm good enough.", reverse = true),
        lk("sb6", "Capability", "I can learn any skill if I set my mind to it."),
        lk("sb7", "Purpose", "I have clear goals for my life."),
        lk("sb8", "Purpose", "I believe my work can make a real difference."),
        lk("sb9", "Confidence", "I avoid speaking up because I fear being wrong.", reverse = true),
        lk("sb10", "Capability", "When I make a plan, I'm confident I can carry it out."),
    )

    val memory = listOf(
        mc("mf1", "Number memory", "What was the THIRD number?", "9", "3", "1", "5", memorize = "7   3   9   1   5"),
        mc("mf2", "Word memory", "Which colour came right after Green?", "Yellow", "Blue", "Purple", "Red", memorize = "Red  •  Blue  •  Green  •  Yellow  •  Purple"),
        mc("mf3", "Number memory", "What was the 4-digit code?", "4826", "4862", "8426", "4286", memorize = "CODE:  4 8 2 6"),
        mc("mf4", "Word memory", "Which word was NOT in the list?", "Tiger", "Lion", "Eagle", "Shark", memorize = "Lion  •  Eagle  •  Shark  •  Horse  •  Wolf"),
        mc("mf5", "Visual memory", "How many stars (★) were there?", "4", "3", "5", "6", memorize = "★  ●  ★  ▲  ★  ■  ★  ●"),
        mc("mf6", "Focus", "What was the name of the city?", "Accra", "Abuja", "Lagos", "Nairobi", memorize = "Ada flew from Lagos to Accra on Friday at 9 AM."),
        mc("mf7", "Focus", "On which day did Ada fly?", "Friday", "Monday", "Sunday", "Thursday", memorize = "Ada flew from Lagos to Accra on Friday at 9 AM."),
        mc("mf8", "Number memory", "What is the sum of the numbers you saw?", "18", "16", "20", "17", memorize = "4   +   6   +   8"),
        mc("mf9", "Word memory", "Which fruit came FIRST?", "Mango", "Orange", "Pear", "Kiwi", memorize = "Mango  •  Pear  •  Kiwi  •  Orange"),
        mc("mf10", "Visual memory", "Which shape was in the middle?", "◆", "●", "▲", "■", memorize = "●   ▲   ◆   ■   ●"),
    )

    val critical = listOf(
        mc("ct1", "Deduction", "Every time it rains, the street is wet. The street is wet.\n\nWhat can you conclude?", "It may or may not have rained", "It definitely rained", "It did not rain", "It will rain soon", why = "The street could be wet for other reasons. This is the \"affirming the consequent\" trap."),
        mc("ct2", "Probability", "A fair coin lands heads 5 times in a row.\n\nWhat is the chance of heads on the next toss?", "50%", "Less than 50%", "More than 50%", "Close to 0%", why = "Each toss is independent. Thinking otherwise is the gambler's fallacy."),
        mc("ct3", "Fallacies", "\"Millions of people believe it, so it must be true.\"\n\nWhat is wrong with this argument?", "Popularity doesn't prove truth", "Nothing; it is valid", "It attacks a person", "It uses a false dilemma", why = "This is an appeal to popularity (bandwagon fallacy)."),
        mc("ct4", "Evidence", "A study finds people who carry lighters get lung disease more often.\n\nThe most likely explanation?", "Lighter carriers are more likely to smoke", "Lighters cause lung disease", "Lung disease makes people buy lighters", "It is pure coincidence", why = "A hidden third factor (smoking) explains both. Correlation is not causation."),
        mc("ct5", "Deduction", "No reptiles have fur. All snakes are reptiles.\n\nWhich must be true?", "No snakes have fur", "Some snakes have fur", "All furry animals are snakes", "Some reptiles are not snakes", why = "If no reptiles have fur and all snakes are reptiles, no snake has fur."),
        mc("ct6", "Fallacies", "\"Either you support this plan fully, or you want the company to fail.\"\n\nThis is an example of…", "A false dilemma", "A strong argument", "Circular reasoning", "An appeal to authority", why = "It pretends only two options exist when there are many."),
        mc("ct7", "Probability", "A drawer has 10 black and 10 white socks. In the dark, how many must you take to be sure of a matching pair?", "3", "2", "11", "20", why = "With only two colours, any 3 socks must include a pair."),
        mc("ct8", "Evidence", "Which source is usually most reliable for a medical claim?", "A peer-reviewed study summary", "A viral social media post", "A product advert", "A celebrity interview", why = "Peer review means independent experts checked the method."),
        mc("ct9", "Deduction", "If it's a holiday, the bank is closed. The bank is open.\n\nWhat follows?", "It is not a holiday", "It is a holiday", "The bank is broken", "Nothing follows", why = "If the result (closed) is false, the cause (holiday) must be false too."),
        mc("ct10", "Fallacies", "\"Don't trust his argument about climate; he failed maths in school.\"\n\nThis is…", "An ad hominem attack", "A valid rebuttal", "A slippery slope", "A statistical argument", why = "It attacks the person instead of the argument."),
        mc("ct11", "Probability", "Linda is 31, outspoken and cared deeply about social justice at university.\n\nWhich is more likely?", "Linda is a bank teller", "Linda is a bank teller and an activist", "Both are equally likely", "It depends on Linda's age", why = "Two conditions together can never be more likely than one of them alone."),
    )

    val creativity = listOf(
        mc("cr1", "Lateral thinking", "A man pushes his car to a hotel and tells the owner he's bankrupt.\n\nWhat's happening?", "He's playing Monopoly", "His car broke down", "He lost a bet", "He's selling his car", why = "In Monopoly you move your car token to a hotel and can go bankrupt."),
        mc("cr2", "Lateral thinking", "What has keys but can't open locks?", "A piano", "A map", "A door", "A safe", why = "A piano has keys you press, not keys you turn."),
        mc("cr3", "Problem solving", "You have a 3-litre jug and a 5-litre jug. What's the fewest fills of the 5-litre jug needed to measure exactly 4 litres?", "2", "1", "3", "4", why = "Fill 5, pour into 3 (2 left). Empty 3, pour the 2 in. Fill 5 again, top up the 3: 4 litres remain."),
        mc("cr4", "Lateral thinking", "The more you take, the more you leave behind. What are they?", "Footsteps", "Photos", "Memories", "Coins", why = "Every step you take leaves a footprint behind."),
        mc("cr5", "Problem solving", "How can you put 10 coins in 3 cups so that every cup holds an odd number of coins?", "Put one cup inside another", "It's impossible", "Use only two cups", "Break a coin in half", why = "For example 7 coins in one cup and 3 in another, with the 3-coin cup inside a third, empty cup: 3, 3 and 7 are all odd."),
        mc("cr6", "Lateral thinking", "What can travel around the world while staying in a corner?", "A stamp", "A shadow", "The wind", "A clock", why = "A stamp stays in the corner of an envelope."),
        mc("cr7", "Divergent thinking", "Which is the most original use of an old tyre?", "A garden planter or swing", "Throw it away", "Leave it in storage", "Burn it", why = "Creative thinkers turn waste into something useful."),
        mc("cr8", "Problem solving", "A farmer has 17 sheep. All but 9 run away. How many are left?", "9", "8", "0", "17", why = "\"All but 9\" means 9 stay."),
        mc("cr9", "Lateral thinking", "What gets wetter the more it dries?", "A towel", "A sponge", "Rain", "Ice", why = "A towel gets wet while it dries you."),
    )

    val leadership = listOf(
        lk("ld1", "Vision", "I can clearly describe where I want my team, family or project to be in a year."),
        lk("ld2", "Influence", "People often come to me for advice or direction."),
        lk("ld3", "Responsibility", "When something goes wrong in my group, I look for someone else to blame.", reverse = true),
        lk("ld4", "Influence", "I can persuade others without forcing or pressuring them."),
        lk("ld5", "Responsibility", "I keep my promises, even small ones."),
        lk("ld6", "Vision", "I get excited by big goals that others think are impossible."),
        lk("ld7", "Influence", "I find it hard to speak up when a group is going in the wrong direction.", reverse = true),
        lk("ld8", "Responsibility", "I make decisions even when I don't have all the information."),
        lk("ld9", "Influence", "I celebrate other people's success as much as my own."),
        lk("ld10", "Vision", "I break big goals into clear steps that others can follow."),
    )

    val stress = listOf(
        lk("st1", "Calm", "I stay calm when plans change at the last minute."),
        lk("st2", "Calm", "Small problems can ruin my whole day.", reverse = true),
        lk("st3", "Recovery", "After a stressful day, I know how to relax and recharge."),
        lk("st4", "Control", "I worry a lot about things I cannot control.", reverse = true),
        lk("st5", "Control", "I focus on the next step I can take instead of the whole problem."),
        lk("st6", "Recovery", "I sleep well even when life is busy."),
        lk("st7", "Calm", "Under pressure, I can still think clearly."),
        lk("st8", "Control", "I say no when I already have too much on my plate."),
        lk("st9", "Recovery", "I take short breaks during the day to clear my head."),
        lk("st10", "Calm", "When someone is rude to me, I react before I think.", reverse = true),
    )

    val decisions = listOf(
        sc("dm1", "Judgement", "You have two job offers: one pays 20% more, the other teaches skills you'll need for your dream career. What do you do?",
            "List what each offer gives you in 5 years, then choose" to 3, "Take the higher pay immediately" to 1, "Ask friends to choose for you" to 0, "Turn both down and wait" to 0),
        sc("dm2", "Risk", "A friend offers you a business deal that promises to double your money in 30 days. What do you do?",
            "Ask for details, verify them and invest only what you can afford to lose" to 3, "Invest all your savings quickly before the chance is gone" to 0, "Borrow money to invest more" to 0, "Refuse without listening" to 1),
        sc("dm3", "Judgement", "You need to buy a phone. What is the smartest first step?",
            "Decide what you need it for and set a budget" to 3, "Buy the newest model" to 1, "Buy whatever is on sale today" to 0, "Copy what your friend has" to 1),
        sc("dm4", "Speed", "A decision must be made today but you only have 70% of the information. What do you do?",
            "Decide with what you have and adjust later if needed" to 3, "Delay until you know everything" to 1, "Flip a coin" to 0, "Let the deadline pass" to 0),
        sc("dm5", "Risk", "You made a decision that turned out badly. What is the best next move?",
            "Own it, learn what went wrong and correct course" to 3, "Hide it and hope nobody notices" to 0, "Blame the information you had" to 1, "Avoid making decisions for a while" to 0),
        sc("dm6", "Judgement", "Two team members disagree strongly about a plan. You have to decide. What do you do?",
            "Hear both sides, compare them against the goal, then explain your decision" to 3, "Choose the louder person's plan" to 0, "Choose the plan of the person you like more" to 0, "Tell them to sort it out themselves" to 1),
        sc("dm7", "Speed", "You keep changing your mind about a small choice (like what to eat). What helps most?",
            "Set a quick time limit and pick the first good option" to 3, "Research every option online" to 1, "Ask everyone around you" to 1, "Skip the meal" to 0),
        sc("dm8", "Risk", "You're offered a big opportunity in a new city. You feel scared. What do you do?",
            "Weigh the facts, talk to people who've done it, then decide" to 3, "Say no because change is scary" to 0, "Say yes without thinking" to 1, "Wait for a sign" to 0),
        sc("dm9", "Judgement", "A salesperson says an offer ends in 10 minutes. What do you do?",
            "Treat urgency as a pressure tactic and only buy if you'd buy anyway" to 3, "Buy now to avoid missing out" to 0, "Buy two in case" to 0, "Argue with the salesperson" to 1),
    )

    val tests: List<TestDef> = listOf(
        TestDef("iq", "Core IQ Test", "Logic • Numbers • Patterns", "15 timed questions across five areas: numerical, verbal, logic, pattern and spatial reasoning. Your IQ estimate comes with a breakdown of your strongest areas.", "psychology", 0xFF7C4DFF, 0xFF00D1FF, 15, 15, ScoreKind.IQ, "IQ", iq),
        TestDef("eq", "Emotional Intelligence", "Empathy • Self-control", "12 real-life scenarios that show how you read, manage and respond to emotions in yourself and others.", "favorite", 0xFFFF4D8D, 0xFFFF9A62, 10, 12, ScoreKind.INDEX, "EQ", eq),
        TestDef("mindset", "Mindset & Mental Strength", "Growth • Resilience • Focus", "10 statements that reveal your growth mindset, resilience after setbacks and focus under pressure.", "bolt", 0xFF00C9A7, 0xFF4ADEDE, 6, 10, ScoreKind.INDEX, "Mindset", mindset, shuffleOptions = false),
        TestDef("selfbelief", "Self-Belief & Capability", "Confidence • Purpose", "10 statements about how strongly you believe in your own abilities, decisions and purpose.", "military_tech", 0xFFFFB443, 0xFFFF6B6B, 6, 10, ScoreKind.INDEX, "Capability", selfBelief, shuffleOptions = false),
        TestDef("memory", "Memory & Focus", "Short-term memory • Attention", "Memorise what flashes on screen, then answer. 8 rounds that measure working memory and attention to detail.", "visibility", 0xFF3D8BFF, 0xFF9B5CFF, 6, 8, ScoreKind.INDEX, "Memory", memory),
        TestDef("critical", "Critical Thinking", "Deduction • Fallacies • Odds", "10 questions that test how well you spot faulty arguments, weigh evidence and reason about probability.", "lightbulb", 0xFF00B8FF, 0xFF00E58F, 10, 10, ScoreKind.INDEX, "Critical", critical),
        TestDef("creativity", "Creativity & Problem Solving", "Lateral thinking", "8 brain-benders that reward thinking outside the box.", "palette", 0xFFE040FB, 0xFF7C4DFF, 8, 8, ScoreKind.INDEX, "Creativity", creativity),
        TestDef("leadership", "Leadership Potential", "Vision • Influence • Responsibility", "10 statements that reveal how naturally you lead, inspire and take responsibility.", "groups", 0xFFFFC14D, 0xFF00C9A7, 6, 10, ScoreKind.INDEX, "Leadership", leadership, shuffleOptions = false),
        TestDef("stress", "Stress & Calm", "Calm • Control • Recovery", "10 statements that show how well you stay calm, take control and recharge under pressure.", "spa", 0xFF4ADEDE, 0xFF3D8BFF, 6, 10, ScoreKind.INDEX, "Calm", stress, shuffleOptions = false),
        TestDef("decisions", "Decision Making", "Judgement • Risk • Speed", "8 real-life choices that measure how wisely and confidently you make decisions.", "balance", 0xFFFF7A59, 0xFFE040FB, 8, 8, ScoreKind.INDEX, "Decision", decisions),
    )

    fun test(id: String): TestDef = tests.first { it.id == id }
}
