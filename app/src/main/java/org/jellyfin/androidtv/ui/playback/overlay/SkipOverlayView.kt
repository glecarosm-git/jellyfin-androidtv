package org.jellyfin.androidtv.ui.playback.overlay

import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jellyfin.androidtv.R
import org.jellyfin.androidtv.ui.base.Icon
import org.jellyfin.androidtv.ui.base.Text
import org.jellyfin.androidtv.util.sdk.end
import org.jellyfin.sdk.model.api.MediaSegmentDto
import org.jellyfin.sdk.model.api.MediaSegmentType

private val MediaSegmentType.skipLabel
	get() = when (this) {
		MediaSegmentType.INTRO -> R.string.segment_skip_intro
		MediaSegmentType.RECAP -> R.string.segment_skip_recap
		MediaSegmentType.OUTRO -> R.string.segment_skip_outro
		MediaSegmentType.PREVIEW -> R.string.segment_skip_preview
		MediaSegmentType.COMMERCIAL -> R.string.segment_skip_commercial
		MediaSegmentType.UNKNOWN -> R.string.segment_action_skip
	}

@Composable
private fun SkipOverlayComposable(type: MediaSegmentType) {
	Box(
		contentAlignment = Alignment.BottomEnd,
		modifier = Modifier.padding(48.dp)
	) {
		Row(
			modifier = Modifier
				.clip(RoundedCornerShape(8.dp))
				.background(colorResource(R.color.popup_menu_background).copy(alpha = 0.85f))
				.padding(horizontal = 18.dp, vertical = 12.dp),
			horizontalArrangement = Arrangement.spacedBy(12.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Icon(
				imageVector = ImageVector.vectorResource(R.drawable.ic_control_select),
				contentDescription = null,
				modifier = Modifier.size(32.dp),
			)

			Text(
				text = stringResource(type.skipLabel),
				color = colorResource(R.color.white),
				fontSize = 24.sp,
				fontWeight = FontWeight.SemiBold,
			)
		}
	}
}

class SkipOverlayView @JvmOverloads constructor(
	context: Context,
	attrs: AttributeSet? = null,
	defStyle: Int = 0
) : AbstractComposeView(context, attrs, defStyle) {
	private var prompts = SkipPrompts(emptyList())
	private var activeSegment by mutableStateOf<MediaSegmentDto?>(null)

	var currentPositionMs: Long = 0
		set(value) {
			field = value
			activeSegment = prompts.at(value)
		}

	var skipUiEnabled by mutableStateOf(true)

	val visible: Boolean get() = skipUiEnabled && activeSegment != null
	val targetPositionMs: Long? get() = activeSegment?.end?.inWholeMilliseconds

	internal fun setSegments(segments: List<MediaSegmentDto>) {
		prompts = SkipPrompts(segments)
		activeSegment = prompts.at(currentPositionMs)
	}

	fun dismiss() {
		activeSegment?.let { prompts.dismiss(it) }
		activeSegment = null
	}

	@Composable
	override fun Content() {
		if (skipUiEnabled) activeSegment?.let { SkipOverlayComposable(it.type) }
	}
}
