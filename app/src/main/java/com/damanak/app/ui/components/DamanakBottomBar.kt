package com.damanak.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.damanak.app.R
import com.damanak.app.ui.theme.CairoFontFamily
import com.damanak.app.ui.theme.DamanakTheme
import com.damanak.app.ui.theme.Surface

@Composable
fun DamanakBottomBar(
    selectedTab: Int,
    onTabClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
        containerColor = Surface
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onTabClick(0) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = stringResource(R.string.nav_home)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_home),
                    fontSize = 11.sp,
                    fontFamily = CairoFontFamily
                )
            }
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onTabClick(1) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.nav_search)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_search),
                    fontSize = 11.sp,
                    fontFamily = CairoFontFamily
                )
            }
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onTabClick(2) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = stringResource(R.string.nav_notifications)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_notifications),
                    fontSize = 11.sp,
                    fontFamily = CairoFontFamily
                )
            }
        )
        NavigationBarItem(
            selected = selectedTab == 3,
            onClick = { onTabClick(3) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.nav_profile)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_profile),
                    fontSize = 11.sp,
                    fontFamily = CairoFontFamily
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DamanakBottomBarPreview() {
    DamanakTheme {
        DamanakBottomBar(
            selectedTab = 0,
            onTabClick = {}
        )
    }
}
