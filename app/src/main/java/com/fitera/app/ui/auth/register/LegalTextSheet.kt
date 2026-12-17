package com.fitera.app.ui.auth.register

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fitera.app.R
import com.fitera.app.ui.components.CloseIcon
import com.fitera.app.ui.theme.fiteraType
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

private val SheetHorizontalPadding = 24.dp
private val ButtonHeight = 52.dp
private const val DisabledContainerAlpha = 0.12f
private const val DisabledContentAlpha = 0.45f
private const val BodyAlpha = 0.80f


@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LegalTextSheet(
    document: LegalDocument,
    canAccept: Boolean,
    onScrolledToEnd: () -> Unit,
    onAccept: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val content = document.content()
    val scrollState = rememberScrollState()
    val currentOnScrolledToEnd by rememberUpdatedState(onScrolledToEnd)

    LaunchedEffect(document, scrollState) {
        snapshotFlow { scrollState.canScrollForward }
            .filter { canScrollForward -> !canScrollForward }
            .first()
        currentOnScrolledToEnd()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = null,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = SheetHorizontalPadding, end = 12.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(content.title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                val closeDescription = stringResource(R.string.legal_close)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.semantics { contentDescription = closeDescription },
                ) {
                    CloseIcon(color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = SheetHorizontalPadding, vertical = 16.dp),
            ) {
                val headings = stringArrayResource(content.headings)
                val bodies = stringArrayResource(content.bodies)
                headings.zip(bodies).forEachIndexed { index, (heading, body) ->
                    if (index > 0) Spacer(Modifier.height(18.dp))
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = BodyAlpha),
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetHorizontalPadding, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!canAccept) {
                        Text(
                            text = stringResource(R.string.legal_scroll_to_accept),
                            // Medium: 12 sp Regular ikincil renkte koyu zeminde bulanık görünüyordu (kullanıcı geri bildirimi 17.12.2026).
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Button(
                        onClick = onAccept,
                        enabled = canAccept,
                        modifier = Modifier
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
                            text = stringResource(R.string.legal_accept),
                            style = MaterialTheme.fiteraType.brandButton,
                        )
                    }
                }
            }
        }
    }
}

private class LegalContent(
    @StringRes val title: Int,
    @ArrayRes val headings: Int,
    @ArrayRes val bodies: Int,
)

private fun LegalDocument.content(): LegalContent = when (this) {
    LegalDocument.TERMS_AND_PRIVACY -> LegalContent(
        title = R.string.legal_terms_title,
        headings = R.array.legal_terms_headings,
        bodies = R.array.legal_terms_bodies,
    )
    LegalDocument.HEALTH_CONSENT -> LegalContent(
        title = R.string.legal_health_title,
        headings = R.array.legal_health_headings,
        bodies = R.array.legal_health_bodies,
    )
}
