package com.copiosa.domain.course.data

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

private val AR = setOf(VerbClass.AR)
private val ER_IR = setOf(VerbClass.ER, VerbClass.IR)
private val IMPERFECT = setOf(Tense.IMPERFECT)

internal fun spanishImperfect() = CourseDefinition(
    id = "es_imperfect",
    language = "es",
    title = "The imperfect",
    blurb = "The tense for how things were: habits, descriptions, and what was going on at the time.",
    parts = listOf(
        part("Two patterns, and a use for each form", from = "meaning"),
        part("The three exceptions", from = "irregulars"),
        part("Knowing when to use it", from = "usage"),
    ),
    lessons = listOf(

        // -- 1. meaning ----------------------------------------------------------------------
        LessonDefinition(
            id = "meaning",
            title = "What the imperfect says",
            tagline = "A tense for how things were, with two sounds that give it away.",
            estimatedMinutes = 9,
            scope = LessonScope(tenses = IMPERFECT, directions = RECOGNISE, regularOnly = true),
            segments = listOf(
                teach(
                    "How things were",
                    prose(
                        """
                        Use the imperfect to describe the past from the inside: what used to happen,
                        what something was like, what was going on. You are not saying when it began
                        or ended.

                        English has several ways to say this: *I used to play*, *I was playing*, *I
                        would play every Sunday*, and sometimes just *I played*. In Spanish they are
                        all **jugaba**.
                        """,
                    ),
                    examples(
                        ex("jugar", imp(ELLOS), "Los domingos **jugaban** en la plaza.", "On Sundays they used to play in the square."),
                        ex("vivir", imp(NOSOTROS), "Entonces **vivíamos** cerca del mar.", "We lived near the sea then."),
                        ex("hacer", imp(EL), "**Hacía** frío.", "It was cold."),
                    ),
                ),
                teach(
                    "Listen for -aba and -ía",
                    prose(
                        """
                        **-aba** marks -ar verbs: *hablaba, trabajábamos, jugaban*.

                        **-ía** marks -er and -ir verbs: *comía, vivíamos, tenían*.

                        After that comes the ending you know from the present: *-s* for *tú*, *-mos*
                        for *nosotros*, *-n* for *ellos*.
                        """,
                    ),
                    examples(
                        ex("trabajar", pres(YO), "Ahora **trabajo** en casa.", "Now I work at home."),
                        ex("trabajar", imp(YO), "Antes **trabajaba** en un banco.", "I used to work in a bank."),
                    ),
                ),
                reading(
                    means(
                        "Antes comíamos carne.", "We used to eat it", "We eat it now",
                        translation = "We used to eat meat.",
                        why = "-íamos is the imperfect. The present is *comemos*.",
                    ),
                    means(
                        "Hablan muy rápido.", "They do now", "They did then",
                        translation = "They speak very fast.",
                        why = "No -aba-, so it is the present.",
                    ),
                    means(
                        "Hablaban muy rápido.", "They did then", "They do now",
                        translation = "They spoke very fast.",
                        why = "-aban: the imperfect, they.",
                    ),
                    means(
                        "¿Vivías con tus padres?", "You, back then", "You, now", "They, back then",
                        translation = "Did you live with your parents?",
                        why = "-ías: the *-s* is *tú*.",
                    ),
                    means(
                        "Mi hermano estudiaba de noche.", "What he used to do", "What he does now",
                        translation = "My brother used to study at night.",
                        why = "-aba marks the imperfect.",
                    ),
                    means(
                        "Tenían un perro negro.", "They had one", "We had one", "They have one",
                        translation = "They had a black dog.",
                        why = "-ían: the *-n* is they.",
                    ),
                ),
                drill(
                    10,
                    emphasis = 0.1,
                    scope = LessonScope(
                        tenses = setOf(Tense.PRESENT, Tense.IMPERFECT),
                        directions = RECOGNISE,
                        regularOnly = true,
                    ),
                ),
            ),
        ),

        // -- 2. -ar singular ---------------------------------------------------------------------
        LessonDefinition(
            id = "ar_singular",
            title = "-ar verbs: I, you, he, she",
            tagline = "Three forms, and the imperfect's first job: what used to happen.",
            estimatedMinutes = 12,
            scope = LessonScope(tenses = IMPERFECT, verbClasses = AR, persons = SINGULAR),
            segments = listOf(
                teach(
                    "-aba, -abas, -aba",
                    prose(
                        """
                        **yo** -> **-aba** · *hablaba*

                        **tú** -> **-abas** · *hablabas*

                        **él / ella / usted** -> **-aba** · *hablaba*

                        *Yo* and *él* are the same word. When it is not clear who you mean, say the
                        pronoun: *yo trabajaba y ella estudiaba*.
                        """,
                    ),
                    table(Tense.IMPERFECT, "hablar", "trabajar", persons = SINGULAR),
                    examples(
                        ex("trabajar", imp(EL), "Mi padre **trabajaba** los sábados.", "My father used to work on Saturdays."),
                        ex("trabajar", imp(YO), "Yo **trabajaba** los sábados.", "I used to work on Saturdays."),
                    ),
                ),
                drill(12, emphasis = 0.1),
                teach(
                    "What used to happen",
                    prose(
                        """
                        The imperfect is the tense for habits in the past. Words that go with it say
                        that something was repeated: *siempre* (always), *todos los días* (every day),
                        *antes* (before, in the old days), *de niño* (as a child), *los lunes* (on
                        Mondays).

                        You are not counting the times. *De niño jugaba al fútbol* says it was normal
                        for you to play.
                        """,
                    ),
                    examples(
                        ex("jugar", imp(TU), "¿**Jugabas** al fútbol de niño?", "Did you play football as a child?"),
                        ex("esperar", imp(EL), "**Esperaba** el autobús en esa esquina todos los días.", "She used to wait for the bus on that corner every day."),
                    ),
                ),
                write(
                    w("Antes yo ___ mucho café.", "tomar", imp(YO), "I used to drink a lot of coffee."),
                    w("Mi abuela ___ pan todos los domingos.", "preparar", imp(EL), "My grandmother used to make bread every Sunday."),
                    w("Tú siempre ___ tarde a clase.", "llegar", imp(TU), "You always used to arrive late to class."),
                    w("De niña ___ con ser astronauta. (yo)", "soñar", imp(YO), "As a girl I used to dream of being an astronaut.", "*De niña* sets the habit. *Soñar* drops -ar and adds **-aba**.", form = "soñaba"),
                    w("El profesor nos ___ con un silbato.", "llamar", imp(EL), "The teacher used to call us with a whistle."),
                    w("¿Qué ___ en la radio cuando eras joven?", "escuchar", imp(TU), "What did you listen to on the radio when you were young?"),
                    w("Mi vecino ___ el piano por las noches.", "tocar", imp(EL), "My neighbour used to play the piano at night."),
                    w("Los lunes yo ___ más tarde del trabajo.", "regresar", imp(YO), "On Mondays I used to come back later from work."),
                ),
                extra(
                    6,
                    """
                    Regular -ar verbs in the imperfect, singular persons, about past habits (antes, siempre,
                    de niño, todos los días). Options: the imperfect and the present of the same verb and
                    person.
                    """,
                ),
            ),
        ),

        // -- 3. -ar plural + whole paradigm ---------------------------------------------------------
        LessonDefinition(
            id = "ar_plural",
            title = "-ar verbs: we and they",
            tagline = "The other forms, and a second job: what was going on.",
            estimatedMinutes = 14,
            scope = LessonScope(tenses = IMPERFECT, verbClasses = AR),
            segments = listOf(
                teach(
                    "-ábamos and -aban",
                    prose(
                        """
                        **nosotros** -> **-ábamos** · *hablábamos*

                        **ellos / ellas / ustedes** -> **-aban** · *hablaban*

                        *Hablábamos* needs its accent, because the voice falls three syllables from
                        the end: ha-BLÁ-ba-mos. It is the only -ar form of this tense that has one.
                        """,
                    ),
                    table(Tense.IMPERFECT, "hablar", "jugar"),
                    examples(
                        ex("caminar", imp(NOSOTROS), "**Caminábamos** hasta el río cada mañana.", "We used to walk to the river every morning."),
                        ex("jugar", imp(ELLOS), "Los niños **jugaban** en la calle.", "The children used to play in the street."),
                    ),
                ),
                drill(8, emphasis = 0.1, scope = LessonScope(tenses = IMPERFECT, verbClasses = AR, persons = PLURAL)),
                teach(
                    "What was going on",
                    prose(
                        """
                        The imperfect also shows an action in the middle, already under way: *a las
                        ocho cenábamos*, at eight we were having dinner. You started before eight and
                        finished after it.

                        *Mientras* (while) often joins two of these: *mientras yo cocinaba, ellos
                        hablaban*.

                        All six endings: **-aba · -abas · -aba · -ábamos · -abais · -aban**
                        """,
                    ),
                    examples(
                        ex(
                            "preparar", imp(YO),
                            "Mientras yo **preparaba** la cena, los niños hablaban.",
                            "While I was making dinner, the children were talking.",
                        ),
                        ex("esperar", imp(NOSOTROS), "A las seis todavía **esperábamos**.", "At six we were still waiting."),
                    ),
                ),
                write(
                    w("A esa hora mis padres ___.", "cenar", imp(ELLOS), "My parents were having dinner at that time."),
                    w("Mientras tú trabajabas, nosotros ___.", "descansar", imp(NOSOTROS), "While you were working, we were resting."),
                    w("Los pájaros ___ en el jardín.", "cantar", imp(ELLOS), "The birds were singing in the garden.", "*Cantar* drops -ar and adds **-aban**.", form = "cantaban"),
                    w("Mis hermanos y yo ___ en la misma habitación.", "estudiar", imp(NOSOTROS), "My brothers and I used to study in the same room.", "*Mis hermanos y yo* is we: **-ábamos**, with its accent.", form = "estudiábamos"),
                    w("Mientras ella hablaba, yo ___ por la ventana.", "mirar", imp(YO), "While she was talking, I was looking out of the window."),
                    w("Todos los veranos ___ la casa de la abuela. (nosotros)", "arreglar", imp(NOSOTROS), "Every summer we used to do up Grandma's house."),
                    w("Los clientes ___ en la puerta desde las ocho.", "esperar", imp(ELLOS), "The customers had been waiting at the door since eight.", "Still waiting at that point, so imperfect. English says *had been waiting*."),
                    w("Los viernes nosotros ___ hasta muy tarde.", "trabajar", imp(NOSOTROS), "On Fridays we used to work until very late."),
                ),
                drill(6, emphasis = 0.1),
                extra(
                    6,
                    """
                    Regular -ar verbs in the imperfect, any person: habits, and actions under way with
                    mientras or a clock time. Options: two different persons of the imperfect of the same
                    verb. The sentence must make clear who acted.
                    """,
                ),
            ),
        ),

        // -- 4. -er/-ir singular -------------------------------------------------------------------
        LessonDefinition(
            id = "er_ir_singular",
            title = "-er and -ir verbs: I, you, he, she",
            tagline = "The -ía endings, used for age, feelings and what you wanted or knew.",
            estimatedMinutes = 12,
            scope = LessonScope(tenses = IMPERFECT, verbClasses = ER_IR, regularOnly = true, persons = SINGULAR),
            segments = listOf(
                teach(
                    "-ía, -ías, -ía",
                    prose(
                        """
                        **yo** -> **-ía** · *comía*, *vivía*

                        **tú** -> **-ías** · *comías*, *vivías*

                        **él / ella / usted** -> **-ía** · *comía*, *vivía*

                        The *í* has an accent in every form. Once more, *yo* and *él* are the same.

                        Verbs with a stem of their own in the preterite are regular here: *tener* is
                        **tenía**, *hacer* is **hacía**, *decir* is **decía**, *poder* is
                        **podía**.
                        """,
                    ),
                    table(Tense.IMPERFECT, "comer", "tener", persons = SINGULAR),
                    examples(
                        ex("vivir", imp(TU), "¿Dónde **vivías** entonces?", "Where did you live then?"),
                        ex("decir", imp(EL), "Mi madre siempre **decía** eso.", "My mother always used to say that."),
                    ),
                ),
                drill(12, emphasis = 0.1),
                teach(
                    "States: age, feelings, knowing, wanting",
                    prose(
                        """
                        A state has no obvious start or finish, so in the past it is usually
                        imperfect: *tenía ocho años* (I was eight), *tenía hambre* (I was hungry),
                        *quería dormir* (I wanted to sleep), *no sabía nada* (I knew nothing).

                        English uses the simple past for these, *I knew*, *I wanted*, so they are easy
                        to get wrong.
                        """,
                    ),
                    examples(
                        ex("tener", imp(YO), "**Tenía** ocho años cuando nos mudamos.", "I was eight when we moved."),
                        ex("querer", imp(EL), "No **quería** hablar con nadie.", "He didn't want to talk to anyone."),
                    ),
                ),
                write(
                    w("En 2005 yo ___ quince años.", "tener", imp(YO), "In 2005 I was fifteen."),
                    w("Ella no ___ mi nombre.", "saber", imp(EL), "She didn't know my name."),
                    w("¿Por qué ___ tanto miedo?", "tener", imp(TU), "Why were you so frightened?", "Spanish has fear: *tener miedo*. *Tener* adds **-ías** for *tú*."),
                    w("Mi abuelo ___ el periódico después de comer.", "leer", imp(EL), "My grandfather used to read the newspaper after lunch."),
                    w("Yo ___ que la tienda estaba abierta.", "creer", imp(YO), "I thought the shop was open."),
                    w("De niño, él ___ con la luz encendida.", "dormir", imp(EL), "As a child, he used to sleep with the light on."),
                    w("Tú siempre ___ lo mismo en ese bar.", "pedir", imp(TU), "You always used to order the same thing in that bar."),
                    w("Anoche yo no ___ ganas de salir.", "tener", imp(YO), "Last night I didn't feel like going out.", "A state, even with *anoche*: you are describing how you felt."),
                ),
                extra(
                    6,
                    """
                    Regular -er and -ir verbs in the imperfect, singular persons: age, feelings, knowing,
                    wanting, habits. Options: the imperfect and the present of the same verb and person.
                    """,
                ),
            ),
        ),

        // -- 5. -er/-ir plural ----------------------------------------------------------------------
        LessonDefinition(
            id = "er_ir_plural",
            title = "-er and -ir verbs: we and they",
            tagline = "The last regular forms, and the scene behind an event.",
            estimatedMinutes = 14,
            scope = LessonScope(tenses = IMPERFECT, verbClasses = ER_IR, regularOnly = true),
            segments = listOf(
                teach(
                    "-íamos and -ían",
                    prose(
                        """
                        **nosotros** -> **-íamos** · *comíamos*, *vivíamos*

                        **ellos / ellas / ustedes** -> **-ían** · *comían*, *vivían*

                        In the preterite *vivimos* could be past or present. Here there is no doubt:
                        *vivíamos* is only ever the past.
                        """,
                    ),
                    table(Tense.IMPERFECT, "comer", "vivir"),
                    examples(
                        ex("vivir", imp(NOSOTROS), "Antes **vivíamos** en un piso muy pequeño.", "We used to live in a very small flat."),
                        ex("salir", imp(ELLOS), "**Salían** juntos todos los viernes.", "They used to go out together every Friday."),
                    ),
                ),
                drill(
                    8,
                    emphasis = 0.1,
                    scope = LessonScope(
                        tenses = IMPERFECT, verbClasses = ER_IR, regularOnly = true, persons = PLURAL,
                    ),
                ),
                teach(
                    "The scene behind an event",
                    prose(
                        """
                        When something happens in a story, the imperfect says what was already there:
                        *comíamos cuando llegó Ana*, we were eating when Ana arrived. Her arrival is
                        the event, in the preterite. The meal is the scene.

                        All six endings: **-ía · -ías · -ía · -íamos · -íais · -ían**
                        """,
                    ),
                    examples(
                        ex("comer", imp(NOSOTROS), "**Comíamos** cuando llegó Ana.", "We were eating when Ana arrived."),
                        ex("dormir", imp(ELLOS), "Todos **dormían** cuando empezó el fuego.", "Everyone was asleep when the fire started."),
                    ),
                ),
                write(
                    w("Mis padres ___ en el salón cuando entré.", "discutir", imp(ELLOS), "My parents were arguing in the living room when I came in.", "The argument was already going on. *Discutir* adds **-ían**.", form = "discutían"),
                    w("Nosotros ___ la calle cuando empezó a llover.", "subir", imp(NOSOTROS), "We were going up the street when it started to rain."),
                    w("Los dos ___ el mismo sueño.", "tener", imp(ELLOS), "They both had the same dream."),
                    w("En aquella casa no ___ calefacción. (nosotros)", "tener", imp(NOSOTROS), "We had no heating in that house."),
                    w("Mis tíos ___ fruta en el mercado.", "vender", imp(ELLOS), "My aunt and uncle used to sell fruit at the market."),
                    w("Mientras vosotros dormíais, nosotros ___ las cartas.", "leer", imp(NOSOTROS), "While you were sleeping, we were reading the letters."),
                    w("Los niños ___ por el pasillo cuando se rompió la lámpara.", "correr", imp(ELLOS), "The children were running along the hall when the lamp broke."),
                    w("Mi hermana y yo nos ___ todas las semanas.", "escribir", imp(NOSOTROS), "My sister and I used to write to each other every week."),
                ),
                drill(6, emphasis = 0.1),
                extra(
                    6,
                    """
                    Regular -er and -ir verbs in the imperfect, any person: habits, states, and scenes with
                    cuando and an event. Blank the imperfect verb. Options: two different persons of the
                    imperfect of the same verb. The sentence must make clear who acted.
                    """,
                ),
            ),
        ),

        // -- 6. all regular -----------------------------------------------------------------------------
        LessonDefinition(
            id = "forms",
            title = "Both patterns together",
            tagline = "Pick -aba or -ía from the infinitive, then the person, in a description of a place.",
            estimatedMinutes = 14,
            scope = LessonScope(tenses = IMPERFECT, regularOnly = true),
            segments = listOf(
                teach(
                    "Two rows, six places",
                    prose(
                        """
                        **-ar**: -aba · -abas · -aba · -ábamos · -abais · -aban

                        **-er, -ir**: -ía · -ías · -ía · -íamos · -íais · -ían

                        Take care with two accents: *hablábamos*, and the *í* in every -er and -ir
                        form.
                        """,
                    ),
                    table(Tense.IMPERFECT, "hablar", "comer", "vivir"),
                ),
                drill(14, emphasis = 0.05),
                teach(
                    "When English says would",
                    prose(
                        """
                        English often uses *would* for a habit: *in the mornings she would open the window*. Spanish
                        uses the imperfect: *por la mañana abría la ventana*.

                        Check that you could say *used to* instead. In *I would open it if I could* you can't, and
                        that is a different tense, the conditional.
                        """,
                    ),
                    examples(
                        ex("abrir", imp(EL), "Cada mañana **abría** todas las ventanas.", "Every morning she would open all the windows."),
                        ex("comer", imp(NOSOTROS), "Los domingos **comíamos** en casa de mi tía.", "On Sundays we would have lunch at my aunt's."),
                    ),
                ),
                typedStory(
                    w("De niños, mi hermano y yo ___ los veranos en el pueblo.", "pasar", imp(NOSOTROS), "As children, my brother and I spent our summers in the village."),
                    w("La casa de los abuelos ___ un patio con un limonero.", "tener", imp(EL), "My grandparents' house had a courtyard with a lemon tree."),
                    w("Por la mañana la abuela ___ la ventana.", "abrir", imp(EL), "In the morning Grandma would open the window."),
                    w("Las vecinas ___ en la calle.", "hablar", imp(ELLOS), "The neighbours would be talking in the street."),
                    w("Nosotros ___ pan con aceite en la cocina.", "comer", imp(NOSOTROS), "We used to eat bread with oil in the kitchen."),
                    w("Después yo ___ hasta el río.", "correr", imp(YO), "Afterwards I would run to the river."),
                    w("Mi hermano siempre ___ detrás de mí.", "llegar", imp(EL), "My brother always got there behind me."),
                    w("Por la noche todos ___ con las puertas abiertas.", "dormir", imp(ELLOS), "At night everyone slept with their doors open."),
                ),
                extra(
                    8,
                    """
                    Regular verbs of all three classes in the imperfect, any person, describing life in the
                    past. Options: two or three persons of the imperfect of the same verb. Never offer yo
                    against él, because they are the same word.
                    """,
                ),
            ),
        ),

        // -- 7. the three irregulars ---------------------------------------------------------------------
        LessonDefinition(
            id = "irregulars",
            title = "Era, iba, veía",
            tagline = "The only three irregular verbs in this tense, and three of the most useful.",
            estimatedMinutes = 13,
            scope = LessonScope(tenses = IMPERFECT, verbs = setOf("ser", "ir", "ver")),
            segments = listOf(
                teach(
                    "Three verbs in the whole language",
                    prose(
                        """
                        **ser** -> *era, eras, era, éramos, erais, eran*

                        **ir** -> *iba, ibas, iba, íbamos, ibais, iban*

                        **ver** -> *veía, veías, veía, veíamos, veíais, veían*

                        *Ver* is almost regular: it only keeps its *e* before the *-ía* endings. The
                        other two you learn by heart, and you will hear them so often that it does not
                        take long.
                        """,
                    ),
                    table(Tense.IMPERFECT, "ser", "ir", "ver"),
                    examples(
                        ex("ser", imp(NOSOTROS), "**Éramos** cinco hermanos.", "There were five of us, brothers and sisters."),
                        ex("ir", imp(YO), "**Iba** al colegio en bicicleta.", "I used to go to school by bicycle."),
                        ex("ver", imp(ELLOS), "Se **veían** todos los días.", "They used to see each other every day."),
                    ),
                ),
                drill(12, emphasis = 0.9),
                teach(
                    "What you will use them for",
                    prose(
                        """
                        **Era** describes people and things and tells the time: *era alta* (she was
                        tall), *era tarde* (it was late), *eran las diez* (it was ten o'clock).

                        **Iba** is where you used to go, or were going when something happened: *iba al
                        trabajo cuando te vi*, I was on my way to work when I saw you. With **a** and a
                        verb it is what you were going to do: *iba a llamarte*, I was going to call you.

                        **Veía** is what you could see, or used to watch: *no veía nada*.
                        """,
                    ),
                    examples(
                        ex("ser", imp(ELLOS), "**Eran** las diez de la noche.", "It was ten at night."),
                        ex("ir", imp(YO), "**Iba** a llamarte ahora mismo.", "I was just going to call you."),
                        ex("ver", imp(EL), "Desde la casa se **veía** el mar.", "You could see the sea from the house."),
                    ),
                ),
                write(
                    w("Mi abuela ___ muy alta.", "ser", imp(EL), "My grandmother was very tall."),
                    w("Todos los sábados ___ al cine con mi padre. (yo)", "ir", imp(YO), "Every Saturday I used to go to the cinema with my father."),
                    w("De niños nosotros ___ dibujos animados los domingos.", "ver", imp(NOSOTROS), "As children we used to watch cartoons on Sundays."),
                    w("Ya ___ las tres cuando terminamos.", "ser", imp(ELLOS), "It was already three when we finished.", "The hour is plural from two onwards, so **eran**."),
                    w("Mis primos ___ a la playa en autobús.", "ir", imp(ELLOS), "My cousins used to go to the beach by bus."),
                    w("Sin gafas, ella no ___ la pizarra.", "ver", imp(EL), "Without glasses, she couldn't see the board."),
                    w("Tú y yo ___ buenos amigos.", "ser", imp(NOSOTROS), "You and I used to be good friends."),
                    w("¿Adónde ___ cuando te encontré?", "ir", imp(TU), "Where were you going when I met you?"),
                ),
                extra(
                    6,
                    """
                    Ser, ir and ver in the imperfect, any person. Options: two different persons of the
                    imperfect of the same verb. The sentence must make clear who is meant. Never offer yo
                    against él, because they are the same word.
                    """,
                ),
            ),
        ),

        // -- 8. usage -------------------------------------------------------------------------------------
        LessonDefinition(
            id = "usage",
            title = "When to use the imperfect",
            tagline = "Its four jobs side by side, and a question you can ask when you are unsure.",
            estimatedMinutes = 14,
            scope = LessonScope(tenses = IMPERFECT),
            segments = listOf(
                teach(
                    "Four jobs",
                    prose(
                        """
                        **Habits.** *De niño jugaba en la calle*, as a child I used to play in the
                        street.

                        **Descriptions.** *La casa era grande y tenía jardín*, the house was big and had
                        a garden.

                        **States, age and the time.** *Tenía ocho años, quería irme, eran las diez*.

                        **What was going on.** *Dormía cuando sonó el teléfono*, I was sleeping when the
                        phone rang.
                        """,
                    ),
                    examples(
                        ex("tener", imp(EL), "El hotel **tenía** una piscina enorme.", "The hotel had a huge swimming pool."),
                        ex("dormir", imp(YO), "**Dormía** cuando sonó el teléfono.", "I was sleeping when the phone rang."),
                    ),
                ),
                reading(
                    means(
                        "Los jueves cenábamos fuera.", "A habit", "One particular Thursday",
                        translation = "On Thursdays we used to eat out.",
                        why = "*Los jueves* with the imperfect: it was the usual thing.",
                    ),
                    means(
                        "La calle estaba vacía.", "A description", "Something that happened",
                        translation = "The street was empty.",
                        why = "It says what the street was like. Nothing happens yet.",
                    ),
                    means(
                        "Leía cuando se fue la luz.", "The reading was under way", "The reading began then",
                        translation = "I was reading when the lights went out.",
                        why = "The imperfect is the scene, and *se fue* is the event.",
                    ),
                    means(
                        "Iba a salir, pero llovía.", "A plan at the time", "A trip that took place",
                        translation = "I was going to go out, but it was raining.",
                        why = "*Iba a* + verb is what you were going to do. It does not say that you did.",
                    ),
                ),
                drill(8, emphasis = 0.4),
                teach(
                    "Try used to and was doing",
                    prose(
                        """
                        If the English could be *used to* or *was / were ...ing* without changing the
                        meaning, Spanish wants the imperfect. *We lived by the sea* could be *we used to
                        live by the sea*, so: *vivíamos junto al mar*.

                        It does not help with states, because nobody says *I was knowing*. For those,
                        ask whether you are describing how things were.
                        """,
                    ),
                ),
                write(
                    w("El piso ___ dos habitaciones y mucha luz.", "tener", imp(EL), "The flat had two bedrooms and lots of light."),
                    w("Cada verano mis padres nos ___ a la montaña.", "llevar", imp(ELLOS), "Every summer my parents used to take us to the mountains."),
                    w("Cuando llegué, todos ya ___.", "comer", imp(ELLOS), "When I arrived, everyone was already eating."),
                    w("Aquel día ___ mi cumpleaños y nadie lo sabía.", "ser", imp(EL), "It was my birthday that day and nobody knew."),
                    w("Mi hermano ___ ganas de llorar.", "tener", imp(EL), "My brother felt like crying."),
                    w("Antes la gente ___ más cartas.", "escribir", imp(EL), "People used to write more letters.", "*La gente* is singular in Spanish: **escribía**."),
                    w("Mientras nosotros ___, el perro nos miraba.", "cenar", imp(NOSOTROS), "While we were having dinner, the dog was watching us."),
                    w("En esa época yo no ___ a nadie en Madrid.", "conocer", imp(YO), "At that time I didn't know anyone in Madrid."),
                ),
                drill(6, emphasis = 0.6),
                extra(
                    8,
                    """
                    The imperfect in its four uses: habits, descriptions, states with age and time, and
                    actions under way. Options: the imperfect and the present of the same verb and person.
                    """,
                ),
            ),
        ),

        // -- 9. consolidation ------------------------------------------------------------------------------
        LessonDefinition(
            id = "consolidation",
            title = "The whole imperfect",
            tagline = "All the forms and all four uses, ending with a photograph to describe.",
            estimatedMinutes = 15,
            scope = LessonScope(tenses = IMPERFECT),
            segments = listOf(
                teach(
                    "What you have",
                    prose(
                        """
                        Two rows of endings, three irregular verbs and four uses. That is the whole
                        tense.

                        The next course puts it beside the preterite, where the work is choosing
                        between them. For now every verb you write is imperfect.
                        """,
                    ),
                    table(Tense.IMPERFECT, "hablar", "comer", "ser", "ir"),
                ),
                drill(12, emphasis = 0.5),
                teach(
                    "Describing a picture",
                    prose(
                        """
                        A photograph has no beginning or end, so nearly everything you say about an old one is
                        imperfect: how old people were, what they were wearing, where they were, what they were doing.

                        *Llevar* is the verb for clothes: *llevaba un sombrero*, he was wearing a hat.
                        """,
                    ),
                    examples(
                        ex("llevar", imp(EL), "Mi abuelo **llevaba** un sombrero gris.", "My grandfather was wearing a grey hat."),
                        ex("estar", imp(ELLOS), "Todos **estaban** delante de la casa.", "They were all in front of the house."),
                    ),
                ),
                typedStory(
                    w("En la foto, mi madre ___ veinte años.", "tener", imp(EL), "In the photo, my mother was twenty."),
                    w("Todavía ___ verano, pero hacía viento.", "ser", imp(EL), "It was still summer, but it was windy."),
                    w("Ella y sus amigas ___ en una terraza junto al puerto.", "estar", imp(ELLOS), "She and her friends were on a terrace by the harbour."),
                    w("Mi madre ___ un vestido blanco.", "llevar", imp(EL), "My mother was wearing a white dress."),
                    w("Las otras se ___ de algo que no aparece en la foto.", "reír", imp(ELLOS), "The others were laughing at something that isn't in the photo."),
                    w("Detrás se ___ los barcos.", "ver", imp(ELLOS), "Behind them you could see the boats."),
                    w("En esa época ellas ___ en una fábrica de zapatos.", "trabajar", imp(ELLOS), "At that time they worked in a shoe factory."),
                    w("Los domingos ___ a bailar.", "ir", imp(ELLOS), "On Sundays they used to go dancing."),
                    w("Mi madre todavía no ___ a mi padre.", "conocer", imp(EL), "My mother didn't know my father yet."),
                ),
                extra(
                    8,
                    """
                    The whole imperfect, any verb and person, including ser, ir and ver. Options: two or three
                    persons of the imperfect of the same verb. Never offer yo against él, because they are
                    the same word.
                    """,
                ),
            ),
        ),
    ),
    graduationCards = listOf(
        GraduationCardSpec(
            "De niño {{c1::jugaba}} en la calle con mis primos. (jugar)",
            "As a child I used to play in the street with my cousins.",
        ),
        GraduationCardSpec(
            "La casa {{c1::era}} grande y {{c2::tenía}} un jardín enorme. (ser, tener)",
            "The house was big and had a huge garden.",
        ),
        GraduationCardSpec(
            "{{c1::Eran}} las diez de la noche cuando llegó. (ser)",
            "It was ten at night when he arrived.",
        ),
        GraduationCardSpec("Todos los veranos {{c1::íbamos}} a la costa. (ir)", "Every summer we went to the coast."),
        GraduationCardSpec(
            "Mientras {{c1::dormía}}, sonó el teléfono. (dormir)",
            "While I was sleeping, the phone rang.",
        ),
        GraduationCardSpec(
            "Antes la gente {{c1::escribía}} cartas a mano. (escribir)",
            "People used to write letters by hand.",
        ),
        GraduationCardSpec(
            "Nos {{c1::veíamos}} todos los días después de clase. (ver)",
            "We used to see each other every day after class.",
        ),
        GraduationCardSpec(
            "{{c1::Caminábamos}} por el parque cada mañana. (caminar)",
            "We would walk through the park every morning.",
        ),
    ),
)
