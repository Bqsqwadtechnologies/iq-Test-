package com.bqsqwad.iqtester

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import org.robolectric.RobolectricTestRunner
import com.bqsqwad.iqtester.data.TestResult
import com.bqsqwad.iqtester.ui.screens.MainShell
import com.bqsqwad.iqtester.ui.screens.OnboardingScreen
import com.bqsqwad.iqtester.ui.screens.QuizScreen
import com.bqsqwad.iqtester.ui.screens.ResultScreen
import com.bqsqwad.iqtester.ui.screens.TestIntroScreen
import com.bqsqwad.iqtester.ui.theme.BqiqTheme
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders key screens to PNGs (./gradlew recordRoborazziDebug → app/build/outputs/roborazzi). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createComposeRule()

    private val vm by lazy { AppViewModel(ApplicationProvider.getApplicationContext()) }

    private fun shot(name: String, ms: Long = 2500, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        rule.setContent { BqiqTheme { content() } }
        rule.mainClock.advanceTimeBy(ms)
        rule.onRoot().captureRoboImage("screenshots/$name.png")
    }

    private fun seed(unlocked: Boolean): String = runBlocking {
        vm.repo.setOnboarded("Isaac")
        val now = System.currentTimeMillis()
        vm.repo.saveResult(TestResult("old", "iq", now - 86_400_000L * 8, 9, 15, 9, 15, 540, mapOf("Logic" to 0.6f), true))
        val r = TestResult("r1", "iq", now, 12, 15, 12, 15, 486,
            mapOf("Numerical" to 1f, "Logic" to 0.67f, "Verbal" to 0.75f, "Pattern" to 1f, "Spatial" to 0.5f), unlocked)
        vm.repo.saveResult(r); r.id
    }

    @Test fun a_onboarding() = shot("01_onboarding") { OnboardingScreen({}, {}) }
    @Test fun b_home() { seed(true); shot("02_home") { MainShell(vm, {}, {}, {}) } }
    @Test fun c_intro() = shot("03_test_intro") { TestIntroScreen(vm, "iq", {}, {}) }
    @Test fun d_quiz() { vm.startTest("iq"); shot("04_quiz") { QuizScreen(vm, {}, {}) } }
    @Test fun e_paywall() { val id = seed(false); shot("05_paywall") { ResultScreen(vm, id, {}, {}, {}) } }
    @Test fun f_result() { val id = seed(true); shot("06_result", 4000) { ResultScreen(vm, id, {}, {}, {}) } }
    @Test fun g_eq_intro() = shot("07_eq_intro") { TestIntroScreen(vm, "eq", {}, {}) }
}
