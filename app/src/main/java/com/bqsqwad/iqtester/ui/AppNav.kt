package com.bqsqwad.iqtester.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.ui.screens.AnalyzingScreen
import com.bqsqwad.iqtester.ui.screens.LegalScreen
import com.bqsqwad.iqtester.ui.screens.MainShell
import com.bqsqwad.iqtester.ui.screens.OnboardingScreen
import com.bqsqwad.iqtester.ui.screens.QuizScreen
import com.bqsqwad.iqtester.ui.screens.ResultScreen
import com.bqsqwad.iqtester.ui.screens.TestIntroScreen

object Routes {
    const val Onboarding = "onboarding"
    const val Main = "main"
    fun intro(id: String) = "intro/$id"
    fun quiz(id: String) = "quiz/$id"
    fun analyzing(resultId: String) = "analyzing/$resultId"
    fun result(resultId: String) = "result/$resultId"
    fun legal(doc: String) = "legal/$doc"
}

@Composable
fun AppNav(vm: AppViewModel) {
    val onboarded by vm.onboarded.collectAsState()
    if (onboarded == null) return
    val nav = rememberNavController()
    val slide = tween<androidx.compose.ui.unit.IntOffset>(380)
    NavHost(
        nav,
        startDestination = if (onboarded == true) Routes.Main else Routes.Onboarding,
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, slide) + fadeIn(tween(380)) },
        exitTransition = { fadeOut(tween(250)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, slide) + fadeOut(tween(300)) },
    ) {
        composable(Routes.Onboarding) {
            OnboardingScreen(onDone = { n ->
                vm.finishOnboarding(n)
                nav.navigate(Routes.Main) { popUpTo(Routes.Onboarding) { inclusive = true } }
            }, onLegal = { nav.navigate(Routes.legal(it)) })
        }
        composable(Routes.Main) {
            MainShell(vm,
                onOpenTest = { nav.navigate(Routes.intro(it)) },
                onOpenResult = { nav.navigate(Routes.result(it)) },
                onLegal = { nav.navigate(Routes.legal(it)) })
        }
        composable(Routes.intro("{id}"), listOf(navArgument("id") { type = NavType.StringType })) { e ->
            val id = e.arguments?.getString("id") ?: "iq"
            TestIntroScreen(vm, id, onBack = { nav.popBackStack() }, onStart = {
                vm.startTest(id); nav.navigate(Routes.quiz(id)) { popUpTo(Routes.Main) }
            })
        }
        composable(Routes.quiz("{id}")) {
            QuizScreen(vm, onExit = { nav.popBackStack(Routes.Main, false) }, onFinished = { rid ->
                nav.navigate(Routes.analyzing(rid)) { popUpTo(Routes.Main) }
            })
        }
        composable(Routes.analyzing("{rid}")) { e ->
            val rid = e.arguments?.getString("rid") ?: ""
            AnalyzingScreen(onDone = { nav.navigate(Routes.result(rid)) { popUpTo(Routes.Main) } })
        }
        composable(Routes.result("{rid}")) { e ->
            val rid = e.arguments?.getString("rid") ?: ""
            ResultScreen(vm, rid, onBack = { nav.popBackStack(Routes.Main, false) }, onRetake = { tid ->
                vm.startTest(tid); nav.navigate(Routes.quiz(tid)) { popUpTo(Routes.Main) }
            }, onLegal = { nav.navigate(Routes.legal(it)) })
        }
        composable(Routes.legal("{doc}")) { e ->
            LegalScreen(e.arguments?.getString("doc") ?: "privacy", onBack = { nav.popBackStack() })
        }
    }
}
