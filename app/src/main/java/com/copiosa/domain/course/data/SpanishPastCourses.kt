package com.copiosa.domain.course.data

import com.copiosa.domain.conjugation.DrillDirection
import com.copiosa.domain.conjugation.Person
import com.copiosa.domain.course.CourseDefinition

/**
 * The three Spanish past-tense courses: the preterite from zero, the imperfect from zero, then the
 * choice between them. Course and lesson ids are frozen (see [CourseDefinition]); lessons may be
 * added or reordered.
 *
 * **The shape of a lesson.** A paradigm is six endings and a learner new to a tense can hold two, so
 * the form lessons take a couple of persons at a time and a review lesson puts them back together.
 * Every lesson says when the tense is used as well as how it is built, and practice alternates
 * between bare forms from the lexicon and whole sentences written here. Forms are never typed into
 * these files: tables, drills and answers all come from the conjugation engine.
 */
internal fun spanishPastCourses(): List<CourseDefinition> = listOf(
    spanishPreterite(),
    spanishImperfect(),
    spanishPastContrast(),
)

/** The groups of persons the form lessons work through, in the order they are introduced. */
internal val YO_TU = setOf(Person.YO, Person.TU)
internal val THIRD = setOf(Person.EL, Person.ELLOS)
internal val SINGULAR = setOf(Person.YO, Person.TU, Person.EL)
internal val PLURAL = setOf(Person.NOSOTROS, Person.ELLOS)
internal val WE = setOf(Person.NOSOTROS)

internal val RECOGNISE = setOf(DrillDirection.DECODE)
internal val PATTERN_DIRECTIONS = setOf(
    DrillDirection.PRODUCE, DrillDirection.DECODE, DrillDirection.GENERALIZE,
)
internal val EVERY_DIRECTION = PATTERN_DIRECTIONS + DrillDirection.TRANSFORM
