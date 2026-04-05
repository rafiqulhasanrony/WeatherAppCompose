package com.example.weatherapp.core.ui

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.weatherapp.core.designsystem.foundation.textformat.TextData
import com.example.weatherapp.core.designsystem.theme.AppTheme
import com.example.weatherapp.core.designsystem.utils.uiTestTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppStandardToolbar(
    title: TextData,
    onBackClick: (() -> Unit)? = null, // Nullable: if null, don't show back arrow
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    CenterAlignedTopAppBar(
        modifier = Modifier.uiTestTag(APP_STANDARD_TOOLBAR_TEST_TAG),
        title = { Text(text = title.resolve(), style = MaterialTheme.typography.titleMedium) },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            }
        },
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AppStandardToolbarPreview() {
    AppTheme {
        AppStandardToolbar(TextData.of("Weather Info"))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AppStandardToolbarWithNavigationBackPreview() {
    AppTheme {
        AppStandardToolbar(
            title = TextData.of("Weather Info"),
            onBackClick = {
            },
        )
    }
}

// Specialized Toolbar for Search
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSearchToolbar(
    query: String,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onClearClick: () -> Unit,
) {
    TopAppBar(
        title = {
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search...") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
            }
        },
        actions = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClearClick) {
                    Icon(Icons.Filled.Clear, "Clear")
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AppSearchToolbarPreview() {
    AppTheme {
        AppSearchToolbar(
            query = "",
            onQueryChange = {},
            onBackClick = {},
            onClearClick = {},

        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AppSearchToolbarWithQueryPreview() {
    AppTheme {
        AppSearchToolbar(
            query = "Berlin",
            onQueryChange = {},
            onBackClick = {},
            onClearClick = {},

        )
    }
}

const val APP_STANDARD_TOOLBAR_TEST_TAG = "app_standard_toolbar"
