package com.inouiw.carelink.ui.components

// What it does: the reusable building blocks (buttons, bars, cards, icons).
// Every screen uses these, so the app looks the same everywhere.

import android.app.Activity
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.theme.Border
import com.inouiw.carelink.ui.theme.BorderStrong
import com.inouiw.carelink.ui.theme.Body
import com.inouiw.carelink.ui.theme.Danger
import com.inouiw.carelink.ui.theme.Ink
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.PurpleTint
import com.inouiw.carelink.ui.theme.SurfaceWhite

// Draws an icon. The label is read out by TalkBack. Pass null if the icon is only decoration.
/** Line icon from res/drawable. Pass a contentDescription only when the icon carries meaning on its own. */
@Composable
fun CareIcon(
    @DrawableRes id: Int,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Icon(
        painter = painterResource(id),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}

// Makes the phone's top status bar icons dark or light, so they can be read.
/** Light status-bar icons on purple screens, dark icons on light screens. */
@Composable
fun StatusBarIcons(lightIcons: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !lightIcons
        }
    }
}

private val ButtonShape = RoundedCornerShape(12.dp)

// The main purple button. At least 48dp tall, so it is easy to tap.
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes leadingIcon: Int? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Purple,
            contentColor = Color.White,
            disabledContainerColor = BorderStrong,
            disabledContentColor = Body
        ),
        modifier = modifier.fillMaxWidth().height(56.dp)
    ) {
        if (leadingIcon != null) {
            CareIcon(leadingIcon, null, Color.White, size = 20.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

// White outlined button for less important actions.
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Purple,
    @DrawableRes leadingIcon: Int? = null,
) {
    OutlinedButton(
        onClick = onClick,
        shape = ButtonShape,
        border = BorderStroke(2.dp, color),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite, contentColor = color),
        modifier = modifier.fillMaxWidth().height(56.dp)
    ) {
        if (leadingIcon != null) {
            CareIcon(leadingIcon, null, color, size = 20.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

// Red button for risky actions such as cancelling or logging out.
@Composable
fun DangerButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(containerColor = Danger, contentColor = Color.White),
        modifier = modifier.fillMaxWidth().height(56.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

// A big title that TalkBack reads as a heading.
/** Screen title marked as a heading so TalkBack users can jump between headings. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier, color: Color = Ink, textAlign: TextAlign = TextAlign.Unspecified) {
    Text(
        text = text,
        textAlign = textAlign,
        style = MaterialTheme.typography.headlineMedium,
        color = color,
        modifier = modifier.semantics { heading() }
    )
}

// The purple top bar with a Back arrow, used on most screens.
/** White top bar with a back button and a title. */
@Composable
fun CareTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Surface(color = SurfaceWhite, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp)
            ) {
                IconButton(onClick = onBack) {
                    CareIcon(R.drawable.ic_back, "Back", Ink)
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }
        }
    }
}

enum class MainTab { Home, Messages, Profile }

// The bottom navigation: Home, Messages and Profile.
@Composable
fun CareBottomBar(
    selected: MainTab,
    onHome: () -> Unit,
    onMessages: () -> Unit,
    onProfile: () -> Unit,
) {
    Column {
        HorizontalDivider(color = Border)
        NavigationBar(containerColor = SurfaceWhite, tonalElevation = 0.dp) {
            val colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Purple,
                selectedTextColor = Purple,
                indicatorColor = PurpleTint,
                unselectedIconColor = Muted,
                unselectedTextColor = Muted
            )
            NavigationBarItem(
                selected = selected == MainTab.Home,
                onClick = onHome,
                icon = { Icon(painterResource(R.drawable.ic_home), contentDescription = null) },
                label = { Text("Home") },
                colors = colors
            )
            NavigationBarItem(
                selected = selected == MainTab.Messages,
                onClick = onMessages,
                icon = { Icon(painterResource(R.drawable.ic_message), contentDescription = null) },
                label = { Text("Messages") },
                colors = colors
            )
            NavigationBarItem(
                selected = selected == MainTab.Profile,
                onClick = onProfile,
                icon = { Icon(painterResource(R.drawable.ic_person), contentDescription = null) },
                label = { Text("Profile") },
                colors = colors
            )
        }
    }
}

// A white rounded box that groups related content.
/** White rounded card with a thin border; clickable when onClick is given. */
@Composable
fun CareCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = Border,
    borderWidth: Dp = 1.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val inner: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = SurfaceWhite, border = BorderStroke(borderWidth, borderColor), modifier = modifier, content = inner)
    } else {
        Surface(shape = shape, color = SurfaceWhite, border = BorderStroke(borderWidth, borderColor), modifier = modifier, content = inner)
    }
}

// A small coloured label, such as 'In person' or 'Normal'.
@Composable
fun Pill(text: String, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = foreground,
        modifier = modifier
            .background(background, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

// One settings row. The whole row is one tap target for TalkBack.
/** One tappable settings row (min 56dp tall for touch targets). */
@Composable
fun SettingsRow(title: String, value: String? = null, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = Ink, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = Muted)
            Spacer(Modifier.width(8.dp))
        }
        CareIcon(R.drawable.ic_chevron_right, null, Muted, size = 20.dp)
    }
}

// An icon with a title and a subtitle, used in simple lists.
@Composable
fun IconLine(@DrawableRes icon: Int, title: String, subtitle: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CareIcon(icon, null, Purple, size = 22.dp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
    }
}

// A box at the bottom of a screen that holds the main button.
@Composable
fun BottomActionArea(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            content = content
        )
    }
}
