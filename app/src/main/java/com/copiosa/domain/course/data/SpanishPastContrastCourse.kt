package com.copiosa.domain.course.data

import com.copiosa.domain.conjugation.Person.EL
import com.copiosa.domain.conjugation.Person.ELLOS
import com.copiosa.domain.conjugation.Person.NOSOTROS
import com.copiosa.domain.conjugation.Person.TU
import com.copiosa.domain.conjugation.Person.YO
import com.copiosa.domain.conjugation.Tense
import com.copiosa.domain.course.CourseDefinition
import com.copiosa.domain.course.GraduationCardSpec
import com.copiosa.domain.course.LessonDefinition
import com.copiosa.domain.course.LessonScope

/**
 * The scope every lesson here shares. Both tenses are in it, and the contrast bucket marks these
 * lessons as training a choice, so they warm up and check up on sentences. A conjugation card always
 * names its tense, which would give the answer away.
 */
private val CHOICE = LessonScope(
    tenses = setOf(Tense.PRETERITE, Tense.IMPERFECT),
    contrastCategory = "preterite_imperfect",
)

private const val PAIR_RULES = """
    One blank per sentence. Exactly two options: the preterite and then the imperfect of the same verb and
    person. Something in the sentence must settle the choice, so that a native speaker would reject the
    other option. Make each tense correct about half the time.
"""

