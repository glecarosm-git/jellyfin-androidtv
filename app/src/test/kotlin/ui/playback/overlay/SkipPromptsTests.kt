package org.jellyfin.androidtv.ui.playback.overlay

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.jellyfin.sdk.model.api.MediaSegmentDto
import org.jellyfin.sdk.model.api.MediaSegmentType
import java.util.UUID

class SkipPromptsTests : FunSpec({
	val itemId = UUID.randomUUID()
	fun segment(type: MediaSegmentType, startMs: Long, endMs: Long) = MediaSegmentDto(
		id = UUID.randomUUID(),
		itemId = itemId,
		type = type,
		startTicks = startMs * 10_000,
		endTicks = endMs * 10_000,
	)

	val intro = segment(MediaSegmentType.INTRO, 0, 80_163)
	val recap = segment(MediaSegmentType.RECAP, 80_964, 122_000)
	val credits = segment(MediaSegmentType.OUTRO, 1_279_365, 1_364_905)
	val segments = listOf(intro, recap, credits)

	test("offer the intro from zero through its last millisecond, with no timeout") {
		val prompts = SkipPrompts(segments)
		for (position in listOf(0L, 8_001L, 20_000L, 80_162L)) prompts.at(position) shouldBe intro
		prompts.at(80_163) shouldBe null
	}

	test("respect the gap before a recap and stop exactly at the recap end") {
		val prompts = SkipPrompts(segments)
		prompts.at(80_963) shouldBe null
		prompts.at(80_964) shouldBe recap
		prompts.at(121_999) shouldBe recap
		prompts.at(122_000) shouldBe null
	}

	test("switch directly between adjacent segments") {
		val adjacent = segment(MediaSegmentType.RECAP, 80_163, 122_000)
		val prompts = SkipPrompts(listOf(intro, adjacent))
		prompts.at(80_162) shouldBe intro
		prompts.at(80_163) shouldBe adjacent
	}

	test("resolve the right prompt on resume and seeks in both directions") {
		val prompts = SkipPrompts(segments)
		prompts.at(1_300_000) shouldBe credits
		prompts.at(1_364_905) shouldBe null
		prompts.at(25_000) shouldBe intro
		prompts.at(95_000) shouldBe recap
		prompts.at(20_000) shouldBe intro
	}

	test("dismiss on Back for this visit only") {
		val prompts = SkipPrompts(segments)
		prompts.dismiss(prompts.at(20_000)!!)
		prompts.at(40_000) shouldBe null
		prompts.at(80_163) shouldBe null
		prompts.at(50_000) shouldBe intro
		prompts.dismiss(intro)
		prompts.at(100_000) shouldBe recap
	}

	test("an item without prompts never offers a skip") {
		SkipPrompts(emptyList()).at(0) shouldBe null
	}
})
