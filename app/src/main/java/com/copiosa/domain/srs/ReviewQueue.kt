package com.copiosa.domain.srs

import com.copiosa.data.local.FlashcardEntity
import com.copiosa.domain.model.FlashcardState

/**
 * The cards of one review session and the learner's place in them. Pure and immutable: every
 * operation returns the queue it leads to, so the rules can be tested without a ViewModel.
 *
 * The queue holds snapshots. A card can appear more than once — each time it comes back it is
 * appended as a new entry, and the entries behind [index] are the ones already answered.
 */
data class ReviewQueue(
    val cards: List<FlashcardEntity> = emptyList(),
    val index: Int = 0,
) {
    val current: FlashcardEntity? get() = cards.getOrNull(index)

    /**
     * Moves past the current card, which the grade turned into [after]. A card still working through
     * its short (re)learning steps goes to the back of the queue, whichever button put it there:
     * it is due again in minutes, and a session that let it go would leave it to turn overdue. Once
     * it graduates to a real interval it is done for the session.
     */
    fun graded(after: FlashcardEntity): ReviewQueue =
        copy(cards = if (after.comesBack) cards + after else cards, index = index + 1)

    /**
     * Steps back to entry [at], restoring the [before] snapshot there. [requeued] says the grade
     * being taken back had appended the card; grades are undone last-first, so that entry is still
     * the final one.
     */
    fun undone(at: Int, before: FlashcardEntity, requeued: Boolean): ReviewQueue = copy(
        cards = (if (requeued) cards.dropLast(1) else cards).mapIndexed { i, c -> if (i == at) before else c },
        index = at,
    )

    /** Replaces the copies of [card] after entry [position], leaving what was already answered alone. */
    fun refreshedAfter(position: Int, card: FlashcardEntity): ReviewQueue =
        copy(cards = cards.mapIndexed { i, c -> if (i > position && c.id == card.id) card else c })

    /** Applies [transform] to every copy of one card. */
    fun updated(cardId: Long, transform: (FlashcardEntity) -> FlashcardEntity): ReviewQueue =
        copy(cards = cards.map { if (it.id == cardId) transform(it) else it })

    /**
     * Drops every copy of a card. Copies already answered sit behind [index], so the place moves
     * back by that many; otherwise the next cards would be skipped.
     */
    fun without(cardId: Long): ReviewQueue = ReviewQueue(
        cards = cards.filter { it.id != cardId },
        index = index - cards.take(index).count { it.id == cardId },
    )
}

/** Whether a just-graded card is still in its short steps, and so is due again within minutes. */
val FlashcardEntity.comesBack: Boolean
    get() = state == FlashcardState.LEARNING || state == FlashcardState.RELEARNING