internal fun spanishPastContrast() = CourseDefinition(
    id = "es_past_contrast",
    language = "es",
    title = "Preterite vs imperfect",
    blurb = "You know both tenses. This course is about choosing: what happened, and how things were.",
    prerequisites = listOf("es_preterite", "es_imperfect"),
    parts = listOf(
        part("How the choice works", from = "aspect"),
        part("Where it gets harder", from = "counted"),
        part("Telling a story", from = "narration"),
    ),
    lessons = listOf(

        // -- 1. aspect -----------------------------------------------------------------------
        LessonDefinition(
            id = "aspect",
            title = "Event or scene",
            tagline = "The same rain can be something that happened or the weather behind it.",
            estimatedMinutes = 14,
            scope = CHOICE,
            segments = listOf(
                teach(
                    "Two ways to look at the past",
                    prose(
                        """
                        The **preterite** shows an event whole, with its beginning and end. The
                        **imperfect** puts you inside it, with no edges in sight.

                        *Ayer llovió* reports what happened yesterday: it rained, and that is that.
                        *Llovía cuando salí* puts you in the street with the rain falling, waiting to
                        hear what happened next.

                        It may be the same rain. You choose according to what you want your listener
                        to see.
                        """,
                    ),
                    examples(
                        ex("leer", pret(YO), "Anoche **leí** tu informe.", "Last night I read your report.", note = "All of it. Done."),
                        ex(
                            "leer", imp(YO),
                            "**Leía** tu informe cuando llamaste.",
                            "I was reading your report when you called.",
                            note = "You were in the middle of it.",
                        ),
                    ),
                ),
                reading(
                    means(
                        "Cuando llegué, Ana salía.", "We met at the door", "She left once I was there",
                        translation = "When I arrived, Ana was leaving.",
                        why = "*Salía*: she was already on her way out.",
                    ),
                    means(
                        "Cuando llegué, Ana salió.", "She left once I was there", "We met at the door",
                        translation = "When I arrived, Ana left.",
                        why = "Two preterites are two events, one after the other.",
                    ),
                    means(
                        "Cruzaba la calle cuando la vi.", "She was halfway across", "She had reached the other side",
                        translation = "She was crossing the street when I saw her.",
                        why = "The imperfect stops in the middle. It does not say that she got across.",
                    ),
                    means(
                        "Cruzó la calle y me saludó.", "She reached the other side", "She was halfway across",
                        translation = "She crossed the street and said hello to me.",
                        why = "The preterite covers the crossing from start to finish.",
                    ),
                ),
                teach(
                    "In a story",
                    prose(
                        """
                        The imperfect describes: the place, the weather, how people felt, what was
                        going on. The preterite moves the story forward.

                        If you can ask *and then what happened?*, you want the preterite. If the
                        question is *what was it like?*, you want the imperfect.
                        """,
                    ),
                    examples(
                        ex("ser", imp(EL), "**Era** una noche oscura.", "It was a dark night.", note = "What was it like?"),
                        ex("llamar", pret(EL), "Alguien **llamó** a la puerta.", "Someone knocked at the door.", note = "Then what happened?"),
                    ),
                ),
                pick(
                    which("La casa ___ muy vieja y olía a humedad.", "ser", imp(EL), "The house was very old and smelled of damp.", "A description of the house."),
                    which("De repente ___ un ruido en el piso de arriba. (yo)", "oír", pret(YO), "Suddenly I heard a noise upstairs.", "*De repente* brings in an event."),
                    which("El niño ___ miedo y no quería entrar.", "tener", imp(EL), "The boy was frightened and didn't want to go in.", "How he felt at the time, like *quería*."),
                    which("Entonces ella ___ la puerta con una llave.", "abrir", pret(EL), "Then she opened the door with a key.", "The next step in the story."),
                    which("El tren ___ a las ocho en punto y subimos.", "llegar", pret(EL), "The train arrived at eight on the dot and we got on.", "An event, followed by another: *subimos*."),
                    which("No había nadie y las calles ___ vacías.", "estar", imp(ELLOS), "There was nobody around and the streets were empty.", "What it was like."),
                    which("Ayer ___ un accidente en mi calle. (yo)", "ver", pret(YO), "Yesterday I saw an accident in my street.", "One finished event."),
                    which("El museo ___ un jardín precioso en la parte de atrás.", "tener", imp(EL), "The museum had a lovely garden at the back.", "What the place was like."),
                    which("Al final nosotros ___ un taxi.", "tomar", pret(NOSOTROS), "In the end we took a taxi.", "*Al final* brings in what you did."),
                    which("Ella ___ un abrigo rojo aquella tarde.", "llevar", imp(EL), "She was wearing a red coat that afternoon.", "Clothes are part of the picture. *Llevó* would be she took it somewhere."),
                ),
                write(
                    choose("Afuera ___ viento y los árboles se movían.", "hacer", imp(EL), "Outside it was windy and the trees were moving.", "The scene, alongside *se movían*."),
                    choose("Yo ___ hambre, así que comí una manzana.", "tener", imp(YO), "I was hungry, so I ate an apple.", "The hunger was there. Eating is what you did about it."),
                    choose("Había mucha gente en la plaza. Entonces alguien ___.", "gritar", pret(EL), "There were a lot of people in the square. Then someone shouted.", "First the scene, then the event.", form = "gritó"),
                    choose("Mi primer coche ___ azul.", "ser", imp(EL), "My first car was blue.", "What it was like."),
                    choose("El jueves mi jefa me ___ un aumento.", "dar", pret(EL), "On Thursday my boss gave me a pay rise.", "Something that happened."),
                    choose("Marta ___ el vaso al suelo y se rompió.", "tirar", pret(EL), "Marta knocked the glass onto the floor and it broke.", "One event led to the other."),
                ),
                extra(8, PAIR_RULES + "Scenes and events: weather, places, feelings, and things that happen."),
            ),
        ),

        // -- 2. interrupted --------------------------------------------------------------------
        LessonDefinition(
            id = "interrupted",
            title = "I was doing, when it happened",
            tagline = "One action was under way and another cut in, each with its own tense.",
            estimatedMinutes = 14,
            scope = CHOICE,
            segments = listOf(
                teach(
                    "Was doing, did",
                    prose(
                        """
                        *Dormía cuando sonó el teléfono*. The sleeping was going on, so it is
                        imperfect. The phone cut in, so it is preterite.

                        English marks this too: *I **was sleeping** when the phone **rang***. When
                        English has *was* or *were* with *-ing*, Spanish has the imperfect.

                        The order can change. *Sonó el teléfono mientras dormía* says the same thing.
                        """,
                    ),
                    examples(
                        ex("ver", imp(NOSOTROS), "**Veíamos** la tele cuando se fue la luz.", "We were watching TV when the lights went out."),
                        ex("entrar", pret(EL), "Todos hablaban cuando **entró** el profesor.", "Everyone was talking when the teacher came in."),
                    ),
                ),
                pick(
                    which("Yo cocinaba cuando ___ el timbre.", "sonar", pret(EL), "I was cooking when the doorbell rang.", "The bell cut in."),
                    which("Mis padres ___ cuando llegué a casa.", "dormir", imp(ELLOS), "My parents were asleep when I got home.", "They were already asleep."),
                    which("Caminábamos por el parque cuando ___ a llover.", "empezar", pret(EL), "We were walking in the park when it started to rain.", "The start of the rain is the event."),
                    which("El ladrón ___ por la ventana mientras todos dormían.", "entrar", pret(EL), "The thief got in through the window while everyone was asleep.", "He got in once. The sleeping is the scene."),
                    which("¿Qué ___ cuando te llamé?", "hacer", imp(TU), "What were you doing when I called you?", "*Were you doing*: under way at that moment."),
                    which("Ella ___ el periódico cuando oyó la noticia.", "leer", imp(EL), "She was reading the newspaper when she heard the news.", "In the middle of it when the news came."),
                ),
                teach(
                    "Two scenes, or two events",
                    prose(
                        """
                        Two things that went on side by side are both imperfect, usually with
                        *mientras*: *mientras yo cocinaba, él ponía la mesa*.

                        Two things that happened one after the other are both preterite, even with
                        *cuando*: *cuando terminó la película, nos fuimos*, when the film ended, we
                        left.
                        """,
                    ),
                    examples(
                        ex("poner", imp(EL), "Mientras yo cocinaba, él **ponía** la mesa.", "While I was cooking, he was setting the table."),
                        ex("terminar", pret(EL), "Cuando **terminó** la película, nos fuimos.", "When the film ended, we left."),
                    ),
                ),
                write(
                    choose("Mientras yo estudiaba, mi hermano ___ la guitarra.", "tocar", imp(EL), "While I was studying, my brother was playing the guitar.", "Two things side by side, so both are imperfect."),
                    choose("Cuando ___ el semáforo en verde, todos cruzamos.", "ver", pret(NOSOTROS), "When we saw the green light, we all crossed.", "First one event, then the other."),
                    choose("Ellos ___ cuando se cayó el cuadro.", "cenar", imp(ELLOS), "They were having dinner when the picture fell.", "The dinner was under way."),
                    choose("Conducía demasiado rápido y la policía lo ___.", "detener", pret(EL), "He was driving too fast and the police stopped him.", "The stop is the event. *Detener* follows *tener*: **detuvo**."),
                    choose("Yo ___ a salir cuando me llamaste.", "ir", imp(YO), "I was about to go out when you called me.", "*Iba a* + verb: a plan that the call interrupted."),
                    choose("Nadie hablaba. Entonces Luis ___ a reír.", "empezar", pret(EL), "Nobody was speaking. Then Luis began to laugh.", "*Entonces* brings in what happened next."),
                    choose("Los niños ___ en el jardín mientras los mayores hablaban.", "jugar", imp(ELLOS), "The children were playing in the garden while the grown-ups talked.", "*Mientras* joins two scenes."),
                    choose("Cuando la fiesta terminó, nosotros ___ a casa en taxi.", "volver", pret(NOSOTROS), "When the party ended, we went home by taxi.", "One event and then the next."),
                ),
                pick(
                    which("Mientras ella hablaba, él ___ por la ventana.", "mirar", imp(EL), "While she was talking, he was looking out of the window.", "Two scenes side by side."),
                    which("Cuando apagué la luz, el bebé ___ a llorar.", "comenzar", pret(EL), "When I turned off the light, the baby started to cry.", "The crying starts because of the light: a second event."),
                    which("Bajaba las escaleras y se ___.", "caer", pret(EL), "He was going down the stairs and he fell.", "The fall is the event."),
                    which("Nos conocimos cuando los dos ___ en París.", "vivir", imp(ELLOS), "We met when we were both living in Paris.", "Living there is the scene in which they met."),
                    which("Todavía ___ de noche cuando salimos.", "ser", imp(EL), "It was still dark when we left.", "*Todavía* says that the night was still going on."),
                    which("Al oír la explosión, todos ___ hacia la salida.", "correr", pret(ELLOS), "On hearing the explosion, everyone ran to the exit.", "What they did in response."),
                ),
                extra(8, PAIR_RULES + "One action under way and another that interrupts it, or two under way at once with mientras."),
            ),
        ),

        // -- 3. triggers ----------------------------------------------------------------------------
        LessonDefinition(
            id = "triggers",
            title = "Words that help, and when they mislead",
            tagline = "Ayer and siempre are good clues, and here is what to do when they are wrong.",
            estimatedMinutes = 14,
            scope = CHOICE,
            segments = listOf(
                teach(
                    "The usual partners",
                    prose(
                        """
                        **Usually preterite**: *ayer, anoche, el lunes, el año pasado, de repente,
                        entonces, por fin, una vez*.

                        **Usually imperfect**: *siempre, todos los días, los lunes, cada verano, antes,
                        de niño, mientras, a menudo*.

                        One letter can matter. *El lunes* is one Monday, and *los lunes* is every
                        Monday.
                        """,
                    ),
                    examples(
                        ex("ir", pret(NOSOTROS), "El lunes **fuimos** al mercado.", "On Monday we went to the market."),
                        ex("ir", imp(NOSOTROS), "Los lunes **íbamos** al mercado.", "On Mondays we used to go to the market."),
                    ),
                ),
                pick(
                    which("Los domingos mi abuelo nos ___ al zoo.", "llevar", imp(EL), "On Sundays my grandfather used to take us to the zoo.", "*Los domingos*: every Sunday."),
                    which("El domingo mi abuelo nos ___ al zoo.", "llevar", pret(EL), "On Sunday my grandfather took us to the zoo.", "*El domingo*: that one Sunday."),
                    which("Antes yo ___ mucho más que ahora.", "correr", imp(YO), "I used to run much more than I do now.", "*Antes* against *ahora*: a habit that changed."),
                    which("Por fin ella ___ trabajo en marzo.", "encontrar", pret(EL), "At last she found a job in March.", "*Por fin* marks the moment."),
                    which("De niña, Carla ___ las flores.", "odiar", imp(EL), "As a girl, Carla hated flowers.", "A state that belongs to a period."),
                    which("Una vez mi perro se ___ mis zapatos.", "comer", pret(EL), "My dog once ate my shoes.", "*Una vez*: one occasion."),
                ),
                teach(
                    "When the word misleads you",
                    prose(
                        """
                        The time word is a hint. Your view of the event decides.

                        *Siempre vivió en Madrid* is preterite, because you are looking back over a
                        whole life that is finished. *Siempre llegaba tarde* is imperfect, because it
                        is a habit you remember.

                        *Ayer hacía frío* is imperfect, because the cold is only the setting. *Ayer
                        hizo frío* also exists: there you are reporting the day's weather as a fact.
                        """,
                    ),
                    examples(
                        ex("vivir", pret(EL), "Siempre **vivió** en Madrid, hasta su muerte.", "She lived in Madrid all her life, until she died."),
                        ex("estar", imp(YO), "Ayer **estaba** cansado y no salí.", "Yesterday I was tired and I didn't go out."),
                    ),
                ),
                write(
                    choose("Mi bisabuela siempre ___ en la misma casa, desde que nació hasta que murió.", "vivir", pret(EL), "My great-grandmother always lived in the same house, from birth to death.", "Both ends are stated, so the whole life is one finished thing."),
                    choose("De joven, mi bisabuela siempre ___ sombrero.", "llevar", imp(EL), "When she was young, my great-grandmother always wore a hat.", "A habit from a period of her life."),
                    choose("Anoche yo ___ tanto sueño que no pude leer.", "tener", imp(YO), "Last night I was so sleepy that I couldn't read.", "*Anoche* gives the time, but the sleepiness is how you were."),
                    choose("Los viernes nosotros ___ pizza.", "cenar", imp(NOSOTROS), "On Fridays we used to have pizza for dinner.", "Every Friday."),
                    choose("El viernes nosotros ___ pizza en casa de Leo.", "cenar", pret(NOSOTROS), "On Friday we had pizza at Leo's.", "One Friday, over."),
                    choose("Ayer, cuando salí de casa, ___ sol.", "hacer", imp(EL), "Yesterday, when I left the house, it was sunny.", "The weather at the moment you went out."),
                    choose("Un día, sin decir nada, él ___ su trabajo.", "dejar", pret(EL), "One day, without a word, he left his job.", "*Un día* leads into an event."),
                    choose("En aquellos años mucha gente ___ el pan en casa.", "hacer", imp(EL), "In those years many people made their bread at home.", "What was normal at the time."),
                ),
                pick(
                    which("Cada vez que la visitaba, ella me ___ un té.", "preparar", imp(EL), "Every time I visited her, she used to make me a tea.", "*Cada vez que*: it happened on every visit."),
                    which("En 1999 mis padres ___ esta casa.", "comprar", pret(ELLOS), "In 1999 my parents bought this house.", "One purchase, with a date."),
                    which("Siempre que llovía, mi padre nos ___ en coche al colegio.", "llevar", imp(EL), "Whenever it rained, my father used to take us to school by car.", "*Siempre que* is whenever: a habit."),
                    which("Mi abuelo siempre ___ en el mismo taller, hasta que se jubiló en 1990.", "trabajar", pret(EL), "My grandfather always worked in the same workshop, until he retired in 1990.", "*Siempre* looks like a habit, but the end is stated. It is a whole working life."),
                    which("Anoche la luna ___ llena cuando salimos al jardín.", "estar", imp(EL), "Last night the moon was full when we went out into the garden.", "*Anoche* gives the time. The moon is part of the scene."),
                    which("Al día siguiente nosotros ___ las maletas y nos marchamos.", "hacer", pret(NOSOTROS), "The next day we packed our bags and left.", "Two steps, one after the other."),
                ),
                extra(8, PAIR_RULES + "Include a time word in every sentence. In two of them the tense must go against the word's usual partner."),
            ),
        ),

        // -- 4. counted (new) -----------------------------------------------------------------------
        LessonDefinition(
            id = "counted",
            title = "Three times, two years, every day",
            tagline = "Counting an action or timing it closes it, however often or long it went on.",
            estimatedMinutes = 14,
            scope = CHOICE,
            segments = listOf(
                teach(
                    "If you can count it, it is over",
                    prose(
                        """
                        *Iba a Roma todos los años*: a habit, and nobody is counting. **Imperfect.**

                        *Fui a Roma tres veces*: three trips, a finished total. **Preterite.**

                        Repeating something does not make it imperfect. It is imperfect when the
                        number is left open.
                        """,
                    ),
                    examples(
                        ex("llamar", pret(EL), "Me **llamó** cinco veces ayer.", "He called me five times yesterday."),
                        ex("llamar", imp(EL), "Me **llamaba** todas las noches.", "He used to call me every night."),
                    ),
                ),
                pick(
                    which("El año pasado yo ___ al dentista cuatro veces.", "ir", pret(YO), "Last year I went to the dentist four times.", "Four visits: a total."),
                    which("De niño, yo ___ al dentista cada seis meses.", "ir", imp(YO), "As a child I used to go to the dentist every six months.", "How often, with no total."),
                    which("Mi madre ___ esa novela dos veces.", "leer", pret(EL), "My mother read that novel twice.", "Twice: a total."),
                    which("Cada noche mi madre nos ___ un cuento.", "leer", imp(EL), "Every night my mother used to read us a story.", "*Cada noche*: the usual thing."),
                    which("El teléfono ___ tres veces y luego nada.", "sonar", pret(EL), "The phone rang three times and then nothing.", "Counted, and over."),
                    which("A menudo nosotros ___ por el puerto.", "caminar", imp(NOSOTROS), "We often used to walk around the harbour.", "*A menudo* does not count."),
                ),
                teach(
                    "How long",
                    prose(
                        """
                        A stated length closes an action too. *Viví allí diez años*, I lived there for
                        ten years. *Esperamos dos horas*, we waited for two hours. *Toda la noche* and
                        *durante la guerra* work the same way.

                        Without a length, you are back inside it: *vivía allí cuando empezó la guerra*.
                        """,
                    ),
                    examples(
                        ex("trabajar", pret(YO), "**Trabajé** allí cinco años.", "I worked there for five years."),
                        ex("trabajar", imp(YO), "**Trabajaba** allí cuando te conocí.", "I was working there when I met you."),
                    ),
                ),
                write(
                    choose("Mis abuelos ___ casados sesenta años.", "estar", pret(ELLOS), "My grandparents were married for sixty years.", "Sixty years is the full length: **estuvieron**."),
                    choose("Yo ___ en ese café cuando me ofrecieron otro empleo.", "trabajar", imp(YO), "I was working in that café when I was offered another job.", "The scene at the time of the offer."),
                    choose("La reunión de ayer ___ tres horas.", "durar", pret(EL), "Yesterday's meeting lasted three hours.", "Three hours, start to finish.", form = "duró"),
                    choose("Todas las mañanas él ___ el mismo autobús.", "coger", imp(EL), "Every morning he used to catch the same bus.", "His routine."),
                    choose("Ayer nosotros ___ el autobús por dos minutos.", "perder", pret(NOSOTROS), "Yesterday we missed the bus by two minutes.", "One event."),
                    choose("La policía ___ al hombre durante dos semanas.", "buscar", pret(EL), "The police looked for the man for two weeks.", "*Durante dos semanas* closes it."),
                    choose("Los niños ___ mucho cuando eran pequeños.", "llorar", imp(ELLOS), "The children used to cry a lot when they were small.", "What they were like then."),
                    choose("En toda su vida, mi tío solo ___ dos países.", "conocer", pret(EL), "In his whole life, my uncle only got to know two countries.", "A total for a whole life."),
                ),
                pick(
                    which("Cuando yo era niña, nosotros ___ a esa playa todos los veranos.", "ir", imp(NOSOTROS), "When I was a girl, we used to go to that beach every summer.", "*Todos los veranos* gives no total."),
                    which("Ese verano nosotros ___ a la playa solo dos veces.", "ir", pret(NOSOTROS), "That summer we went to the beach only twice.", "*Dos veces*: a total."),
                    which("Shakespeare ___ casi cuarenta obras.", "escribir", pret(EL), "Shakespeare wrote almost forty plays.", "The total for a whole life."),
                    which("Cuando lo conocí, él ___ una novela sobre su abuelo.", "escribir", imp(EL), "When I met him, he was writing a novel about his grandfather.", "He was in the middle of it."),
                    which("Ayer te ___ toda la tarde en el café. (yo)", "esperar", pret(YO), "Yesterday I waited for you all afternoon at the café.", "*Toda la tarde* gives the full length."),
                    which("Mi hermana siempre me ___ a la salida del colegio.", "esperar", imp(EL), "My sister always used to wait for me outside school.", "What she did every day."),
                ),
                extra(8, PAIR_RULES + "Repeated actions with a count against open habits, and stated lengths of time against actions under way."),
            ),
        ),

        // -- 5. meaning changers ----------------------------------------------------------------------
        LessonDefinition(
            id = "meaning_changers",
            title = "Sabía and supe",
            tagline = "Five verbs that English translates with a different word in each tense.",
            estimatedMinutes = 15,
            scope = CHOICE.copy(verbs = setOf("saber", "conocer", "querer", "poder", "tener")),
            segments = listOf(
                teach(
                    "Knowing and finding out",
                    prose(
                        """
                        *Saber* and *conocer* name a state. In the imperfect you were in it. In the
                        preterite you see it begin, and English uses another verb for that.

                        **sabía** I knew · **supe** I found out

                        **conocía** I knew (a person, a place) · **conocí** I met, I got to know
                        """,
                    ),
                    examples(
                        ex("saber", pret(YO), "Lo **supe** ayer.", "I found out yesterday."),
                        ex("conocer", imp(YO), "Ya la **conocía**.", "I already knew her."),
                        ex("conocer", pret(YO), "La **conocí** en una boda.", "I met her at a wedding."),
                    ),
                ),
                pick(
                    which("Yo no ___ que tenías un hermano. ¡Qué sorpresa!", "saber", imp(YO), "I didn't know you had a brother. What a surprise!", "The state you were in until now."),
                    which("Ayer ___ que tienes un hermano. Me lo dijo Ana.", "saber", pret(YO), "Yesterday I found out that you have a brother. Ana told me.", "The moment you were told."),
                    which("Mis padres se ___ en un tren en 1985.", "conocer", pret(ELLOS), "My parents met on a train in 1985.", "Their first meeting."),
                    which("No hizo falta presentarnos: ya nos ___.", "conocer", imp(NOSOTROS), "There was no need to introduce us: we already knew each other.", "*Ya*: the acquaintance was there before."),
                    which("Nadie ___ dónde estaban las llaves.", "saber", imp(EL), "Nobody knew where the keys were.", "A state of not knowing."),
                    which("El verano pasado ___ a mi mejor amiga. (yo)", "conocer", pret(YO), "Last summer I met my best friend.", "The beginning of the friendship."),
                ),
                teach(
                    "Wanting, being able, having",
                    prose(
                        """
                        **quería** I wanted to · **quise** I tried to · **no quise** I refused

                        **podía** I could, I was able to · **pude** I managed to · **no pude** I tried
                        and couldn't

                        **tenía** I had · **tuve** I got (news, a child, an idea) · **tuve que** I had
                        to, and did

                        The imperfect leaves the result open. *Quería llamarte* does not say whether
                        you called. *No pude llamarte* says that you did not.
                        """,
                    ),
                    examples(
                        ex("querer", pret(EL), "**Quiso** abrir la puerta, pero no pudo.", "He tried to open the door, but couldn't."),
                        ex("poder", imp(EL), "Desde allí **podía** ver el mar.", "From there he could see the sea."),
                        ex("tener", pret(YO), "Entonces **tuve** una idea.", "Then I had an idea."),
                    ),
                ),
                write(
                    choose("La invité tres veces, pero no ___ venir.", "querer", pret(EL), "I invited her three times, but she refused to come.", "A refusal, three times over: **quiso**."),
                    choose("De niño yo ___ ser médico.", "querer", imp(YO), "As a child I wanted to be a doctor.", "A wish that lasted, with no attempt described."),
                    choose("Lo intentamos toda la noche, pero no ___ abrir la puerta.", "poder", pret(NOSOTROS), "We tried all night, but we couldn't open the door.", "They tried and failed: **pudimos**."),
                    choose("De joven, mi abuelo ___ nadar una hora sin descansar.", "poder", imp(EL), "When he was young, my grandfather could swim for an hour without resting.", "An ability he had."),
                    choose("Se rompió el coche y ella ___ que volver andando.", "tener", pret(EL), "The car broke down and she had to walk back.", "She had to, and she did: **tuvo que**."),
                    choose("Mi hermana ___ una niña el martes.", "tener", pret(EL), "My sister had a baby girl on Tuesday.", "An event: the birth."),
                    choose("Cuando la conocí, ella ya ___ dos hijos.", "tener", imp(EL), "When I met her, she already had two children.", "How things were at the time."),
                    choose("Ellos ___ la noticia por la radio.", "saber", pret(ELLOS), "They found out the news from the radio.", "The moment it reached them."),
                ),
                pick(
                    which("Perdí el último tren y ___ que dormir en la estación.", "tener", pret(YO), "I missed the last train and had to sleep at the station.", "I had to, and I did."),
                    which("Cuando era pequeño, Dani no ___ dormir sin su oso.", "poder", imp(EL), "When he was small, Dani couldn't sleep without his bear.", "How it was every night."),
                    which("Después de tres intentos, ellos ___ abrir la caja.", "poder", pret(ELLOS), "After three attempts, they managed to open the box.", "*Managed to*: they succeeded."),
                    which("Todos ___ al panadero, así que nadie le pedía dinero.", "conocer", imp(ELLOS), "Everyone knew the baker, so nobody asked him for money.", "They already knew him."),
                    which("En aquel viaje nosotros ___ a una pareja de Chile.", "conocer", pret(NOSOTROS), "On that trip we met a couple from Chile.", "The first meeting."),
                    which("Mi hija siempre ___ el mismo cuento antes de dormir.", "querer", imp(EL), "My daughter always wanted the same story before going to sleep.", "What she was like every night."),
                ),
                extra(
                    8,
                    PAIR_RULES + """
                    Only saber, conocer, querer, poder and tener. The translation must use the English verb that
                    matches the tense: knew or found out, wanted or tried, could or managed.
                    """,
                ),
            ),
        ),

        // -- 6. narration --------------------------------------------------------------------------------
        LessonDefinition(
            id = "narration",
            title = "Two stories, choosing as you go",
            tagline = "Read a story line by line and decide which verbs paint and which ones act.",
            estimatedMinutes = 14,
            scope = CHOICE,
            segments = listOf(
                teach(
                    "How a story uses both",
                    prose(
                        """
                        A story often opens in the imperfect, to put you in the place. The first
                        preterite is the moment when something happens. From there the preterites carry
                        the plot, and the imperfect comes back whenever the story stops to look
                        around.

                        *Era medianoche y llovía. Yo dormía. De repente alguien llamó. Me levanté y
                        abrí. No había nadie.*
                        """,
                    ),
                ),
                pickStory(
                    which("Aquella mañana ___ mucho frío.", "hacer", imp(EL), "It was very cold that morning.", "The opening scene."),
                    which("En la estación no ___ casi nadie.", "haber", imp(EL), "There was hardly anyone at the station.", "Still describing the place."),
                    which("Una mujer mayor ___ un libro en un banco.", "leer", imp(EL), "An elderly woman was reading a book on a bench.", "She is part of the scene."),
                    which("De repente un perro pequeño ___ del tren.", "bajar", pret(EL), "Suddenly a small dog got off the train.", "The first event."),
                    which("El perro ___ solo y no llevaba collar.", "estar", imp(EL), "The dog was alone and had no collar.", "The story stops to look at the dog."),
                    which("La mujer ___ el libro y lo miró.", "cerrar", pret(EL), "The woman closed her book and looked at it.", "She acts, and *miró* follows."),
                    which("El perro se ___ a su lado.", "sentar", pret(EL), "The dog sat down beside her.", "The next step."),
                    which("Ella le ___ la mitad de su bocadillo.", "dar", pret(EL), "She gave it half of her sandwich.", "Another step."),
                    which("El perro ___ mucha hambre.", "tener", imp(EL), "The dog was very hungry.", "A state that explains what you see."),
                    which("Cuando llegó el siguiente tren, los dos ___ juntos.", "subir", pret(ELLOS), "When the next train came, the two of them got on together.", "The event that ends the story."),
                ),
                teach(
                    "The same moment, twice",
                    prose(
                        """
                        Some verbs in a story could go either way, and the choice changes the picture.
                        *La mujer cerraba el libro* would leave her in the middle of closing it, as
                        if something were about to interrupt her.

                        In the next story, ask of each verb: does it move things on, or fill in the
                        picture?
                        """,
                    ),
                ),
                pickStory(
                    which("Cuando yo ___ diez años, vivíamos en un quinto piso.", "tener", imp(YO), "When I was ten, we lived on the fifth floor.", "Age sets the scene."),
                    which("El ascensor nunca ___.", "funcionar", imp(EL), "The lift never worked.", "How things were in that building."),
                    which("Un sábado mi padre ___ un piano.", "comprar", pret(EL), "One Saturday my father bought a piano.", "*Un sábado* starts the action."),
                    which("El piano ___ más de doscientos kilos.", "pesar", imp(EL), "The piano weighed more than two hundred kilos.", "A description of the piano.", forms = "pesó" to "pesaba"),
                    which("Cuatro vecinos lo ___ por las escaleras en tres horas.", "subir", pret(ELLOS), "Four neighbours carried it up the stairs in three hours.", "*En tres horas*: they completed it."),
                    which("Mi madre los miraba y no ___ nada.", "decir", imp(EL), "My mother was watching them and saying nothing.", "Side by side with *miraba*."),
                    which("Cuando por fin ellos ___ al quinto piso, todos se sentaron en el suelo.", "llegar", pret(ELLOS), "When they finally got to the fifth floor, they all sat down on the floor.", "*Por fin*: the moment they got there."),
                    which("El piano ___ desafinado, pero a mi padre no le importaba.", "estar", imp(EL), "The piano was out of tune, but my father didn't mind.", "The state of the piano, alongside *importaba*."),
                    which("Al final, mi padre ___ una canción.", "tocar", pret(EL), "In the end, my father played a song.", "*Al final* brings an event."),
                    which("Tocaba muy mal, pero todos ___.", "aplaudir", pret(ELLOS), "He played very badly, but everyone clapped.", "*Tocaba* describes his playing. The applause is what happened.", forms = "aplaudieron" to "aplaudían"),
                ),
                extra(
                    8,
                    PAIR_RULES + """
                    The sentences form one short story, in order. Start with the scene, then let something
                    happen.
                    """,
                ),
            ),
        ),

        // -- 7. retelling (new) ----------------------------------------------------------------------------
        LessonDefinition(
            id = "retelling",
            title = "Tell it yourself",
            tagline = "Two more stories, with only the infinitive to go on.",
            estimatedMinutes = 15,
            scope = CHOICE,
            segments = listOf(
                teach(
                    "Two decisions for each verb",
                    prose(
                        """
                        Now you get the verb and nothing else. Decide first whether it is an event or
                        part of the scene. Then write the form.

                        The English is there to help. *Was -ing* and *used to* mean the imperfect. A
                        plain past, such as *he had* or *she wanted*, could be either, so look at what
                        the verb is doing in the story.
                        """,
                    ),
                ),
                typedStory(
                    choose("El verano pasado mi amiga Eva y yo ___ a Galicia.", "ir", pret(NOSOTROS), "Last summer my friend Eva and I went to Galicia.", "The trip as a whole."),
                    choose("El primer día ___ sol y el mar estaba tranquilo.", "hacer", imp(EL), "On the first day it was sunny and the sea was calm.", "The setting, alongside *estaba*."),
                    choose("Eva no ___ nadar muy bien.", "saber", imp(EL), "Eva couldn't swim very well.", "*Saber* + verb is knowing how to. A state."),
                    choose("Pero un pescador nos ___ una barca por diez euros.", "alquilar", pret(EL), "But a fisherman rented us a boat for ten euros.", "Something happens.", form = "alquiló"),
                    choose("Mientras nosotras ___, el cielo se puso negro.", "hablar", imp(NOSOTROS), "While we were talking, the sky turned black.", "Under way, with *mientras*."),
                    choose("De repente ___ a llover muchísimo.", "comenzar", pret(EL), "Suddenly it began to pour.", "*De repente*, and a beginning."),
                    choose("Yo ___ miedo, pero Eva se reía.", "tener", imp(YO), "I was frightened, but Eva was laughing.", "How each of you was at the time."),
                    choose("Por fin nosotras ___ a la playa.", "llegar", pret(NOSOTROS), "At last we reached the beach.", "*Por fin*: the event you were waiting for."),
                    choose("El pescador nos ___ con dos cafés calientes.", "esperar", imp(EL), "The fisherman was waiting for us with two hot coffees.", "He was already there when you arrived."),
                ),
                teach(
                    "One more, with some of the harder verbs",
                    prose(
                        """
                        This story uses *saber*, *querer*, *poder* and *conocer*. Read the English
                        closely, because it tells you which meaning is wanted.
                        """,
                    ),
                ),
                typedStory(
                    choose("Mi abuelo ___ a mi abuela en un baile.", "conocer", pret(EL), "My grandfather met my grandmother at a dance.", "*Met*: the first time."),
                    choose("Ella ___ con otro chico.", "bailar", imp(EL), "She was dancing with another boy.", "Under way when he saw her."),
                    choose("Él ___ hablar con ella, pero era muy tímido.", "querer", imp(EL), "He wanted to talk to her, but he was very shy.", "A wish, beside *era*."),
                    choose("No ___ su nombre ni dónde vivía.", "saber", imp(EL), "He didn't know her name or where she lived.", "A state, beside *vivía*."),
                    choose("Al final del baile, ella se ___ un guante.", "dejar", pret(EL), "At the end of the dance, she left a glove behind.", "The event that changes things."),
                    choose("Mi abuelo ___ por todo el pueblo con el guante en la mano.", "andar", pret(EL), "My grandfather walked all over the village with the glove in his hand.", "The whole walk. *Andar* has its own stem: **anduvo**."),
                    choose("Tres días después, él ___ quién era por el panadero.", "saber", pret(EL), "Three days later, he found out who she was from the baker.", "*Found out*: the moment."),
                    choose("Cuando ella abrió la puerta, él no ___ decir nada.", "poder", pret(EL), "When she opened the door, he couldn't say a word.", "He tried and couldn't, there and then."),
                    choose("Ella ___ a reír y lo invitó a entrar.", "empezar", pret(EL), "She began to laugh and invited him in.", "Two events in a row."),
                    choose("Se casaron y ___ juntos cincuenta y dos años.", "vivir", pret(ELLOS), "They got married and lived together for fifty-two years.", "The full length is stated."),
                ),
                pick(
                    which("Todos los años celebraban el aniversario y ella ___ ese guante.", "llevar", imp(EL), "Every year they celebrated the anniversary and she wore that glove.", "What they did every year."),
                    which("En 2010 mi abuelo me ___ esta historia.", "contar", pret(EL), "In 2010 my grandfather told me this story.", "One occasion."),
                ),
                extra(
                    8,
                    PAIR_RULES + """
                    The sentences form one short family story, in order. Use saber, conocer, querer or poder at
                    least twice.
                    """,
                ),
            ),
        ),
    ),
    graduationCards = listOf(
        GraduationCardSpec(
            "{{c1::Dormía}} profundamente cuando {{c2::sonó}} la alarma. (dormir, sonar)",
            "I was sound asleep when the alarm went off.",
        ),
        GraduationCardSpec(
            "La {{c1::conocí}} en una fiesta; ya {{c2::conocía}} a su hermano. (conocer)",
            "I met her at a party; I already knew her brother.",
        ),
        GraduationCardSpec(
            "Lo {{c1::supe}} ayer; antes no {{c2::sabía}} nada. (saber)",
            "I found out yesterday; before that I knew nothing.",
        ),
        GraduationCardSpec(
            "{{c1::Era}} medianoche y {{c2::llovía}} cuando {{c3::llegamos}}. (ser, llover, llegar)",
            "It was midnight and raining when we arrived.",
        ),
        GraduationCardSpec(
            "No {{c1::quiso}} ayudarme, aunque {{c2::podía}}. (querer, poder)",
            "He refused to help me, even though he was able to.",
        ),
        GraduationCardSpec(
            "Siempre {{c1::vivió}} en Madrid; nunca {{c2::quiso}} mudarse. (vivir, querer)",
            "He lived in Madrid all his life and never agreed to move.",
        ),
        GraduationCardSpec(
            "{{c1::Veíamos}} la televisión cuando {{c2::se fue}} la luz. (ver, irse)",
            "We were watching TV when the power went out.",
        ),
        GraduationCardSpec(
            "Todos {{c1::hablaban}} cuando {{c2::entró}} el profesor. (hablar, entrar)",
            "Everyone was talking when the teacher came in.",
        ),
        GraduationCardSpec(
            "{{c1::Fui}} a Roma tres veces; de niño {{c2::iba}} todos los veranos. (ir)",
            "I went to Rome three times; as a child I used to go every summer.",
        ),
    ),
)
