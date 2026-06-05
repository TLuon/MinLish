package com.minlish.app.ui
// định nghĩa cho các screen, route chính
sealed class Screen(val route: String) {
    object Home       : Screen("home")
    object DeckList   : Screen("deck_list")
    object DeckDetail : Screen("deck_detail/{deckId}") {
        fun go(id: Long) = "deck_detail/$id"
    }
    object AddCard    : Screen("add_card/{deckId}?wordId={wordId}") {
        fun go(deckId: Long, wordId: Long = -1L) = "add_card/$deckId?wordId=$wordId"
    }
    object Flashcard  : Screen("flashcard/{deckId}") {
        fun go(id: Long) = "flashcard/$id"
    }
    object Quiz       : Screen("quiz/{deckId}") {
        fun go(id: Long) = "quiz/$id"
    }
    object Stats      : Screen("stats")
    object ImportExport: Screen("import_export/{deckId}") {
        fun go(id: Long) = "import_export/$id"
    }
}
