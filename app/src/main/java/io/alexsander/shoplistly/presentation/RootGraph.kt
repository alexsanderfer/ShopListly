/*
 * Copyright (c) 2025. Created by Alexsander at 10/1. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import io.alexsander.shoplistly.navigation.BottomBarScreen
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.utils.AdViewModel
import io.alexsander.shoplistly.viewmodel.PremiumViewModel

@ExperimentalLayoutApi
@ExperimentalFoundationApi
@Composable
fun RootGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination = Destination.Home,
    isAdLoaded: Boolean = false,
    isPremium: Boolean = false,
    premiumViewModel: PremiumViewModel = hiltViewModel(),
    adViewModel: AdViewModel = hiltViewModel()
) {
    NestedGraph(
        modifier = modifier,
        navController = navController,
        startDestination = BottomBarScreen.Home,
        isAdLoaded = isAdLoaded,
        isPremium = isPremium,
        premiumViewModel = premiumViewModel,
        adViewModel = adViewModel
    )
}