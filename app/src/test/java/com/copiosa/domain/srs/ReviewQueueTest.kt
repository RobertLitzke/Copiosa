package com.copiosa.domain.srs

import com.copiosa.data.local.FlashcardEntity
import com.copiosa.domain.model.FlashcardState
import com.copiosa.domain.model.ReviewRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Grades go through the real scheduler, so these pin what each button does to a session. */
class ReviewQueueTest {

    private val scheduler = SpacedRepetitionScheduler()
    private val now = 1_800_000_000_000L
    private val day = 86_400_000L

    private fun card(id: Long, state: FlashcardState = FlashcardState.REVIEW) = FlashcardEntity(
        id = id,
        noteId = id,
        front = "w$id",
        back = "b$id",
        createdAt = now - 100 * day,
        targetLanguage = "es",
        nativeLanguage = "en",
        state = state,
        dueAt = now - day,
        intervalDays = if (state == FlashcardState.REVIEW) 20.0 else 0.0,
        stability = if (state == FlashcardState.NEW) null else 20.0,
        difficulty = if (state == FlashcardState.NEW) null else 5.0,
        fsrsStep = if (state == FlashcardState.RELEARNING) 0 else null,
        lastReviewedAt = if (state == FlashcardState.NEW) null else now - 21 * day,
    )

    private fun grade(card: FlashcardEntity, rating: ReviewRating) = scheduler.schedule(card, rating, now).card

    private fun ReviewQueue.grade(rating: ReviewRating) = graded(grade(current!!, rating))

    private fun ReviewQueue.ids() = cards.map { it.id }

    @Test
    fun againBringsTheCardBackAtTheEnd() {
        val q = ReviewQueue(listOf(card(1), card(2))).grade(ReviewRating.AGAIN)
        assertEquals(listOf(1L, 2L, 1L), q.ids())
        assertEquals(2L, q.current?.id)
    }

    /** The bug this class was written for: such a card left the session and sat overdue for months. */
    @Test
    fun hardOnALapsedCardBringsItBackUntilItGraduates() {
        var q = ReviewQueue(listOf(card(1))).grade(ReviewRating.AGAIN)
        q = q.grade(ReviewRating.HARD)
        assertEquals("still relearning after Hard", 1L, q.current?.id)
        q = q.grade(ReviewRating.GOOD)
        assertNull("graduated, so the session is over", q.current)
        assertEquals(3, q.cards.size)
    }

    @Test
    fun aCardLeftRelearningByAnEarlierSessionAlsoComesBackOnHard() {
        val q = ReviewQueue(listOf(card(1, FlashcardState.RELEARNING))).grade(ReviewRating.HARD)
        assertEquals(1L, q.current?.id)
    }

    @Test
    fun hardOnAnOrdinaryReviewIsDoneForTheSession() {
        for (rating in listOf(ReviewRating.HARD, ReviewRating.GOOD, ReviewRating.EASY)) {
            assertNull("$rating", ReviewQueue(listOf(card(1))).grade(rating).current)
        }
    }

    @Test
    fun aNewCardTakesASecondGoodToGraduate() {
        val once = ReviewQueue(listOf(card(1, FlashcardState.NEW))).grade(ReviewRating.GOOD)
        assertEquals(1L, once.current?.id)
        assertNull(once.grade(ReviewRating.GOOD).current)
        assertNull("Easy graduates at once", ReviewQueue(listOf(card(1, FlashcardState.NEW))).grade(ReviewRating.EASY).current)
    }

    /** Whatever the grade, a card that leaves the session has a real interval, never one of minutes. */
    @Test
    fun noGradeLeavesACardDueInMinutesOutsideTheSession() {
        for (state in FlashcardState.entries) for (rating in ReviewRating.entries) {
            val after = grade(card(1, state), rating)
            if (!after.comesBack) assertTrue("$state / $rating", after.dueAt - now >= day / 2)
        }
    }

    @Test
    fun undoRestoresTheCardAndRemovesItsReturn() {
        val start = ReviewQueue(listOf(card(1), card(2)))
        val after = grade(card(1), ReviewRating.AGAIN)
        assertTrue(after.comesBack)
        assertEquals(start, start.graded(after).undone(at = 0, before = card(1), requeued = true))

        val good = grade(card(1), ReviewRating.GOOD)
        assertFalse(good.comesBack)
        assertEquals(start, start.graded(good).undone(at = 0, before = card(1), requeued = false))
    }

    @Test
    fun refreshingTouchesOnlyTheCopiesStillAhead() {
        val q = ReviewQueue(listOf(card(1), card(2))).grade(ReviewRating.AGAIN)
        val refreshed = q.refreshedAfter(0, q.cards.last().copy(lapses = 9))
        assertEquals(listOf(0, 0, 9), refreshed.cards.map { it.lapses })
    }

    @Test
    fun deletingACardThatCameBackDoesNotSkipTheNextOne() {
        // 1 was failed and is on screen again, with 3 (also failed) waiting behind it.
        val q = ReviewQueue(listOf(card(1), card(3), card(1), card(3)), index = 2)
        val left = q.without(1)
        assertEquals(listOf(3L, 3L), left.ids())
        assertEquals(1, left.index)
        assertEquals(3L, left.current?.id)
    }

    @Test
    fun deletingTheLastCardEndsTheSession() {
        assertNull(ReviewQueue(listOf(card(1), card(2)), index = 1).without(2).current)
    }
}
