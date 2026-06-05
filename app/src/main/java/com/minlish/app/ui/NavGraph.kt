package com.minlish.app.ui
// NavGraph là "bộ não" điều khiển luồng hoạt động toàn bộ app:
//Định nghĩa tất cả callback mà screens dùng → screens không biết logic navigate
//Định nghĩa tất cả routes → xác định screens nào có thể reach được
//Xử lý navigation logic → khi callback được gọi, NavGraph quyết định navigate tới đâu
//Xử lý arguments/parameters → extract từ URL route và truyền vào screen
//Xử lý back navigation → popBackStack() quay về screen trước
// không có navvGraph thì screens không biết vavigate tới đâu, tất cả sẽ rối
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.minlish.app.ui.screens.addcard.AddCardScreen
import com.minlish.app.ui.screens.deck.DeckDetailScreen
import com.minlish.app.ui.screens.deck.DeckListScreen
import com.minlish.app.ui.screens.flashcard.FlashcardScreen
import com.minlish.app.ui.screens.home.HomeScreen
import com.minlish.app.ui.screens.importexport.ImportExportScreen
import com.minlish.app.ui.screens.quiz.QuizScreen
import com.minlish.app.ui.screens.stats.StatsScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {

        // ── Home ───────────────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                onGoToDecks  = { navController.navigate(Screen.DeckList.route) },
                onGoToStats  = { navController.navigate(Screen.Stats.route) },
                onStartReview = { deckId ->
                    navController.navigate(Screen.Flashcard.go(deckId))
                }
            )
        }

        // ── Deck List ─────────────────────────────────────────
        composable(Screen.DeckList.route) {
            DeckListScreen(
                onBack       = { navController.popBackStack() },
                onDeckClick  = { deckId -> navController.navigate(Screen.DeckDetail.go(deckId)) }
            )
        }

        // ── Deck Detail ───────────────────────────────────────
        composable(
            route = Screen.DeckDetail.route,
            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
        ) { backStack ->
            val deckId = backStack.arguments!!.getLong("deckId")
            DeckDetailScreen(
                deckId          = deckId,
                onBack          = { navController.popBackStack() },
                onAddCard       = { navController.navigate(Screen.AddCard.go(deckId)) },
                onEditCard      = { wordId -> navController.navigate(Screen.AddCard.go(deckId, wordId)) },
                onStartFlashcard = { navController.navigate(Screen.Flashcard.go(deckId)) },
                onStartQuiz     = { navController.navigate(Screen.Quiz.go(deckId)) },
                onImportExport  = { navController.navigate(Screen.ImportExport.go(deckId)) }
            )
        }

        // ── Add / Edit Card ───────────────────────────────────
        composable(
            route = Screen.AddCard.route,
            arguments = listOf(
                navArgument("deckId") { type = NavType.LongType },
                navArgument("wordId") { type = NavType.LongType; defaultValue = -1L }
            )
        ) { backStack ->
            val deckId = backStack.arguments!!.getLong("deckId")
            val wordId = backStack.arguments!!.getLong("wordId")
            AddCardScreen(
                deckId = deckId,
                wordId = if (wordId == -1L) null else wordId,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Flashcard ─────────────────────────────────────────
        composable(
            route = Screen.Flashcard.route,
            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
        ) { backStack ->
            val deckId = backStack.arguments!!.getLong("deckId")
            FlashcardScreen(
                deckId = deckId,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Quiz ──────────────────────────────────────────────
        composable(
            route = Screen.Quiz.route,
            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
        ) { backStack ->
            val deckId = backStack.arguments!!.getLong("deckId")
            QuizScreen(
                deckId = deckId,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Stats ─────────────────────────────────────────────
        composable(Screen.Stats.route) {
            StatsScreen(onBack = { navController.popBackStack() })
        }

        // ── Import / Export ───────────────────────────────────
        composable(
            route = Screen.ImportExport.route,
            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
        ) { backStack ->
            val deckId = backStack.arguments!!.getLong("deckId")
            ImportExportScreen(
                deckId = deckId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
