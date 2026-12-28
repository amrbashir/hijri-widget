package me.amrbashir.hijriwidget.preference_activity.screens.settings

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupScope
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import me.amrbashir.hijriwidget.Logs
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.composables.ScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.mainNavigationBarPadding

@Serializable
data object LogsRoute

fun NavGraphBuilder.logsDestination() {
	composable<LogsRoute> { LogsScreen() }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LogsScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.logs))

	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	val state by Logs.state.collectAsStateWithLifecycle()
	var refreshing by remember { mutableStateOf(false) }
	val pullState = rememberPullToRefreshState()
	var showIssueDialog by rememberSaveable { mutableStateOf(false) }
	val description = rememberTextFieldState()

	fun refreshLogs() {
		if (refreshing) return
		refreshing = true
		scope.launch {
			try {
				Logs.refresh()
			} finally {
				refreshing = false
			}
		}
	}

	ScreenLayout(
		modifier = Modifier.fillMaxSize(),
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		LogsActions(
			canSend = state.status == Logs.Status.Ready,
			refreshing = refreshing,
			onSend = { showIssueDialog = true },
			onCopy = { Logs.copy(context) },
			onRefresh = ::refreshLogs,
			onClear = { scope.launch { Logs.clear() } },
		)

		state.error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }

		PullToRefreshBox(
			isRefreshing = refreshing,
			onRefresh = ::refreshLogs,
			state = pullState,
			modifier = Modifier.weight(1F).fillMaxWidth().mainNavigationBarPadding(),
			indicator = {
				PullToRefreshDefaults.LoadingIndicator(
					state = pullState,
					isRefreshing = refreshing,
					modifier = Modifier.align(Alignment.TopCenter),
				)
			},
		) {
			LogsContainer(state = state, modifier = Modifier.fillMaxSize())
		}
	}

	if (showIssueDialog) {
		val dismiss = {
			showIssueDialog = false
			description.clearText()
		}
		AlertDialog(
			onDismissRequest = dismiss,
			title = { Text(stringResource(R.string.report_issue)) },
			text = {
				Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
					Text(stringResource(R.string.issue_report_hint))
					OutlinedTextField(
						state = description,
						label = { Text(stringResource(R.string.issue_description)) },
						labelPosition = TextFieldLabelPosition.Inside(),
						placeholder = { Text(stringResource(R.string.issue_description_hint)) },
						modifier = Modifier.fillMaxWidth(),
						shape = OutlinedTextFieldDefaults.roundedShape,
						colors = OutlinedTextFieldDefaults.tonalColors(),
						lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 5),
					)
				}
			},
			confirmButton = {
				TextButton(
					enabled = description.text.isNotBlank() && state.status == Logs.Status.Ready,
					onClick = {
						if (Logs.openIssueDraft(context, description.text.toString())) description.clearText()
						showIssueDialog = false
					},
					shapes = ButtonDefaults.shapes(),
				) {
					Text(stringResource(R.string.open_email_app))
				}
			},
			dismissButton = {
				TextButton(onClick = dismiss, shapes = ButtonDefaults.shapes()) {
					Text(stringResource(R.string.cancel))
				}
			},
		)
	}
}

@Composable
private fun LogsActions(
	canSend: Boolean,
	refreshing: Boolean,
	onSend: () -> Unit,
	onCopy: () -> Unit,
	onRefresh: () -> Unit,
	onClear: () -> Unit,
) {
	val reportLabel = stringResource(R.string.report_issue)
	val copyLabel = stringResource(R.string.copy_logs)
	val refreshLabel = stringResource(R.string.refresh_logs)
	val clearLabel = stringResource(R.string.clear_logs)
	val leadingShapes = ButtonGroupDefaults.connectedLeadingButtonShapes()
	val middleShapes = ButtonGroupDefaults.connectedMiddleButtonShapes()
	val trailingShapes = ButtonGroupDefaults.connectedTrailingButtonShapes()

	ButtonGroup(
		overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
		modifier = Modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
		verticalAlignment = Alignment.CenterVertically,
	) {
		LogsAction(
			label = reportLabel,
			onClick = onSend,
			shapes = leadingShapes,
			modifier = Modifier.weight(1F),
			enabled = canSend && !refreshing,
			primary = true,
		) {
			Text(reportLabel)
		}
		LogsAction(
			label = copyLabel,
			onClick = onCopy,
			shapes = middleShapes,
			enabled = canSend && !refreshing,
		) {
			Icon(Icons.Outlined.ContentCopy, contentDescription = copyLabel)
		}
		LogsAction(
			label = refreshLabel,
			onClick = onRefresh,
			shapes = middleShapes,
			enabled = !refreshing,
		) {
			RefreshIcon(loading = refreshing)
		}
		LogsAction(
			label = clearLabel,
			onClick = onClear,
			shapes = trailingShapes,
			enabled = !refreshing,
		) {
			Icon(Icons.Outlined.DeleteSweep, contentDescription = clearLabel)
		}
	}
}

private fun ButtonGroupScope.LogsAction(
	label: String,
	onClick: () -> Unit,
	shapes: ToggleButtonShapes,
	enabled: Boolean,
	modifier: Modifier = Modifier.width(56.dp),
	primary: Boolean = false,
	content: @Composable RowScope.() -> Unit,
) {
	customItem(
		buttonGroupContent = {
			val interactionSource = remember { MutableInteractionSource() }
			Button(
				onClick = onClick,
				enabled = enabled,
				// The default limit is wider than the free space around an icon, so a pressed neighbor would shrink the icon.
				modifier = modifier.animateWidth(interactionSource, compressionLimit = 8.dp),
				shapes = ButtonDefaults.shapes(shape = shapes.shape, pressedShape = shapes.pressedShape),
				colors =
					if (primary) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
				contentPadding = PaddingValues(horizontal = 12.dp),
				interactionSource = interactionSource,
				content = content,
			)
		},
		menuContent = { menu ->
			DropdownMenuItem(
				text = { Text(label) },
				enabled = enabled,
				onClick = {
					menu.dismiss()
					onClick()
				},
			)
		},
	)
}

@Composable
private fun LogsContainer(
	state: Logs.State,
	modifier: Modifier = Modifier,
) {
	val shape = MaterialTheme.shapes.large
	// Logs are always left to right, also when the app language is not.
	val lineStyle =
		MaterialTheme.typography.bodySmall.copy(
			fontFamily = FontFamily.Monospace,
			textAlign = TextAlign.Left,
			textDirection = TextDirection.Ltr,
		)

	SelectionContainer(
		modifier = modifier.clip(shape).border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
	) {
		LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
			when (state.status) {
				Logs.Status.Loading -> item { Text(stringResource(R.string.loading_logs)) }
				Logs.Status.Failed -> Unit
				Logs.Status.Ready ->
					if (state.lines.isEmpty()) {
						item { Text(stringResource(R.string.no_logs)) }
					} else {
						items(state.lines) { Text(it, modifier = Modifier.fillMaxWidth(), style = lineStyle) }
					}
			}
		}
	}
}

@Composable
private fun RefreshIcon(loading: Boolean) {
	val rotation =
		if (loading) {
			val transition = rememberInfiniteTransition(label = "refresh")
			transition.animateFloat(
				initialValue = 0F,
				targetValue = 360F,
				animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing)),
				label = "refresh rotation",
			)
		} else {
			null
		}

	Icon(
		imageVector = Icons.Outlined.Refresh,
		modifier = Modifier.graphicsLayer { rotationZ = rotation?.value ?: 0F },
		contentDescription = stringResource(R.string.refresh_logs),
	)
}
