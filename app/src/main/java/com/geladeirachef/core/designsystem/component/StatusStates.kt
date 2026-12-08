package com.geladeirachef.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.geladeirachef.R
import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.designsystem.theme.spacing

/** Estado de carregando: indicador circular e uma mensagem curta. */
@Composable
fun LoadingState(message: String, modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.pageMargin)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(spacing.md))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Estado de erro: ícone, mensagem e o botão "Tentar de novo". */
@Composable
fun ErrorState(message: String, onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.pageMargin),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_error),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.size(spacing.md))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Spacer(Modifier.size(spacing.lg))
        Button(
            onClick = onRetryClick,
            shape = CircleShape,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(painterResource(R.drawable.ic_refresh), contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(spacing.sm))
            Text(stringResource(R.string.action_retry), style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Mensagem para o usuário de cada falha da IA. */
@StringRes
fun Throwable.userMessageRes(): Int = when (this) {
    is AiFailure.NoInternet -> R.string.error_no_internet
    is AiFailure.MissingApiKey -> R.string.error_missing_api_key
    is AiFailure.InvalidApiKey -> R.string.error_invalid_api_key
    is AiFailure.RateLimited -> R.string.error_rate_limited
    is AiFailure.ServiceUnavailable -> R.string.error_service_unavailable
    is AiFailure.Blocked -> R.string.error_blocked
    is AiFailure.InvalidResponse -> R.string.error_invalid_response
    is AiFailure.ImageUnreadable -> R.string.error_image_unreadable
    else -> R.string.error_generic
}
