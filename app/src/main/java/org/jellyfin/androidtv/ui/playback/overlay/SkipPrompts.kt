package org.jellyfin.androidtv.ui.playback.overlay

import org.jellyfin.androidtv.util.sdk.end
import org.jellyfin.androidtv.util.sdk.start
import org.jellyfin.sdk.model.api.MediaSegmentDto

/** Only segments configured as ASK_TO_SKIP are passed in. */
internal class SkipPrompts(private val segments: List<MediaSegmentDto>) {
	private var dismissed: MediaSegmentDto? = null

	fun dismiss(segment: MediaSegmentDto) {
		dismissed = segment
	}

	// Resolve from the playhead even after seeking or resuming in the middle of a segment.
	fun at(positionMs: Long): MediaSegmentDto? {
		val current = segments.firstOrNull {
			positionMs >= it.start.inWholeMilliseconds && positionMs < it.end.inWholeMilliseconds
		}
		if (current == dismissed) return null
		// Back only dismisses the current visit. Seeking back into the segment should offer it again.
		dismissed = null
		return current
	}
}
