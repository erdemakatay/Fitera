package com.fitera.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitera.app.R
import com.fitera.app.ui.theme.fiteraType
import kotlin.math.max

// Kayıt ve giriş ekranlarının ortak bileşenleri. Ölçüler kayıt ekranı görselinden
// (ekran iç genişliği 346 px ≈ 393 dp, 1 px ≈ 1,136 dp); bkz. decisions.md → "Kayıt ekranı", "Giriş ekranı".

/** Auth ekranlarında içeriğin yatay boşluğu. */
val AuthContentHorizontalPadding = 33.dp

private val TopBarLogoWidth = 44.dp
private val ButtonHeight = 52.dp
private val FieldHeight = 49.dp
private val FieldShape = RoundedCornerShape(12.dp)
private val FieldHorizontalPadding = 16.dp
private val FieldLabelStartPadding = 4.dp
private val GoogleMarkSize = 18.dp
private const val DisabledContainerAlpha = 0.12f
private const val DisabledContentAlpha = 0.45f
// Kahraman alanı en küçük hâlinde de içeriğinin altında/üstünde toplam bu kadar boşluk bırakır.
private val HeroMinVerticalGap = 28.dp

/** Geri oku + ortada logo. */
@Composable
fun AuthTopBar(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 18.dp, end = 24.dp)
            .height(48.dp),
    ) {
        val backDescription = stringResource(R.string.register_back)
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .semantics { contentDescription = backDescription },
        ) {
            BackChevronIcon(color = MaterialTheme.colorScheme.onSurface)
        }
        FiteraLogo(
            contentDescription = stringResource(R.string.app_name),
            width = TopBarLogoWidth,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

/**
 * Koç selamlı auth ekranlarının iskeleti (giriş, şifre sıfırlama): üst bar, alta yaslanmış [form], formun
 * üstünde kalan alanın tamamını kaplayan [hero] (kenardan kenara) ve sabit [bottomBar] (ana buton + alt
 * satır). İçerik ekrana sığmazsa (küçük ekran, açık klavye) [hero] en küçük hâline iner ve form kayar; ana
 * buton her zaman görünür kalır.
 */
@Composable
fun AuthHeroScaffold(
    onBack: () -> Unit,
    hero: @Composable () -> Unit,
    bottomBar: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    form: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding(),
    ) {
        AuthTopBar(onBack = onBack)
        BoxWithConstraints(Modifier.weight(1f)) {
            HeroOverForm(
                viewportHeight = maxHeight,
                hero = hero,
                form = form,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            )
        }
        bottomBar()
    }
}

/**
 * Önce form ölçülür; [hero] görünür alanda formdan arta kalan yüksekliği alır, ama içeriğinin doğal
 * yüksekliği + [HeroMinVerticalGap]'ten küçük olmaz. Toplam görünür alanı aşarsa üst kaydırma devreye girer.
 */
@Composable
private fun HeroOverForm(
    viewportHeight: Dp,
    hero: @Composable () -> Unit,
    form: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            Box(propagateMinConstraints = true) { hero() }
            Column(Modifier.padding(horizontal = AuthContentHorizontalPadding)) { form() }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val formPlaceable = measurables[1].measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        val heroMinHeight = measurables[0].minIntrinsicHeight(width) + HeroMinVerticalGap.roundToPx()
        val heroHeight = max(heroMinHeight, viewportHeight.roundToPx() - formPlaceable.height)
        val heroPlaceable = measurables[0].measure(Constraints.fixed(width, heroHeight))
        layout(width, heroHeight + formPlaceable.height) {
            heroPlaceable.placeRelative(0, 0)
            formPlaceable.placeRelative(0, heroHeight)
        }
    }
}

@Composable
fun AuthGoogleButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
        ),
    ) {
        GoogleMarkIcon(color = MaterialTheme.colorScheme.onSecondary, size = GoogleMarkSize)
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.register_google),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun AuthOrDivider(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = stringResource(R.string.register_divider),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/** Etiket + tek satırlık alan. Odaklıyken kenarlık vurgu rengine geçer (tasarımdaki e-posta alanı). */
@Composable
fun AuthFormField(
    @StringRes label: Int,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    @StringRes placeholder: Int? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val labelText = stringResource(label)

    Column(modifier = modifier) {
        // Medium kalınlık: 12 sp Regular ikincil renkte koyu zeminde bulanık görünüyordu (kullanıcı geri bildirimi 17.12.2026).
        Text(
            text = labelText,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = FieldLabelStartPadding),
        )
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(FieldHeight)
                .semantics { contentDescription = labelText },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            singleLine = true,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.surfaceContainer, FieldShape)
                        .border(1.dp, if (isFocused) colors.primary else colors.outline, FieldShape)
                        .padding(start = FieldHorizontalPadding, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = stringResource(placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                    if (trailing != null) trailing()
                }
            },
        )
    }
}

/** Alanın altındaki ipucu ("En az 8 karakter"). */
@Composable
fun AuthFieldHint(@StringRes text: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = FieldLabelStartPadding),
    )
}

@Composable
fun AuthPasswordToggle(isVisible: Boolean, onClick: () -> Unit) {
    val description = stringResource(if (isVisible) R.string.register_password_hide else R.string.register_password_show)
    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        EyeIcon(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            crossed = isVisible,
            size = 20.dp,
        )
    }
}

/** Alttaki tam genişlik ana buton ("KAYIT OL", "GİRİŞ YAP"). Pasifken soluk zemin. */
@Composable
fun AuthSubmitButton(
    @StringRes text: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .padding(horizontal = AuthContentHorizontalPadding)
            .fillMaxWidth()
            .height(ButtonHeight),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = DisabledContainerAlpha),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = DisabledContentAlpha),
        ),
    ) {
        Text(
            text = stringResource(text),
            style = MaterialTheme.fiteraType.brandButton,
        )
    }
}

/** "Hesabın var mı? Giriş yap" tipi alt satır; eylem kısmı vurgu renginde ve tıklanabilir. */
@Composable
fun AuthFooterPrompt(
    @StringRes question: Int,
    @StringRes action: Int,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        Text(
            text = stringResource(question),
            style = linkStyle(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(4.dp))
        AuthTextLink(text = action, onClick = onActionClick)
    }
}

/** Vurgu renginde, dokunulabilir metin ("Giriş yap", "Şifremi unuttum"). */
@Composable
fun AuthTextLink(@StringRes text: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(text),
        style = linkStyle(),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
    )
}

@Composable
private fun linkStyle() = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp)
