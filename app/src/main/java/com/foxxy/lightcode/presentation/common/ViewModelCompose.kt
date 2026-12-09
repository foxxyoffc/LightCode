package com.foxxy.lightcode.presentation.common

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
inline fun <reified VM : ViewModel> appViewModel(
    key: String? = null,
    noinline creator: () -> VM,
): VM = viewModel(
    key = key,
    factory = SimpleViewModelFactory(creator),
)
