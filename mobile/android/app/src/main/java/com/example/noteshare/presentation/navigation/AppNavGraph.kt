package com.example.noteshare.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.noteshare.ui.screens.CategoriesScreen
import com.example.noteshare.ui.screens.CommunityFeedScreen
import com.example.noteshare.ui.screens.EditNoteScreen
import com.example.noteshare.ui.screens.FeedScreen
import com.example.noteshare.ui.screens.NovaAnotacaoScreen
import com.example.noteshare.ui.screens.ProfileScreen
import com.example.noteshare.ui.screens.SearchScreen
import com.example.noteshare.ui.screens.TrashScreen

fun NavGraphBuilder.appNavGraph(navController: NavHostController) {
    navigation(startDestination = Routes.FEED, route = Graphs.APP) {
        composable(Routes.FEED) {
            FeedScreen(
                onNewNote = { navController.navigate(Routes.NEW_NOTE) },
                onOpenTrash = { navController.navigate(Routes.TRASH) },
                onEditNote = { noteId -> navController.navigate(Routes.editNote(noteId)) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                onOpenCommunity = { navController.navigate(Routes.COMMUNITY) }
            )
        }
        composable(Routes.NEW_NOTE) {
            NovaAnotacaoScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.TRASH) {
            TrashScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.EDIT_NOTE,
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) {
            EditNoteScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PROFILE) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CATEGORIES) {
            CategoriesScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onEditNote = { noteId -> navController.navigate(Routes.editNote(noteId)) }
            )
        }
        composable(Routes.COMMUNITY) {
            CommunityFeedScreen(onBack = { navController.popBackStack() })
        }
    }
}
