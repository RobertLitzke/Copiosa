package com.copiosa.domain.course.data

import com.copiosa.domain.conjugation.IrregularityClass
import com.copiosa.domain.conjugation.Person.EL
import com.copiosa.domain.conjugation.Person.ELLOS
import com.copiosa.domain.conjugation.Person.NOSOTROS
import com.copiosa.domain.conjugation.Person.TU
import com.copiosa.domain.conjugation.Person.YO
import com.copiosa.domain.conjugation.Tense
import com.copiosa.domain.conjugation.VerbClass
import com.copiosa.domain.course.CourseDefinition
import com.copiosa.domain.course.GraduationCardSpec
import com.copiosa.domain.course.LessonDefinition
import com.copiosa.domain.course.LessonScope

/**
 * The two cells where a regular preterite writes its accent, and so the only two the opening lesson
 * can fairly ask a learner to recognise: the accent is what it teaches them to look for.
 */
private val ACCENTED = setOf(YO, EL)

private val AR = setOf(VerbClass.AR)
private val ER_IR = setOf(VerbClass.ER, VerbClass.IR)
private val PRETERITE = setOf(Tense.PRETERITE)

internal fun spanishPreterite() = CourseDefinition(
    id = "es_preterite",
    language = "es",
    title = "The preterite",
    blurb = "The tense for things that happened and were over: what you did, what they said, how it ended.",
    parts = listOf(
        part("Regular verbs, and when to use them", from = "meaning"),
        part("Small changes that keep the sound", from = "orthographic"),
        part("Verbs with a stem of their own", from = "strong_u"),
        part("The last four, and everything together", from = "suppletive_usage"),
    ),
    lessons = listOf(

        // -- 1. meaning ----------------------------------------------------------------------
        LessonDefinition(
            id = "meaning",
            title = "What the preterite says",
            tagline = "Read a verb and tell whether it is happening now or already over.",
            estimatedMinutes = 9,
            scope = LessonScope(
                tenses = PRETERITE,
                directions = RECOGNISE,
                regularOnly = true,
                persons = ACCENTED,
            ),
            segments = listOf(
                teach(
                    "It happened, and it was over",
                    prose(
                        """
                        Use the preterite for something that happened and finished. In English it is
                        usually the simple past: *I spoke*, *she arrived*, *we ate*.

                        It is the tense that answers *¿qué pasó?* (what happened?). The event can be
                        short or long. What matters is that you are looking at the whole of it, from
                        beginning to end.
                        """,
                    ),
                    examples(
                        ex("llegar", pret(EL), "El tren **llegó** a las nueve.", "The train arrived at nine."),
                        ex(
                            "vivir", pret(NOSOTROS),
                            "**Vivimos** tres años en Sevilla.",
                            "We lived in Seville for three years.",
                            note = "Three years is a long time, but it began, it ended, and you are counting it.",
                        ),
                    ),
                ),
                teach(
                    "The accent tells you",
                    prose(
                        """
                        *Hablo* means I speak. **Habló** means he or she spoke. The letters are the
                        same. In the present the voice falls on the stem, HA-blo; in the preterite it
                        falls on the ending, ha-BLÓ, and the accent marks it.

                        With verbs like *hablar*, look for **-é** (I) and **-ó** (he, she). With
                        verbs like *comer* and *vivir*, look for **-í** (I) and **-ió** (he, she).
                        """,
                    ),
                    examples(
                        ex("hablar", pres(YO), "**Hablo** con mi madre.", "I speak to my mother."),
                        ex("hablar", pret(YO), "**Hablé** con mi madre.", "I spoke to my mother."),
                        ex("hablar", pret(EL), "**Habló** con mi madre.", "He spoke to my mother."),
                        ex("comer", pret(YO), "**Comí** en casa.", "I ate at home."),
                        ex("comer", pret(EL), "**Comió** en casa.", "She ate at home."),
                    ),
                ),
                reading(
                    means(
                        "Trabajo en un hospital.", "I work there now", "He worked there once",
                        translation = "I work in a hospital.",
                        why = "No accent: *trabajo* is the present, and it means I.",
                    ),
                    means(
                        "Trabajó en un hospital.", "She worked there once", "I work there now",
                        translation = "She worked in a hospital.",
                        why = "*Trabajó* ends in -ó: someone else, and finished.",
                    ),
                    means(
                        "Compré el pan.", "I bought it", "He bought it", "I buy it",
                        translation = "I bought the bread.",
                        why = "-é is I, in the past.",
                    ),
                    means(
                        "Compra el pan aquí.", "She buys it here", "She bought it here", "I bought it here",
                        translation = "She buys the bread here.",
                        why = "Plain -a is the present. The past would be *compró*.",
                    ),
                    means(
                        "Escribió una carta.", "He wrote it", "I wrote it", "He writes it",
                        translation = "He wrote a letter.",
                        why = "-ió is he or she, in the past.",
                    ),
                    means(
                        "Escribí una carta.", "I wrote it", "He wrote it", "I write it",
                        translation = "I wrote a letter.",
                        why = "-í is I, in the past.",
                    ),
                    means(
                        "Canto en la ducha.", "I sing, as a rule", "He sang, that time",
                        translation = "I sing in the shower.",
                        why = "No accent on the -o, so it is the present.",
                    ),
                    means(
                        "Bailó toda la noche.", "She danced, and it is over", "I dance all night",
                        translation = "She danced all night.",
                        why = "The accent on -ó makes it someone else, in the past.",
                    ),
                ),
                drill(
                    10,
                    emphasis = 0.1,
                    scope = LessonScope(
                        // Both tenses, so that "when?" is a real question.
                        tenses = setOf(Tense.PRESENT, Tense.PRETERITE),
                        directions = RECOGNISE,
                        regularOnly = true,
                        persons = ACCENTED,
                    ),
                ),
            ),
        ),

        // -- 2. -ar, yo and tú ---------------------------------------------------------------
        LessonDefinition(
            id = "regular_ar",
            title = "-ar verbs: I and you",
            tagline = "Say what you did yesterday, and ask someone else what they did.",
            estimatedMinutes = 12,
            scope = LessonScope(tenses = PRETERITE, verbClasses = AR, regularOnly = true, persons = YO_TU),
            segments = listOf(
                teach(
                    "Two endings",
                    prose(
                        """
                        Take off **-ar** and add:

                        **yo** -> **-é** · *hablé*, I spoke

                        **tú** -> **-aste** · *hablaste*, you spoke

                        The accent on **-é** is part of the word. *Hable* without it is a different
                        form, the one you use to tell someone to speak.
                        """,
                    ),
                    table(Tense.PRETERITE, "hablar", "trabajar", persons = YO_TU),
                    examples(
                        ex("trabajar", pret(YO), "Ayer **trabajé** hasta las ocho.", "Yesterday I worked until eight."),
                        ex("comprar", pret(TU), "¿**Compraste** el pan?", "Did you buy the bread?"),
                    ),
                ),
                drill(8, emphasis = 0.1),
                teach(
                    "When: yesterday, last night, on Monday",
                    prose(
                        """
                        A word that names a finished moment usually comes with the preterite: *ayer*
                        (yesterday), *anoche* (last night), *el lunes* (on Monday), *la semana
                        pasada* (last week).

                        You may hear *hablastes* with an extra **-s**. It is common in speech and it
                        is not accepted in writing. The *tú* ending is **-aste**.
                        """,
                    ),
                    examples(
                        ex("cenar", pret(YO), "Anoche **cené** con mis padres.", "Last night I had dinner with my parents."),
                        ex("olvidar", pret(TU), "El lunes **olvidaste** las llaves.", "On Monday you forgot the keys."),
                    ),
                ),
                write(
                    w("Ayer ___ con la profesora.", "hablar", pret(YO), "Yesterday I spoke to the teacher."),
                    w("¿Dónde ___ esos zapatos?", "comprar", pret(TU), "Where did you buy those shoes?"),
                    w("El sábado ___ la cena para todos.", "preparar", pret(YO), "On Saturday I made dinner for everyone."),
                    w("¿Por qué no me ___ anoche?", "llamar", pret(TU), "Why didn't you call me last night?"),
                    w("Te ___ media hora en la puerta.", "esperar", pret(YO), "I waited for you at the door for half an hour."),
                    w("¿A qué hora ___ de trabajar?", "terminar", pret(TU), "What time did you finish working?"),
                    w("La semana pasada ___ mi móvil viejo.", "arreglar", pret(YO), "Last week I repaired my old phone."),
                    w("Creo que ___ el paraguas en el taxi.", "dejar", pret(TU), "I think you left your umbrella in the taxi."),
                ),
                extra(
                    6,
                    """
                    Regular -ar verbs in the preterite, yo and tú only, with a finished time (ayer, anoche,
                    el lunes). Options: the preterite forms for yo and tú of the same verb. The sentence
                    itself must make clear who acted.
                    """,
                ),
            ),
        ),

        // -- 3. -ar, third person -------------------------------------------------------------
        LessonDefinition(
            id = "ar_third",
            title = "-ar verbs: he, she, they",
            tagline = "Tell someone what other people did, one thing after another.",
            estimatedMinutes = 13,
            scope = LessonScope(tenses = PRETERITE, verbClasses = AR, regularOnly = true, persons = THIRD),
            segments = listOf(
                teach(
                    "-ó and -aron",
                    prose(
                        """
                        **él / ella / usted** -> **-ó** · *habló*

                        **ellos / ellas / ustedes** -> **-aron** · *hablaron*

                        Only **-ó** takes an accent. Leave it off and you have written *hablo*, I
                        speak, which changes both the person and the tense.
                        """,
                    ),
                    table(Tense.PRETERITE, "hablar", "llamar", persons = THIRD),
                    examples(
                        ex("llamar", pret(EL), "Tu hermana **llamó** dos veces.", "Your sister called twice."),
                        ex("esperar", pret(ELLOS), "Mis primos **esperaron** una hora.", "My cousins waited an hour."),
                    ),
                ),
                drill(8, emphasis = 0.1),
                teach(
                    "One thing after another",
                    prose(
                        """
                        Stories move forward in the preterite. Each verb is one finished step, and the
                        next one starts where it ends: *entró, saludó y se sentó*, he came in, said
                        hello and sat down.

                        So far you have four of the six forms:

                        *hablé · hablaste · **habló** · … · … · **hablaron***
                        """,
                    ),
                    examples(
                        ex(
                            "entrar", pret(EL),
                            "**Entró**, dejó las llaves y apagó la luz.",
                            "She came in, put down the keys and turned off the light.",
                        ),
                        ex(
                            "bailar", pret(ELLOS),
                            "Cenaron, **bailaron** y volvieron en taxi.",
                            "They had dinner, danced and came back by taxi.",
                        ),
                    ),
                ),
                write(
                    w("Mi jefe ___ a las cinco y se fue.", "terminar", pret(EL), "My boss finished at five and left."),
                    w("Los niños ___ la puerta con cuidado.", "cerrar", pret(ELLOS), "The children closed the door carefully."),
                    w("Elena me ___ a los ojos y sonrió.", "mirar", pret(EL), "Elena looked me in the eye and smiled."),
                    w("Mis padres ___ la casa el año pasado.", "comprar", pret(ELLOS), "My parents bought the house last year."),
                    w("La película ___ con una boda.", "acabar", pret(EL), "The film ended with a wedding."),
                    w("Los vecinos nos ___ a subir el sofá.", "ayudar", pret(ELLOS), "The neighbours helped us carry the sofa up."),
                    w("Yo hablé primero y luego ___ ella.", "hablar", pret(EL), "I spoke first and then she spoke."),
                    w("Ayer te ___ una carta del banco. (ellos)", "enviar", pret(ELLOS), "Yesterday they sent you a letter from the bank."),
                ),
                drill(
                    6,
                    emphasis = 0.1,
                    scope = LessonScope(
                        tenses = PRETERITE, verbClasses = AR, regularOnly = true, persons = YO_TU + THIRD,
                    ),
                ),
                extra(
                    6,
                    """
                    Regular -ar verbs in the preterite, third person only, in short sequences of finished
                    actions. Options: the él/ella form and the ellos/ellas form of the same verb.
                    """,
                ),
            ),
        ),

        // -- 4. -ar, nosotros + whole paradigm -------------------------------------------------
        LessonDefinition(
            id = "ar_nosotros",
            title = "-ar verbs: we, and all six",
            tagline = "Add -amos, see where it doubles as the present, and use the whole set.",
            estimatedMinutes = 15,
            scope = LessonScope(tenses = PRETERITE, verbClasses = AR, regularOnly = true),
            segments = listOf(
                teach(
                    "-amos, which you already know",
                    prose(
                        """
                        **nosotros** -> **-amos** · *hablamos*, we spoke

                        This is also the present: *hablamos todos los días* is we speak every day, and
                        *hablamos ayer* is we spoke yesterday. The rest of the sentence decides, so
                        when you use it, give your listener a time.
                        """,
                    ),
                    table(Tense.PRETERITE, "hablar", "comprar"),
                    examples(
                        ex(
                            "hablar", pret(NOSOTROS),
                            "Ayer **hablamos** dos horas.",
                            "Yesterday we talked for two hours.",
                            note = "*Ayer* is what makes it past.",
                        ),
                        ex("comprar", pret(NOSOTROS), "**Compramos** la casa en 2019.", "We bought the house in 2019."),
                    ),
                ),
                reading(
                    means(
                        "Cenamos a las nueve todos los días.", "A habit, still true", "One evening, now over",
                        translation = "We have dinner at nine every day.",
                        why = "*Todos los días* makes it the present.",
                    ),
                    means(
                        "El viernes pasado cenamos a las once.", "One evening, now over", "A habit, still true",
                        translation = "Last Friday we had dinner at eleven.",
                        why = "*El viernes pasado* is a finished time.",
                    ),
                    means(
                        "Trabajamos juntos en 2020.", "Finished", "Still going on",
                        translation = "We worked together in 2020.",
                        why = "A year that is over makes it past.",
                    ),
                    means(
                        "Trabajamos juntos desde 2020.", "Still going on", "Finished",
                        translation = "We have worked together since 2020.",
                        why = "*Desde* with the present says that it continues.",
                    ),
                ),
                drill(10, emphasis = 0.1),
                teach(
                    "However long it lasted",
                    prose(
                        """
                        All six endings: **-é · -aste · -ó · -amos · -asteis · -aron**. The fifth goes
                        with *vosotros*, which you will meet in Spain; elsewhere people say *ustedes*
                        and use **-aron**.

                        When you say how long something lasted, use the preterite, even if it lasted a
                        lifetime: *trabajó allí cuarenta años*. A length with two ends is a finished
                        thing.
                        """,
                    ),
                    examples(
                        ex(
                            "trabajar", pret(EL),
                            "Mi abuelo **trabajó** allí cuarenta años.",
                            "My grandfather worked there for forty years.",
                        ),
                        ex("esperar", pret(NOSOTROS), "**Esperamos** toda la mañana.", "We waited all morning."),
                    ),
                ),
                write(
                    w("Anoche ___ pescado en el puerto.", "cenar", pret(NOSOTROS), "Last night we had fish for dinner at the harbour."),
                    w("Mis tíos ___ treinta años en esa fábrica.", "trabajar", pret(ELLOS), "My aunt and uncle worked in that factory for thirty years."),
                    w("Yo ___ dos horas para comprar las entradas.", "esperar", pret(YO), "I waited two hours to buy the tickets."),
                    w("El domingo ___ hasta la playa y volvimos en autobús.", "caminar", pret(NOSOTROS), "On Sunday we walked to the beach and came back by bus."),
                    w("¿Cuánto tiempo ___ en encontrar piso?", "tardar", pret(TU), "How long did you take to find a flat?", "**-aste** for *tú*. *Tardar* is to take time.", form = "tardaste"),
                    w("La lluvia nos ___ a todos.", "molestar", pret(EL), "The rain bothered all of us."),
                    w("Ayer mi hermana y yo ___ la cocina entera.", "limpiar", pret(NOSOTROS), "Yesterday my sister and I cleaned the whole kitchen.", "*Mi hermana y yo* is we, so **-amos**.", form = "limpiamos"),
                    w("Los médicos lo ___ en una noche.", "salvar", pret(ELLOS), "The doctors saved him in one night."),
                ),
                extra(
                    6,
                    """
                    Regular -ar verbs in the preterite, any person, half of them with a stated length of time
                    (dos horas, toda la noche, cuarenta años). Options: two different persons of the
                    preterite of the same verb. The sentence must make clear who acted.
                    """,
                ),
            ),
        ),

        // -- 5. -er/-ir, yo and tú ---------------------------------------------------------------
        LessonDefinition(
            id = "regular_er_ir",
            title = "-er and -ir verbs: I and you",
            tagline = "One new pair of endings covers both of the other verb classes.",
            estimatedMinutes = 12,
            scope = LessonScope(tenses = PRETERITE, verbClasses = ER_IR, regularOnly = true, persons = YO_TU),
            segments = listOf(
                teach(
                    "Two classes, one set of endings",
                    prose(
                        """
                        In the preterite, **-er** and **-ir** verbs behave the same:

                        **yo** -> **-í** · *comí*, *viví*

                        **tú** -> **-iste** · *comiste*, *viviste*

                        Put them beside the -ar endings and the pattern shows: *hablé, hablaste* and
                        *comí, comiste*. The *yo* form carries the accent and the *tú* form does not.
                        """,
                    ),
                    table(Tense.PRETERITE, "comer", "vivir", persons = YO_TU),
                    examples(
                        ex("comer", pret(YO), "Anoche **comí** demasiado.", "Last night I ate too much."),
                        ex("escribir", pret(TU), "¿Le **escribiste** al médico?", "Did you write to the doctor?"),
                    ),
                ),
                drill(8, emphasis = 0.1),
                teach(
                    "Once, and what it led to",
                    prose(
                        """
                        The preterite suits a moment that changed something: *aprendí a nadar* (I
                        learned to swim), *abrí la carta* (I opened the letter), *por fin entendí* (at
                        last I understood). Before it things were one way, and afterwards another.
                        """,
                    ),
                    examples(
                        ex("aprender", pret(YO), "**Aprendí** a nadar a los seis años.", "I learned to swim when I was six."),
                        ex("decidir", pret(TU), "¿Cuándo **decidiste** marcharte?", "When did you decide to leave?"),
                    ),
                ),
                write(
                    w("Esta mañana ___ la ventana y entró un pájaro.", "abrir", pret(YO), "This morning I opened the window and a bird came in."),
                    w("¿Qué ___ en el desayuno?", "comer", pret(TU), "What did you eat at breakfast?"),
                    w("El martes ___ un correo muy raro.", "recibir", pret(YO), "On Tuesday I received a very strange email."),
                    w("¿A qué hora ___ de casa?", "salir", pret(TU), "What time did you leave the house?"),
                    w("Anoche ___ el móvil en el cine.", "perder", pret(YO), "Last night I lost my phone at the cinema."),
                    w("¿Dónde ___ a cocinar tan bien?", "aprender", pret(TU), "Where did you learn to cook so well?"),
                    w("De niño ___ dos años en Quito.", "vivir", pret(YO), "As a child I lived in Quito for two years.", "*Dos años* counts the whole stay, so it is preterite: **viví**."),
                    w("Le ___ mi bicicleta a un vecino.", "vender", pret(YO), "I sold my bicycle to a neighbour."),
                ),
                extra(
                    6,
                    """
                    Regular -er and -ir verbs in the preterite, yo and tú only. Options: the yo form and the
                    tú form of the same verb. The sentence must make clear who acted.
                    """,
                ),
            ),
        ),

        // -- 6. -er/-ir, third person ------------------------------------------------------------
        LessonDefinition(
            id = "er_ir_third",
            title = "-er and -ir verbs: he, she, they",
            tagline = "Finish the everyday forms with -ió and -ieron.",
            estimatedMinutes = 13,
            scope = LessonScope(tenses = PRETERITE, verbClasses = ER_IR, regularOnly = true, persons = THIRD),
            segments = listOf(
                teach(
                    "-ió and -ieron",
                    prose(
                        """
                        **él / ella / usted** -> **-ió** · *comió*, *escribió*

                        **ellos / ellas / ustedes** -> **-ieron** · *comieron*, *escribieron*

                        *Como* is I eat and **comió** is he ate. Here the ending changes as well as
                        the accent, so they are easier to tell apart than *hablo* and *habló*.
                        """,
                    ),
                    table(Tense.PRETERITE, "comer", "escribir", persons = THIRD),
                    examples(
                        ex("escribir", pret(EL), "Ella me **escribió** desde Lima.", "She wrote to me from Lima."),
                        ex("recibir", pret(ELLOS), "**Recibieron** la noticia por teléfono.", "They got the news by phone."),
                    ),
                ),
                drill(8, emphasis = 0.1),
                teach(
                    "One person or several",
                    prose(
                        """
                        Some words mean many people and still count as one. *La gente* (people), *la familia*, *todo
                        el mundo* (everybody) and *nadie* (nobody) all take **-ió**.

                        *La gente salió a la calle*: people went out into the street. *Todos* is different. It is
                        plural, so *todos salieron*.
                        """,
                    ),
                    examples(
                        ex("salir", pret(EL), "La gente **salió** a la calle.", "People went out into the street."),
                        ex("salir", pret(ELLOS), "Todos **salieron** a la calle.", "They all went out into the street."),
                    ),
                ),
                write(
                    w("Mi abuela ___ en este pueblo en 1940.", "nacer", pret(EL), "My grandmother was born in this village in 1940."),
                    w("Los ladrones ___ una ventana para entrar.", "romper", pret(ELLOS), "The thieves broke a window to get in."),
                    w("El avión ___ con dos horas de retraso.", "salir", pret(EL), "The plane left two hours late."),
                    w("Mis amigos ___ antes de medianoche.", "volver", pret(ELLOS), "My friends came back before midnight."),
                    w("Ella ___ la verdad y él la escondió.", "descubrir", pret(EL), "She discovered the truth and he hid it."),
                    w("Todos ___ las escaleras sin hablar.", "subir", pret(ELLOS), "They all went up the stairs without speaking."),
                    w("El niño ___ toda la sopa y pidió más.", "comer", pret(EL), "The boy ate all the soup and asked for more."),
                    w("Las dos hermanas ___ la herencia.", "compartir", pret(ELLOS), "The two sisters shared the inheritance."),
                ),
                drill(
                    6,
                    emphasis = 0.1,
                    scope = LessonScope(
                        tenses = PRETERITE, verbClasses = ER_IR, regularOnly = true, persons = YO_TU + THIRD,
                    ),
                ),
                extra(
                    6,
                    """
                    Regular -er and -ir verbs in the preterite, third person only. Options: the él/ella form
                    and the ellos/ellas form of the same verb.
                    """,
                ),
            ),
        ),

        // -- 7. -er/-ir, nosotros ----------------------------------------------------------------
        LessonDefinition(
            id = "er_ir_nosotros",
            title = "-er and -ir verbs: we, and all six",
            tagline = "Add -imos, which is clear for comer and has two readings for vivir.",
            estimatedMinutes = 14,
            scope = LessonScope(tenses = PRETERITE, verbClasses = ER_IR, regularOnly = true),
            segments = listOf(
                teach(
                    "-imos",
                    prose(
                        """
                        **nosotros** -> **-imos** · *comimos*, *vivimos*

                        With **-er** verbs this can only be the past, because the present has another
                        vowel: *comemos* is we eat, *comimos* is we ate.

                        With **-ir** verbs the two are the same word. *Vivimos aquí* is we live here,
                        and *vivimos allí dos años* is we lived there for two years. As with
                        *hablamos*, the rest of the sentence decides.
                        """,
                    ),
                    table(Tense.PRETERITE, "comer", "vivir"),
                    examples(
                        ex(
                            "comer", pret(NOSOTROS),
                            "Ayer **comimos** en casa de mi tía.",
                            "Yesterday we ate at my aunt's house.",
                        ),
                        ex(
                            "salir", pret(NOSOTROS),
                            "**Salimos** del cine a medianoche.",
                            "We left the cinema at midnight.",
                            note = "On its own *salimos* could also be we leave.",
                        ),
                    ),
                ),
                reading(
                    means(
                        "Bebemos café por la mañana.", "A habit", "One morning",
                        translation = "We drink coffee in the morning.",
                        why = "-emos is the present of an -er verb.",
                    ),
                    means(
                        "Bebimos café y hablamos de ti.", "One occasion, now over", "A habit",
                        translation = "We drank coffee and talked about you.",
                        why = "-imos on an -er verb is always past, and it tells you that *hablamos* is past too.",
                    ),
                    means(
                        "Vivimos cinco años en Cádiz.", "We no longer live there", "We still live there",
                        translation = "We lived in Cádiz for five years.",
                        why = "A counted, finished stay. To say that you still live there: *llevamos cinco años*.",
                    ),
                    means(
                        "Vivimos en Cádiz y nos gusta mucho.", "We still live there", "We no longer live there",
                        translation = "We live in Cádiz and we like it a lot.",
                        why = "*Nos gusta* is present, so *vivimos* is as well.",
                    ),
                ),
                drill(10, emphasis = 0.1),
                teach(
                    "The second set, complete",
                    prose(
                        """
                        **-í · -iste · -ió · -imos · -isteis · -ieron**

                        Compare **-é · -aste · -ó · -amos · -asteis · -aron**. With these two rows you
                        can put any regular verb in the preterite.
                        """,
                    ),
                ),
                write(
                    w("Anoche ___ paella en la playa.", "comer", pret(NOSOTROS), "Last night we ate paella on the beach."),
                    w("El año pasado ___ el piso y nos mudamos.", "vender", pret(NOSOTROS), "Last year we sold the flat and moved."),
                    w("Los invitados ___ todo el vino.", "beber", pret(ELLOS), "The guests drank all the wine.", "*Beber* drops -er and adds **-ieron**.", form = "bebieron"),
                    w("Mi madre ___ a conducir a los cincuenta.", "aprender", pret(EL), "My mother learned to drive at fifty."),
                    w("El lunes ___ tu carta. (yo)", "recibir", pret(YO), "On Monday I received your letter."),
                    w("Ana y yo ___ juntas tres años.", "vivir", pret(NOSOTROS), "Ana and I lived together for three years."),
                    w("¿Ya ___ la puerta del garaje?", "abrir", pret(TU), "Did you open the garage door already?"),
                    w("Al final ___ quedarnos en casa.", "decidir", pret(NOSOTROS), "In the end we decided to stay at home."),
                ),
                extra(
                    6,
                    """
                    Regular -er and -ir verbs in the preterite, any person. Options: two different persons of
                    the preterite of the same verb. Never offer the present of nosotros as an option, because
                    for -ir verbs it is the same word.
                    """,
                ),
            ),
        ),

        // -- 8. usage ----------------------------------------------------------------------------
        LessonDefinition(
            id = "usage_triggers",
            title = "When to use the preterite",
            tagline = "Four situations that call for it, and the words that often come with them.",
            estimatedMinutes = 14,
            scope = LessonScope(tenses = PRETERITE, regularOnly = true),
            segments = listOf(
                teach(
                    "Four jobs",
                    prose(
                        """
                        You have met these one at a time. Here they are together.

                        **One finished event.** *La reunión terminó tarde*, the meeting ended late.

                        **Steps in a story.** *Llegué, cené y salí otra vez*, I arrived, had dinner
                        and went out again.

                        **A length of time with both ends.** *Trabajé allí cinco años*, I worked there
                        for five years.

                        **Something that cuts in.** *Dormía cuando sonó el teléfono*, I was sleeping
                        when the phone rang. The ringing is the event. The sleeping was already going
                        on, and that part takes another tense, the imperfect, which has a course of its
                        own.
                        """,
                    ),
                    examples(
                        ex("terminar", pret(EL), "La fiesta **terminó** a las tres.", "The party ended at three."),
                        ex(
                            "llamar", pret(EL),
                            "De repente alguien **llamó** a la puerta.",
                            "Suddenly someone knocked at the door.",
                            note = "*De repente* introduces an event, never a background.",
                        ),
                    ),
                ),
                reading(
                    means(
                        "Llegó, comió y se acostó.", "Three steps, one after another", "Three things at the same time",
                        translation = "He arrived, ate and went to bed.",
                        why = "A row of preterites is read in order.",
                    ),
                    means(
                        "Vivió en París durante la guerra.", "A stay with a beginning and an end", "She is still in Paris",
                        translation = "She lived in Paris during the war.",
                        why = "The war ended, and so did the stay.",
                    ),
                    means(
                        "Dormía cuando llamaste.", "Your call came while I slept", "I fell asleep after your call",
                        translation = "I was sleeping when you called.",
                        why = "*Llamaste* is the event that cuts in.",
                    ),
                ),
                drill(8, emphasis = 0.1),
                teach(
                    "Words that go with it",
                    prose(
                        """
                        *Ayer, anoche, el lunes, la semana pasada, el año pasado, en 2019* name a
                        finished time. *De repente* (suddenly), *entonces* (then), *por fin* (at last)
                        and *una vez* (once) bring in an event. *Durante dos horas* and *toda la
                        noche* give a length.

                        They are good clues. What decides, though, is how you see the event: whole and
                        over.
                        """,
                    ),
                ),
                write(
                    w("Yo ___ la puerta y de repente entró un gato.", "abrir", pret(YO), "I opened the door and suddenly a cat came in."),
                    w("El concierto ___ dos horas.", "durar", pret(EL), "The concert lasted two hours.", "A length with two ends. *Durar* adds **-ó**.", form = "duró"),
                    w("Me levanté, me vestí y ___ de casa.", "salir", pret(YO), "I got up, got dressed and left the house."),
                    w("Por fin ___ el paquete ayer. (nosotros)", "recibir", pret(NOSOTROS), "At last we received the parcel yesterday."),
                    w("Mis abuelos ___ toda su vida en el campo.", "trabajar", pret(ELLOS), "My grandparents worked in the countryside all their lives."),
                    w("Entonces ella ___ el vaso y todos callaron.", "levantar", pret(EL), "Then she raised her glass and everyone went quiet."),
                    w("Una vez ___ con una cantante famosa. (yo)", "cenar", pret(YO), "I once had dinner with a famous singer."),
                    w("Estaba cocinando cuando tú ___.", "llamar", pret(TU), "I was cooking when you called."),
                ),
                drill(6, emphasis = 0.1),
                extra(
                    8,
                    """
                    Regular verbs in the preterite, any person: finished events, steps in a sequence, a stated
                    length of time, or an event that interrupts something. Options: the preterite and the
                    present of the same verb for the same person. Never use nosotros, because for -ar and -ir
                    verbs its two forms are the same word.
                    """,
                ),
            ),
        ),

        // -- 9. all regular together ----------------------------------------------------------------
        LessonDefinition(
            id = "regular_review",
            title = "All the regular verbs",
            tagline = "Every person, every class, and nothing to tell you which ending comes next.",
            estimatedMinutes = 14,
            scope = LessonScope(tenses = PRETERITE, regularOnly = true),
            segments = listOf(
                teach(
                    "Two rows of endings",
                    prose(
                        """
                        **-ar**: -é · -aste · -ó · -amos · -asteis · -aron

                        **-er, -ir**: -í · -iste · -ió · -imos · -isteis · -ieron

                        Look at the infinitive for the row, then at who acted for the place in it. Only
                        *yo* and *él / ella* take an accent, and they always do.
                        """,
                    ),
                    table(Tense.PRETERITE, "hablar", "comer", "vivir"),
                ),
                drill(14, emphasis = 0.05),
                teach(
                    "When nobody is named",
                    prose(
                        """
                        Spanish leaves the subject out once you know who it is, so in a story the ending may be all
                        you get. If nobody new is named, look back a line.

                        *Lola perdió su bolso. Lo buscó una hora.* She lost it, and she is still the one looking.
                        """,
                    ),
                    examples(
                        ex("perder", pret(EL), "Lola **perdió** su bolso en la playa.", "Lola lost her bag on the beach."),
                        ex("llamar", pret(EL), "Después **llamó** a su madre.", "Then she called her mother."),
                    ),
                ),
                typedStory(
                    w("El sábado mis primos y yo ___ el tren a la costa.", "tomar", pret(NOSOTROS), "On Saturday my cousins and I took the train to the coast."),
                    w("Al llegar, ellos ___ una hora en el mar.", "nadar", pret(ELLOS), "When we got there, they swam in the sea for an hour.", "*Nadar* drops -ar and adds **-aron**.", form = "nadaron"),
                    w("Yo ___ un helado enorme.", "comer", pret(YO), "I ate an enormous ice cream."),
                    w("Mi prima Lola ___ su bolso en la arena.", "perder", pret(EL), "My cousin Lola lost her bag in the sand."),
                    w("Entre todos ___ debajo de cada toalla.", "mirar", pret(NOSOTROS), "Between us we looked under every towel."),
                    w("Por fin un niño lo ___ debajo de una silla.", "encontrar", pret(EL), "At last a child found it under a chair."),
                    w("Lola le ___ un refresco para darle las gracias.", "comprar", pret(EL), "Lola bought him a drink to thank him."),
                    w("Y a las nueve ___ a casa cansados y contentos.", "volver", pret(NOSOTROS), "And at nine we came home tired and happy."),
                ),
                extra(
                    8,
                    """
                    Regular verbs of all three classes in the preterite, any person. Options: two or three
                    persons of the preterite of the same verb. The sentence must make clear who acted.
                    """,
                ),
            ),
        ),

        // -- 10. -car/-gar/-zar ---------------------------------------------------------------------
        LessonDefinition(
            id = "orthographic",
            title = "Busqué, llegué, empecé",
            tagline = "Verbs in -car, -gar and -zar change a letter in one form to keep their sound.",
            estimatedMinutes = 12,
            scope = LessonScope(
                tenses = PRETERITE,
                directions = PATTERN_DIRECTIONS,
                irregularityClasses = setOf(IrregularityClass.ORTH_CAR_GAR_ZAR),
            ),
            segments = listOf(
                teach(
                    "Same sound, new letter",
                    prose(
                        """
                        Say *buscar* and then *busqué*. The sound in the middle is the same. Before an
                        *e*, though, Spanish writes that sound **qu**, because *ce* would be read
                        another way. The same happens with two more endings:

                        **-car** -> **-qué** · *buscar, busqué*

                        **-gar** -> **-gué** · *llegar, llegué*

                        **-zar** -> **-cé** · *empezar, empecé*

                        Only **yo** has the ending -é, so only *yo* changes: *buscaste, buscó,
                        buscamos*.
                        """,
                    ),
                    table(Tense.PRETERITE, "buscar", "llegar", "empezar"),
                    examples(
                        ex("buscar", pret(YO), "Te **busqué** por todas partes.", "I looked for you everywhere."),
                        ex("llegar", pret(YO), "**Llegué** tarde a la reunión.", "I arrived late at the meeting."),
                        ex(
                            "buscar", pret(TU),
                            "¿Dónde me **buscaste**?",
                            "Where did you look for me?",
                            note = "No change, because the ending starts with *a*.",
                        ),
                    ),
                ),
                drill(8, emphasis = 0.85),
                teach(
                    "The ones you will use most",
                    prose(
                        """
                        *Buscar, tocar, sacar, explicar* take **-qué**. *Llegar, pagar, jugar, apagar*
                        take **-gué**. *Empezar, comenzar, cruzar* take **-cé**.

                        *Empezar* and *jugar* change their stem in the present (*empiezo*, *juego*).
                        In the preterite they do not: *empecé*, *jugué*.
                        """,
                    ),
                    examples(
                        ex("pagar", pret(YO), "**Pagué** la cuenta con tarjeta.", "I paid the bill by card."),
                        ex("jugar", pret(YO), "Ayer **jugué** al tenis.", "Yesterday I played tennis."),
                    ),
                ),
                write(
                    w("Anoche ___ a casa muy cansada.", "llegar", pret(YO), "Last night I got home very tired."),
                    w("Ayer ___ a leer una novela nueva.", "empezar", pret(YO), "Yesterday I started reading a new novel."),
                    w("Yo ___ las bebidas y él la comida.", "pagar", pret(YO), "I paid for the drinks and he paid for the food."),
                    w("Marta ___ las llaves en todos los bolsillos.", "buscar", pret(EL), "Marta looked for the keys in every pocket."),
                    w("Se lo ___ tres veces y no me entendió. (yo)", "explicar", pret(YO), "I explained it to him three times and he didn't understand me."),
                    w("¿A qué hora ___ al aeropuerto?", "llegar", pret(TU), "What time did you get to the airport?"),
                    w("Con esa cámara ___ mis mejores fotos.", "sacar", pret(YO), "I took my best photos with that camera."),
                    w("De pequeño ___ la guitarra dos años. (yo)", "tocar", pret(YO), "As a child I played the guitar for two years.", "*Dos años* counts it, so preterite. And -car becomes **-qué**."),
                ),
                drill(6, emphasis = 0.9),
                extra(
                    6,
                    """
                    Verbs in -car, -gar and -zar in the preterite, mostly yo. Options: the correct spelling
                    and the spelling with the letter unchanged (buscé, llegé, empezé).
                    """,
                ),
            ),
        ),

        // -- 11. i -> y -----------------------------------------------------------------------------
        LessonDefinition(
            id = "orth_y_hiatus",
            title = "Leyó, oyó, cayó",
            tagline = "When the stem ends in a vowel, he and they swap the i for a y.",
            estimatedMinutes = 12,
            scope = LessonScope(
                tenses = PRETERITE,
                directions = PATTERN_DIRECTIONS,
                irregularityClasses = setOf(IrregularityClass.ORTH_Y_HIATUS),
            ),
            segments = listOf(
                teach(
                    "No i between two vowels",
                    prose(
                        """
                        Take *leer* and add *-ió*: *leió* would have an *i* caught between two vowels.
                        Spanish writes it **y**:

                        *leer* -> **leyó**, **leyeron**

                        *creer* -> **creyó**, **creyeron**

                        *oír* -> **oyó**, **oyeron**

                        The other persons keep the *i* and give it an accent, so that it stays a
                        syllable of its own: *leí, leíste, leímos*.
                        """,
                    ),
                    table(Tense.PRETERITE, "leer", "oír"),
                    examples(
                        ex("leer", pret(ELLOS), "Los niños **leyeron** el cartel.", "The children read the sign."),
                        ex("creer", pret(EL), "Nadie me **creyó**.", "Nobody believed me."),
                        ex("leer", pret(YO), "Anoche **leí** tu mensaje.", "Last night I read your message."),
                    ),
                ),
                drill(8, emphasis = 0.85),
                teach(
                    "Falling, building, running away",
                    prose(
                        """
                        *Caer* (to fall) does the same: **cayó**, **cayeron**. So do verbs in **-uir**:
                        *construir* -> **construyó**, *destruir* -> **destruyó**, *huir* -> **huyó**.

                        The -uir verbs differ in one detail. Their *tú* and *nosotros* forms have no
                        accent: *construiste, construimos*.
                        """,
                    ),
                    examples(
                        ex("caer", pret(EL), "El vaso se **cayó** de la mesa.", "The glass fell off the table."),
                        ex("construir", pret(ELLOS), "**Construyeron** el puente en un año.", "They built the bridge in a year."),
                    ),
                ),
                write(
                    w("Mi padre ___ la carta dos veces.", "leer", pret(EL), "My father read the letter twice."),
                    w("Los vecinos ___ un ruido y llamaron a la policía.", "oír", pret(ELLOS), "The neighbours heard a noise and called the police."),
                    w("El niño se ___ de la bicicleta.", "caer", pret(EL), "The boy fell off his bicycle."),
                    w("Al principio ellos no me ___.", "creer", pret(ELLOS), "At first they didn't believe me."),
                    w("El fuego ___ la fábrica en una noche.", "destruir", pret(EL), "The fire destroyed the factory in one night."),
                    w("Los dos hombres ___ por la ventana.", "huir", pret(ELLOS), "The two men escaped through the window."),
                    w("Ayer ___ en el periódico que cierran el cine. (yo)", "leer", pret(YO), "Yesterday I read in the newspaper that the cinema is closing."),
                    w("¿Tú también ___ ese ruido?", "oír", pret(TU), "Did you hear that noise too?"),
                ),
                drill(6, emphasis = 0.9),
                extra(
                    6,
                    """
                    Leer, creer, oír, caer, construir, destruir and huir in the preterite, third person.
                    Options: the correct form with y and the form with i (leió, oió, cayeron / caieron).
                    """,
                ),
            ),
        ),

        // -- 12. stem raise ---------------------------------------------------------------------------
        LessonDefinition(
            id = "stem_raise",
            title = "Pidió, durmió",
            tagline = "Some -ir verbs change one vowel, and only for he, she and they.",
            estimatedMinutes = 13,
            scope = LessonScope(
                tenses = PRETERITE,
                directions = PATTERN_DIRECTIONS,
                irregularityClasses = setOf(IrregularityClass.STEM_RAISE_PRET),
            ),
            segments = listOf(
                teach(
                    "One vowel, two forms",
                    prose(
                        """
                        *Pedir* and *dormir* have regular endings. In the third person their stem vowel
                        also changes: *e* becomes **i**, and *o* becomes **u**.

                        *pedí, pediste, **pidió**, pedimos, **pidieron***

                        *dormí, dormiste, **durmió**, dormimos, **durmieron***
                        """,
                    ),
                    table(Tense.PRETERITE, "pedir", "dormir"),
                    examples(
                        ex("pedir", pret(EL), "Ella **pidió** un té.", "She ordered a tea."),
                        ex("dormir", pret(ELLOS), "Los niños **durmieron** en el coche.", "The children slept in the car."),
                        ex("pedir", pret(YO), "Yo **pedí** lo de siempre.", "I ordered the usual.", note = "*Yo* keeps the e."),
                    ),
                ),
                drill(8, emphasis = 0.85),
                teach(
                    "Which verbs do it",
                    prose(
                        """
                        The **-ir** verbs that change their stem in the present: *pedir (pido), servir
                        (sirvo), seguir (sigo), vestir (visto), sentir (siento), mentir (miento),
                        preferir (prefiero), dormir (duermo), morir (muero)*.

                        Verbs in -ar and -er never do it, whatever happens in the present: *volver* is
                        *vuelvo* but **volvió**, and *perder* is *pierdo* but **perdió**.
                        """,
                    ),
                    examples(
                        ex("seguir", pret(EL), "**Siguió** hablando dos horas.", "He went on talking for two hours."),
                        ex("volver", pret(EL), "**Volvió** muy tarde.", "He came back very late.", note = "An -er verb, so the o stays."),
                    ),
                ),
                write(
                    w("El camarero nos ___ la sopa fría.", "servir", pret(EL), "The waiter served us cold soup."),
                    w("Mis padres ___ quedarse en casa.", "preferir", pret(ELLOS), "My parents preferred to stay at home."),
                    w("Anoche ___ solo cuatro horas. (yo)", "dormir", pret(YO), "Last night I slept only four hours."),
                    w("Su abuelo ___ en 1998.", "morir", pret(EL), "His grandfather died in 1998."),
                    w("Los testigos ___ al juez.", "mentir", pret(ELLOS), "The witnesses lied to the judge."),
                    w("¿Por qué no me ___ ayuda?", "pedir", pret(TU), "Why didn't you ask me for help?"),
                    w("La policía los ___ hasta el puerto.", "seguir", pret(EL), "The police followed them to the harbour."),
                    w("Marta ___ un dolor en la espalda y se sentó.", "sentir", pret(EL), "Marta felt a pain in her back and sat down."),
                ),
                drill(6, emphasis = 0.9),
                extra(
                    6,
                    """
                    Pedir, servir, seguir, sentir, mentir, preferir, dormir and morir in the preterite, any
                    person. Options: the correct form and the same form with the other stem vowel (pedió /
                    pidió, dormí / durmí).
                    """,
                ),
            ),
        ),

        // -- 13. strong preterites, u-stems ------------------------------------------------------------
        LessonDefinition(
            id = "strong_u",
            title = "Tuve, estuve, pude",
            tagline = "Verbs with a past stem in u, and the one set of endings they share.",
            estimatedMinutes = 14,
            scope = LessonScope(
                tenses = PRETERITE,
                directions = PATTERN_DIRECTIONS,
                irregularityClasses = setOf(IrregularityClass.STRONG_PRET_U),
            ),
            segments = listOf(
                teach(
                    "A new stem and new endings",
                    prose(
                        """
                        About a dozen very common verbs form the preterite in their own way. They swap
                        their stem for another and add these endings, whatever their class:

                        **-e · -iste · -o · -imos · -isteis · -ieron**

                        *tener* -> **tuv-**: *tuve, tuviste, tuvo, tuvimos, tuvisteis, tuvieron*

                        There are no accents, because the voice stays on the stem: TU-ve, TU-vo. That
                        is also how you hear the difference from *hablé* and *habló*.
                        """,
                    ),
                    table(Tense.PRETERITE, "tener", "estar"),
                    examples(
                        ex("tener", pret(YO), "**Tuve** que esperar.", "I had to wait."),
                        ex(
                            "tener", pret(EL),
                            "**Tuvo** mucha suerte.",
                            "She was very lucky.",
                            note = "-e is I, -o is he or she.",
                        ),
                        ex("estar", pret(NOSOTROS), "**Estuvimos** allí toda la tarde.", "We were there all afternoon."),
                    ),
                ),
                drill(8, emphasis = 0.9),
                teach(
                    "The verbs with u",
                    prose(
                        """
                        *tener* -> **tuv-** · *estar* -> **estuv-** · *andar* -> **anduv-**

                        *poder* -> **pud-** · *poner* -> **pus-** · *saber* -> **sup-** · *haber* ->
                        **hub-**

                        Verbs built on these follow them: *mantener* -> **mantuvo**, *obtener* ->
                        **obtuvo**, *suponer* -> **supuso**.

                        Two meanings to notice. *Supe* is I found out, and *no pude* is I tried and
                        could not. *Hubo* is there was: *hubo un accidente*.
                        """,
                    ),
                    examples(
                        ex("poder", pret(YO), "Anoche no **pude** dormir.", "Last night I couldn't sleep."),
                        ex("saber", pret(YO), "Lo **supe** por tu hermana.", "I found out from your sister."),
                        ex("andar", pret(NOSOTROS), "**Anduvimos** diez kilómetros.", "We walked ten kilometres."),
                    ),
                ),
                write(
                    w("Ayer ___ que salir antes del trabajo. (yo)", "tener", pret(YO), "Yesterday I had to leave work early."),
                    w("Mi hermano ___ enfermo toda la semana.", "estar", pret(EL), "My brother was ill all week.", "*Toda la semana* counts it. And **estuv-** plus -o."),
                    w("¿Dónde ___ mis gafas?", "poner", pret(TU), "Where did you put my glasses?"),
                    w("Los bomberos no ___ entrar en la casa.", "poder", pret(ELLOS), "The firefighters couldn't get into the house."),
                    w("Ella ___ la verdad el día de la boda.", "saber", pret(EL), "She found out the truth on the day of the wedding."),
                    w("Los peregrinos ___ treinta kilómetros bajo la lluvia.", "andar", pret(ELLOS), "The pilgrims walked thirty kilometres in the rain."),
                    w("El año pasado nosotros ___ tres gatos en casa a la vez.", "tener", pret(NOSOTROS), "Last year we had three cats at home at the same time."),
                    w("Nadie ___ contestar la pregunta.", "poder", pret(EL), "Nobody could answer the question."),
                ),
                drill(6, emphasis = 0.95),
                extra(
                    6,
                    """
                    Tener, estar, andar, poder, poner and saber in the preterite, any person. Options: the
                    correct form and the form the regular pattern would give (tenió, andé, ponió).
                    """,
                ),
            ),
        ),

        // -- 14. strong preterites, i- and j-stems ------------------------------------------------------
        LessonDefinition(
            id = "strong_i_j",
            title = "Hice, vine, dije",
            tagline = "The same endings on stems in i and j, with one letter that goes missing.",
            estimatedMinutes = 14,
            scope = LessonScope(
                tenses = PRETERITE,
                directions = PATTERN_DIRECTIONS,
                irregularityClasses = setOf(IrregularityClass.STRONG_PRET_I, IrregularityClass.STRONG_PRET_J),
            ),
            segments = listOf(
                teach(
                    "Stems with i",
                    prose(
                        """
                        The endings are the ones you know from *tuve*: **-e, -iste, -o, -imos,
                        -isteis, -ieron**.

                        *hacer* -> **hic-** · *querer* -> **quis-** · *venir* -> **vin-**

                        *Hacer* has one change of spelling. Before *o* a *c* would sound like a k, so
                        it is written **hizo**.
                        """,
                    ),
                    table(Tense.PRETERITE, "hacer", "venir"),
                    examples(
                        ex("hacer", pret(EL), "¿Quién **hizo** la cena?", "Who made dinner?"),
                        ex("venir", pret(TU), "¿Por qué no **viniste**?", "Why didn't you come?"),
                        ex("querer", pret(EL), "No **quiso** entrar.", "He refused to come in.", note = "*No quiso* is he refused."),
                    ),
                ),
                drill(8, emphasis = 0.9),
                teach(
                    "Stems with j",
                    prose(
                        """
                        *decir* -> **dij-** · *traer* -> **traj-** · *conducir* -> **conduj-**

                        After the *j*, *they* drops an i: **dijeron**, **trajeron**, **condujeron**.
                        Every verb in *-ducir* works like *conducir*: *traducir* -> **tradujo**,
                        *producir* -> **produjo**.
                        """,
                    ),
                    table(Tense.PRETERITE, "decir"),
                    examples(
                        ex("decir", pret(ELLOS), "No me **dijeron** nada.", "They told me nothing."),
                        ex("traer", pret(YO), "**Traje** algo de beber.", "I brought something to drink."),
                        ex("conducir", pret(EL), "**Condujo** toda la noche.", "She drove all night."),
                    ),
                ),
                write(
                    w("Ayer ___ la compra antes de comer. (yo)", "hacer", pret(YO), "Yesterday I did the shopping before lunch."),
                    w("Mi tío ___ de Chile para la boda.", "venir", pret(EL), "My uncle came from Chile for the wedding."),
                    w("Los niños ___ un castillo de arena.", "hacer", pret(ELLOS), "The children made a sandcastle."),
                    w("¿Qué te ___ el médico?", "decir", pret(EL), "What did the doctor tell you?"),
                    w("Mis amigas ___ el postre y yo puse la mesa.", "traer", pret(ELLOS), "My friends brought dessert and I set the table."),
                    w("El niño no ___ comer las verduras.", "querer", pret(EL), "The boy refused to eat the vegetables."),
                    w("Todos ___ que sí.", "decir", pret(ELLOS), "They all said yes."),
                    w("¿Cómo ___ hasta aquí, en coche o en tren?", "venir", pret(TU), "How did you get here, by car or by train?"),
                ),
                drill(6, emphasis = 0.95),
                extra(
                    6,
                    """
                    Hacer, querer, venir, decir, traer and conducir in the preterite, any person. Options: the
                    correct form and the form a learner would invent (hació, dijieron, venió).
                    """,
                ),
            ),
        ),

        // -- 15. strong preterites together --------------------------------------------------------------
        LessonDefinition(
            id = "strong_preterites",
            title = "All the verbs with their own stem",
            tagline = "Thirteen stems, one row of endings, and nothing to tell you which stem is next.",
            estimatedMinutes = 15,
            scope = LessonScope(
                tenses = PRETERITE,
                directions = EVERY_DIRECTION,
                irregularityClasses = setOf(
                    IrregularityClass.STRONG_PRET_U,
                    IrregularityClass.STRONG_PRET_I,
                    IrregularityClass.STRONG_PRET_J,
                    IrregularityClass.STRONG_PRET_ENDING,
                ),
            ),
            segments = listOf(
                teach(
                    "Three groups",
                    prose(
                        """
                        **u**: tuv-, estuv-, anduv-, pud-, pus-, sup-, hub-

                        **i**: hic- (*hizo*), quis-, vin-

                        **j**: dij-, traj-, conduj- (*dijeron*, with no i)

                        **Endings for all of them**: -e, -iste, -o, -imos, -isteis, -ieron

                        Some cards start from *they* and ask for another form. The past
                        subjunctive is built on that stem, so it is worth knowing well.
                        """,
                    ),
                    table(Tense.PRETERITE, "tener", "hacer", "decir"),
                ),
                drill(12, emphasis = 0.95),
                teach(
                    "Couldn't and wouldn't",
                    prose(
                        """
                        Two of these verbs say more in the preterite than you might expect.

                        **No pudo** is he tried and couldn't. **No quiso** is she refused. Both turn up in the story
                        that follows, and the course on choosing between the two pasts comes back to them.
                        """,
                    ),
                    examples(
                        ex("poder", pret(EL), "No **pudo** abrir la caja.", "He couldn't open the box."),
                        ex("querer", pret(EL), "No **quiso** decirme su nombre.", "She refused to tell me her name."),
                    ),
                ),
                typedStory(
                    w("El viernes mis suegros ___ a cenar.", "venir", pret(ELLOS), "On Friday my in-laws came to dinner."),
                    w("Yo ___ una tarta de limón.", "hacer", pret(YO), "I made a lemon tart."),
                    w("Mi marido ___ la mesa del salón.", "poner", pret(EL), "My husband set the table in the living room."),
                    w("Ellos ___ una botella de vino.", "traer", pret(ELLOS), "They brought a bottle of wine."),
                    w("A mitad de la cena mi suegro ___: «Nos mudamos a Perú».", "decir", pret(EL), "Halfway through dinner my father-in-law said: “We're moving to Peru.”"),
                    w("Nadie ___ decir nada durante un minuto.", "poder", pret(EL), "Nobody could say anything for a minute."),
                    w("Mi suegra no ___ dar más explicaciones.", "querer", pret(EL), "My mother-in-law refused to explain any further."),
                    w("Y nosotros ___ despiertos hasta las tres.", "estar", pret(NOSOTROS), "And we were awake until three."),
                ),
                extra(
                    8,
                    """
                    Tener, estar, andar, poder, poner, saber, hacer, querer, venir, decir, traer and conducir
                    in the preterite, any person. Options: the correct form and the form the regular pattern
                    would give.
                    """,
                ),
            ),
        ),

        // -- 16. ser / ir / dar / ver ----------------------------------------------------------------------
        LessonDefinition(
            id = "suppletive_usage",
            title = "Ser, ir, dar, ver",
            tagline = "Four short verbs to learn by heart, two of which share every form.",
            estimatedMinutes = 13,
            scope = LessonScope(tenses = PRETERITE, verbs = setOf("ser", "ir", "dar", "ver")),
            segments = listOf(
                teach(
                    "One set of forms, two verbs",
                    prose(
                        """
                        *Ser* (to be) and *ir* (to go) have the same preterite:

                        **fui · fuiste · fue · fuimos · fuisteis · fueron**

                        The next word tells you which it is. *Fui a la fiesta* is I went, because of
                        the **a**. *Fui profesor* is I was a teacher.
                        """,
                    ),
                    table(Tense.PRETERITE, "ir"),
                    examples(
                        ex("ir", pret(NOSOTROS), "El sábado **fuimos** a la playa.", "On Saturday we went to the beach."),
                        ex("ser", pret(EL), "**Fue** una noche inolvidable.", "It was an unforgettable night."),
                    ),
                ),
                reading(
                    means(
                        "Fue director del banco.", "He was", "He went",
                        translation = "He was the manager of the bank.",
                        why = "A job follows, with no *a*.",
                    ),
                    means(
                        "Fue al banco.", "He went", "He was",
                        translation = "He went to the bank.",
                        why = "*Al* is *a* + *el*: a destination.",
                    ),
                    means(
                        "Fueron muy amables.", "They were", "They went",
                        translation = "They were very kind.",
                        why = "An adjective follows.",
                    ),
                    means(
                        "Fueron en tren.", "They went", "They were",
                        translation = "They went by train.",
                        why = "*En tren* says how they travelled.",
                    ),
                ),
                drill(6, emphasis = 0.7, scope = LessonScope(tenses = PRETERITE, verbs = setOf("ser", "ir"))),
                teach(
                    "Dar and ver",
                    prose(
                        """
                        *Ver* is regular, and *dar* takes the endings of an -er verb:

                        **vi · viste · vio · vimos · visteis · vieron**

                        **di · diste · dio · dimos · disteis · dieron**

                        *Vi, vio, di* and *dio* have no accent. They are one syllable long, so there is
                        only one place for the voice to fall.
                        """,
                    ),
                    table(Tense.PRETERITE, "dar", "ver"),
                    examples(
                        ex("dar", pret(ELLOS), "Me **dieron** otra oportunidad.", "They gave me another chance."),
                        ex("ver", pret(EL), "Nadie lo **vio** salir.", "Nobody saw him leave."),
                    ),
                ),
                write(
                    w("El verano pasado mis tíos ___ a Marruecos.", "ir", pret(ELLOS), "Last summer my aunt and uncle went to Morocco."),
                    w("Anoche ___ una película buenísima. (yo)", "ver", pret(YO), "Last night I saw a really good film."),
                    w("Mi abuela me ___ este anillo.", "dar", pret(EL), "My grandmother gave me this ring."),
                    w("Su primer trabajo ___ en un circo.", "ser", pret(EL), "His first job was in a circus."),
                    w("¿A quién le ___ las llaves?", "dar", pret(TU), "Who did you give the keys to?"),
                    w("El domingo mi mujer y yo ___ al teatro.", "ir", pret(NOSOTROS), "On Sunday my wife and I went to the theatre."),
                    w("Ellos nos ___ desde la ventana.", "ver", pret(ELLOS), "They saw us from the window."),
                    w("La fiesta de anoche ___ un desastre.", "ser", pret(EL), "Last night's party was a disaster."),
                    w("Nosotros le ___ un beso y nos fuimos.", "dar", pret(NOSOTROS), "We gave her a kiss and left."),
                    w("Ayer ___ al dentista y no me dolió nada. (yo)", "ir", pret(YO), "Yesterday I went to the dentist and it didn't hurt at all."),
                ),
                extra(
                    6,
                    """
                    Ser, ir, dar and ver in the preterite, any person. Options: two different persons of the
                    same verb. The sentence must make clear who acted.
                    """,
                ),
            ),
        ),

        // -- 17. consolidation ----------------------------------------------------------------------------------
        LessonDefinition(
            id = "consolidation",
            title = "The whole preterite",
            tagline = "Every kind of verb in one sitting, and a short story to finish in your own spelling.",
            estimatedMinutes = 16,
            scope = LessonScope(tenses = PRETERITE, directions = EVERY_DIRECTION),
            segments = listOf(
                teach(
                    "Which kind is it?",
                    prose(
                        """
                        Before you write a form, ask what kind of verb it is.

                        **Regular?** Two rows of endings, with accents on *yo* and *él*.

                        **A spelling change?** *Busqué, llegué, empecé* for *yo*; *leyó, oyó* for *él*.

                        **An -ir verb that changes in the present?** *Pidió, durmió*, third person only.

                        **A stem of its own?** *Tuve, hice, dije*, with no accents.

                        **One of the four?** *Fui, di, vi*.
                        """,
                    ),
                    table(Tense.PRETERITE, "hablar", "comer", "tener", "ir"),
                ),
                drill(12, emphasis = 0.6),
                teach(
                    "One thing after another",
                    prose(
                        """
                        In a story each preterite is a new step: *me levanté, abrí la puerta y salí*.

                        *Cuando* with the preterite works the same way. *Cuando abrí, no vi a nadie*: first the door
                        opened, and then I saw that nobody was there.
                        """,
                    ),
                    examples(
                        ex("llegar", pret(YO), "Cuando **llegué**, llamé a mi hermana.", "When I arrived, I called my sister."),
                        ex("salir", pret(ELLOS), "Cerraron la puerta y **salieron**.", "They shut the door and went out."),
                    ),
                ),
                typedStory(
                    w("Anoche ___ algo muy raro en mi calle.", "ocurrir", pret(EL), "Last night something very strange happened in my street."),
                    w("A las doce ___ un golpe en la puerta. (yo)", "oír", pret(YO), "At twelve I heard a knock at the door."),
                    w("Me levanté y ___ despacio por el pasillo.", "ir", pret(YO), "I got up and went slowly along the hall."),
                    w("Cuando abrí, no ___ a nadie.", "ver", pret(YO), "When I opened it, I didn't see anyone."),
                    w("En el suelo ___ una caja pequeña.", "encontrar", pret(YO), "On the floor I found a small box."),
                    w("La ___ encima de la mesa y llamé a mi hermana.", "poner", pret(YO), "I put it on the table and called my sister."),
                    w("Ella ___ en diez minutos.", "venir", pret(EL), "She came in ten minutes."),
                    w("Las dos ___ la nota que había dentro.", "leer", pret(NOSOTROS), "The two of us read the note that was inside."),
                    w("Solo decía: «Perdón, me ___ de casa».", "equivocar", pret(YO), "It only said: “Sorry, I got the wrong house.”"),
                    w("Esa noche mi hermana ___ en mi sofá.", "dormir", pret(EL), "That night my sister slept on my sofa."),
                ),
                extra(
                    8,
                    """
                    The whole preterite, any verb and person. Options: the correct form and the most tempting
                    wrong one for that verb: the regular pattern on an irregular verb, or another person.
                    """,
                ),
            ),
        ),
    ),
    graduationCards = listOf(
        GraduationCardSpec("Anoche {{c1::vi}} una película en casa. (ver)", "Last night I watched a film at home."),
        GraduationCardSpec("El verano pasado {{c1::fuimos}} a Portugal. (ir)", "Last summer we went to Portugal."),
        GraduationCardSpec("¿Quién te {{c1::dijo}} eso? (decir)", "Who told you that?"),
        GraduationCardSpec("Ayer no {{c1::pude}} dormir bien. (poder)", "Yesterday I couldn't sleep well."),
        GraduationCardSpec(
            "Te {{c1::busqué}} por todas partes y no te encontré. (buscar)",
            "I looked for you everywhere and didn't find you.",
        ),
        GraduationCardSpec("Ella {{c1::pidió}} un café con leche. (pedir)", "She ordered a coffee with milk."),
        GraduationCardSpec("De repente {{c1::empezó}} a llover. (empezar)", "Suddenly it started to rain."),
        GraduationCardSpec(
            "Mis abuelos {{c1::vivieron}} veinte años en Buenos Aires. (vivir)",
            "My grandparents lived in Buenos Aires for twenty years.",
        ),
        GraduationCardSpec(
            "Los niños {{c1::leyeron}} el cuento en voz alta. (leer)",
            "The children read the story out loud.",
        ),
        GraduationCardSpec("Nosotros {{c1::comimos}} en casa de mi tía. (comer)", "We ate at my aunt's house."),
        GraduationCardSpec("¿Por qué no {{c1::viniste}} a la fiesta? (venir)", "Why didn't you come to the party?"),
        GraduationCardSpec("Me {{c1::dieron}} una segunda oportunidad. (dar)", "They gave me a second chance."),
    ),
)
