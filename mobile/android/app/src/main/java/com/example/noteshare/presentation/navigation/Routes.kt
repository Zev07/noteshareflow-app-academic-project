package com.example.noteshare.presentation.navigation

object Graphs {
    const val ROOT = "root_graph"
    const val AUTH = "auth_graph"
    const val APP = "app_graph"
}

object Routes {
    // AuthStack
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT = "forgot_password"

    // AppStack
    const val FEED = "feed"
    const val NEW_NOTE = "new_note"
    const val TRASH = "trash"
    const val EDIT_NOTE = "edit_note/{noteId}"
    const val PROFILE = "profile"
    const val CATEGORIES = "categories"
    const val SEARCH = "search"
    const val COMMUNITY = "community"

    fun editNote(noteId: Long) = "edit_note/$noteId"
}
