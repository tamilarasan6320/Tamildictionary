package vibame.tamildictionary.com.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import vibame.tamildictionary.com.domain.model.*

class FakeContentRepository : ContentRepository {
    
    private val sampleQuote = Quote(
        id = "1",
        text = "The only way to do great work is to love what you do.",
        tamilText = "சிறந்த வேலை செய்வதற்கான ஒரே வழி, நீங்கள் செய்வதை நேசிப்பதுதான்.",
        author = "Steve Jobs",
        authorTamil = "ஸ்டீவ் ஜாப்ஸ்"
    )
    
    private val sampleArticle = Article(
        id = "1",
        title = "History of Tamil Language",
        titleTamil = "தமிழ் மொழியின் வரலாறு",
        summary = "Tamil is one of the oldest living languages in the world.",
        content = "Tamil is a Dravidian language predominantly spoken by Tamil people of South India and Sri Lanka...",
        category = "History"
    )
    
    private val grammarTopics = listOf(
        GrammarTopic(
            id = "1",
            title = "Parts of Speech",
            titleTamil = "பேச்சின் பகுதிகள்",
            description = "Introduction and noun first, then all parts in exact order.",
            content = "Parts of Speech - Lesson order:\n" +
                "1. Introduction\n" +
                "2. Noun\n" +
                "3. Pronoun\n" +
                "4. Adjective\n" +
                "5. Verb\n" +
                "6. Adverb\n" +
                "7. Preposition\n" +
                "8. Conjunction\n" +
                "9. Interjection\n\n" +
                "Introduction:\n" +
                "Language expresses our thoughts, ideas, and feelings through words.\n" +
                "When words are arranged in a sentence, each word does a specific job.\n" +
                "Grammar classifies words by this job, and that classification is called parts of speech.\n\n" +
                "Noun:\n" +
                "A noun is the name of a person, place, animal, thing, or idea.\n" +
                "Types of noun:\n" +
                "- Proper noun: India, Ravi, Chennai\n" +
                "- Common noun: boy, city, book\n" +
                "- Collective noun: team, crowd, class\n" +
                "- Abstract noun: honesty, beauty, wisdom\n" +
                "- Material noun: gold, water, cotton\n\n" +
                "In a sentence, nouns can work as subject, object, or complement.\n" +
                "Examples: 'Ravi reads a book.' 'The class won the match.'",
            examples = listOf(
                "Subject noun: Ravi plays cricket.",
                "Object noun: She bought a new book.",
                "Proper noun: Chennai is a large city.",
                "Collective noun: The team celebrated the victory.",
                "Abstract noun: Honesty is the best policy.",
                "Material noun: This ring is made of gold."
            )
        ),
        GrammarTopic(
            id = "2",
            title = "Phrases",
            titleTamil = "சொற்றொடர்கள்",
            description = "Learn phrase types and how they act like a single unit.",
            content = "A phrase is a group of words without a complete subject-verb structure. " +
                "It can function as a noun, adjective, adverb, or preposition unit inside a sentence. " +
                "Common types include noun phrase, verb phrase, adjectival phrase, adverbial phrase, and prepositional phrase.",
            examples = listOf(
                "Noun phrase: The tall boy won the race.",
                "Prepositional phrase: She sat on the chair.",
                "Adverb phrase: He completed the task with great care.",
                "Verb phrase: They have been waiting for an hour."
            )
        ),
        GrammarTopic(
            id = "3",
            title = "Clauses",
            titleTamil = "உட்பிரிவுகள்",
            description = "Differentiate independent and dependent clauses correctly.",
            content = "A clause contains a subject and a finite verb. " +
                "An independent clause can stand alone as a sentence, while a dependent clause cannot stand alone and must be attached to another clause. " +
                "Dependent clauses may function as noun clauses, adjective clauses, or adverb clauses.",
            examples = listOf(
                "Independent clause: The train arrived late.",
                "Dependent clause: because it was raining",
                "Complex sentence: I stayed home because it was raining.",
                "Noun clause: What he said is true."
            )
        ),
        GrammarTopic(
            id = "4",
            title = "Singular-Plural",
            titleTamil = "ஒருமை - பன்மை",
            description = "Master regular and irregular plural formation rules.",
            content = "Singular nouns refer to one person, place, thing, or idea; plural nouns refer to more than one. " +
                "Regular plurals usually add -s or -es, but many nouns have special spelling changes and irregular forms. " +
                "Some nouns are uncountable and generally do not take plural forms.",
            examples = listOf(
                "Regular: book -> books, class -> classes",
                "Spelling change: city -> cities, leaf -> leaves",
                "Irregular: child -> children, man -> men",
                "Uncountable: information, furniture (no plural form)"
            )
        ),
        GrammarTopic(
            id = "5",
            title = "Tenses",
            titleTamil = "காலங்கள்",
            description = "Learn time and aspect through present, past, and future.",
            content = "Tense shows when an action happens, while aspect shows whether the action is complete, ongoing, or repeated. " +
                "English has 12 commonly taught tense forms across present, past, and future. " +
                "Using correct tense improves clarity in speaking and writing.",
            examples = listOf(
                "Simple present: She writes letters.",
                "Present continuous: She is writing a letter.",
                "Simple past: She wrote a letter yesterday.",
                "Future perfect: She will have written the report by noon."
            )
        ),
        GrammarTopic(
            id = "6",
            title = "Degrees of Comparison",
            titleTamil = "ஒப்பீட்டின் நிலைகள்",
            description = "Use positive, comparative, and superlative forms correctly.",
            content = "Degrees of comparison are used with adjectives and adverbs to compare qualities. " +
                "Positive shows a basic quality, comparative compares two items, and superlative compares more than two. " +
                "Both regular and irregular forms are important for fluent usage.",
            examples = listOf(
                "Regular: tall -> taller -> tallest",
                "Long adjective: beautiful -> more beautiful -> most beautiful",
                "Irregular: good -> better -> best",
                "Adverb: quickly -> more quickly -> most quickly"
            )
        ),
        GrammarTopic(
            id = "7",
            title = "Simple, Compound, & Complex",
            titleTamil = "எளிய, கூட்டு மற்றும் சிக்கலான வாக்கியங்கள்",
            description = "Identify sentence types by number and relation of clauses.",
            content = "A simple sentence has one independent clause. " +
                "A compound sentence has two or more independent clauses joined by coordinating conjunctions. " +
                "A complex sentence has one independent clause and one or more dependent clauses.",
            examples = listOf(
                "Simple: The child laughed.",
                "Compound: The child laughed, and the mother smiled.",
                "Complex: The child laughed because the clown danced.",
                "Conversion: Although he was tired, he continued working."
            )
        ),
        GrammarTopic(
            id = "8",
            title = "Active Voice and Passive Voice",
            titleTamil = "செய்பாட்டு மற்றும் பெறுபாட்டு வடிவம்",
            description = "Learn voice transformation with tense-based structures.",
            content = "In active voice, the subject performs the action; in passive voice, the subject receives the action. " +
                "Passive voice uses a form of 'be' + past participle, and the object of active voice becomes subject in passive voice. " +
                "Voice change is common in formal writing and reports.",
            examples = listOf(
                "Active: The teacher praised the student.",
                "Passive: The student was praised by the teacher.",
                "Active: They are building a bridge.",
                "Passive: A bridge is being built."
            )
        ),
        GrammarTopic(
            id = "9",
            title = "Articles",
            titleTamil = "உருபுகள்",
            description = "Apply a, an, the, and zero article with confidence.",
            content = "Articles are determiners placed before nouns to mark general or specific reference. " +
                "Use 'a/an' for singular countable nouns when introducing something, and 'the' for specific or previously known nouns. " +
                "Some nouns take no article (zero article), especially plural/general or uncountable references.",
            examples = listOf(
                "a university, an umbrella",
                "the moon, the principal of our school",
                "I saw a dog. The dog was friendly.",
                "Zero article: Milk is healthy."
            )
        ),
        GrammarTopic(
            id = "10",
            title = "Preposition",
            titleTamil = "முன்னிடைச்சொல்",
            description = "Use prepositions of place, time, and movement accurately.",
            content = "Prepositions show relationship between nouns/pronouns and other words in a sentence. " +
                "They commonly indicate place, time, direction, manner, and cause. " +
                "Correct preposition choice depends on usage patterns and collocation.",
            examples = listOf(
                "Place: The keys are on the table.",
                "Time: We will meet at 5 PM, on Monday, in June.",
                "Direction: She walked into the room.",
                "Cause/agent: The poem was written by Bharathi."
            )
        ),
        GrammarTopic(
            id = "11",
            title = "Sentence Pattern",
            titleTamil = "வாக்கிய வடிவம்",
            description = "Build correct sentences using standard structural patterns.",
            content = "Sentence patterns describe the arrangement of subject, verb, object, complement, and adverbial elements. " +
                "Learning patterns helps avoid grammar mistakes and improves writing fluency. " +
                "Patterns can be expanded with modifiers without breaking core structure.",
            examples = listOf(
                "S + V: Birds fly.",
                "S + V + O: She reads books.",
                "S + V + C: He became a doctor.",
                "S + V + O + O: My father gave me a gift."
            )
        ),
        GrammarTopic(
            id = "12",
            title = "Question tag",
            titleTamil = "கேள்வி வால்",
            description = "Form polite confirmation questions with correct tag rules.",
            content = "Question tags are short questions added to statements to confirm information or invite response. " +
                "A positive statement usually takes a negative tag, and a negative statement takes a positive tag. " +
                "The auxiliary verb and pronoun in the tag must match the main clause.",
            examples = listOf(
                "You are ready, aren't you?",
                "She doesn't like coffee, does she?",
                "Let's go now, shall we?",
                "I am late, aren't I?"
            )
        ),
        GrammarTopic(
            id = "13",
            title = "Prefixes & Suffixes",
            titleTamil = "முன்னொட்டு & பின்னொட்டு",
            description = "Expand vocabulary using common English affixes.",
            content = "A prefix is added before a root word, while a suffix is added after it. " +
                "Affixes can change meaning, grammatical category, or both. " +
                "Understanding affixes helps learners decode unknown words quickly.",
            examples = listOf(
                "Prefix: re + write = rewrite",
                "Prefix: un + clear = unclear",
                "Suffix: teach + er = teacher",
                "Suffix: happy + ness = happiness"
            )
        ),
        GrammarTopic(
            id = "14",
            title = "Infinitive and Gerund",
            titleTamil = "Infinitive மற்றும் Gerund",
            description = "Choose between to-infinitive and -ing forms properly.",
            content = "An infinitive is usually 'to + base verb', while a gerund is the -ing form used as a noun. " +
                "Some verbs are followed by gerunds, some by infinitives, and some accept both with meaning changes. " +
                "This topic is essential for natural sentence formation.",
            examples = listOf(
                "Infinitive as purpose: I went to buy milk.",
                "Gerund as subject: Reading improves vocabulary.",
                "Verb + gerund: She enjoys dancing.",
                "Verb + infinitive: He decided to leave early."
            )
        ),
        GrammarTopic(
            id = "15",
            title = "Participle",
            titleTamil = "Participle",
            description = "Use present, past, and perfect participles in context.",
            content = "Participles are verb forms used as adjectives or in verb phrases. " +
                "Present participles end in -ing, past participles are usually -ed/-en forms, and perfect participles show completed action. " +
                "Participles can also create compact participial phrases.",
            examples = listOf(
                "Present participle: a crying baby",
                "Past participle: a broken window",
                "Perfect participle: Having finished the work, he left.",
                "Participle phrase: Walking along the road, she found a wallet."
            )
        ),
        GrammarTopic(
            id = "16",
            title = "Homophones",
            titleTamil = "ஒத்தஒலி சொற்கள்",
            description = "Avoid confusion between words with same pronunciation.",
            content = "Homophones are words that sound the same but differ in spelling and meaning. " +
                "Correct usage depends on context, so learners should practice sentence-level distinction. " +
                "Homophones are common in writing errors and exam questions.",
            examples = listOf(
                "to / too / two",
                "right / write",
                "there / their / they're",
                "principal / principle"
            )
        ),
        GrammarTopic(
            id = "17",
            title = "Britain English And American English",
            titleTamil = "பிரிட்டிஷ் ஆங்கிலம் மற்றும் அமெரிக்க ஆங்கிலம்",
            description = "Compare spelling, vocabulary, and style differences.",
            content = "British and American English are both correct but differ in spelling, vocabulary, pronunciation, and some grammar patterns. " +
                "Writers should remain consistent with one variety in formal communication. " +
                "Knowing both helps in exams, media, and global communication.",
            examples = listOf(
                "Spelling: colour / color, centre / center",
                "Vocabulary: lift / elevator, flat / apartment",
                "Travel: holiday / vacation",
                "Past forms: learnt / learned"
            )
        ),
        GrammarTopic(
            id = "18",
            title = "Derivatives",
            titleTamil = "பதச்சேர்க்கை சொற்கள்",
            description = "Build word families from root forms.",
            content = "Derivatives are new words formed from a base/root word by adding prefixes or suffixes, or by changing form. " +
                "They often shift parts of speech from noun to adjective, verb to noun, and so on. " +
                "Learning derivatives improves vocabulary depth and comprehension.",
            examples = listOf(
                "act -> action -> active -> activate",
                "beauty -> beautiful -> beautifully",
                "decide -> decision -> decisive",
                "create -> creation -> creative -> creativity"
            )
        ),
        GrammarTopic(
            id = "19",
            title = "Compound words",
            titleTamil = "கூட்டு சொற்கள்",
            description = "Form and identify closed, open, and hyphenated compounds.",
            content = "A compound word is created by joining two independent words to produce a new meaning. " +
                "Compounds appear in three forms: closed (single word), open (separate words), and hyphenated. " +
                "Meaning should be learned as one lexical unit.",
            examples = listOf(
                "Closed: notebook, sunflower",
                "Open: post office, ice cream",
                "Hyphenated: mother-in-law, well-known",
                "Sentence: She bought a toothbrush and toothpaste."
            )
        ),
        GrammarTopic(
            id = "20",
            title = "Blending words",
            titleTamil = "கலவைச் சொற்கள்",
            description = "Learn modern blended vocabulary formation.",
            content = "A blend is a word formed by combining parts of two (or more) existing words. " +
                "Unlike compounds, blended words usually drop some letters or sounds from each source word. " +
                "Blends are common in media, technology, and daily conversation.",
            examples = listOf(
                "brunch = breakfast + lunch",
                "smog = smoke + fog",
                "infotainment = information + entertainment",
                "netiquette = internet + etiquette"
            )
        ),
        GrammarTopic(
            id = "21",
            title = "Figures of speech",
            titleTamil = "அலங்கார மொழிப்பயன்பாடு",
            description = "Use expressive language devices in writing and speech.",
            content = "Figures of speech are special language techniques that create imagery, emphasis, and style. " +
                "They are common in poetry, speeches, stories, and creative writing. " +
                "Recognizing them improves interpretation and helps learners write more effectively.",
            examples = listOf(
                "Simile: Her smile is like sunshine.",
                "Metaphor: Time is a thief.",
                "Personification: The wind whispered through the trees.",
                "Hyperbole: I waited for ages."
            )
        )
    )
    
    private val phrases = listOf(
        Phrase("1", "Break a leg", "வெற்றி பெறுவாய்", "Good luck", "Said before a performance", "Idioms"),
        Phrase("2", "Piece of cake", "மிக எளிதானது", "Something very easy", "The test was a piece of cake", "Idioms"),
        Phrase("3", "Hit the sack", "தூங்கப் போ", "Go to bed", "I'm tired, time to hit the sack", "Idioms"),
        Phrase("4", "Under the weather", "உடல்நிலை சரியில்லை", "Feeling sick", "I'm feeling under the weather today", "Idioms"),
        Phrase("5", "How are you?", "நீங்கள் எப்படி இருக்கிறீர்கள்?", "Greeting inquiry", "Common greeting phrase", "Greetings"),
        Phrase("6", "Nice to meet you", "உங்களை சந்தித்ததில் மகிழ்ச்சி", "Polite introduction", "Used when meeting someone new", "Greetings"),
        Phrase("7", "Good morning", "காலை வணக்கம்", "Morning greeting", "Said in the morning", "Greetings"),
        Phrase("8", "Good night", "இரவு வணக்கம்", "Evening farewell", "Said before sleeping", "Greetings")
    )
    
    private val conversations = listOf(
        Conversation(
            id = "1",
            title = "At the Restaurant",
            titleTamil = "உணவகத்தில்",
            scenario = "Ordering food at a restaurant",
            dialogues = listOf(
                Dialogue("Waiter", "Good evening! May I take your order?", "மாலை வணக்கம்! உங்கள் ஆர்டரை எடுக்கலாமா?"),
                Dialogue("Customer", "Yes, I'd like the chicken biryani please.", "ஆம், சிக்கன் பிரியாணி வேண்டும்."),
                Dialogue("Waiter", "Would you like anything to drink?", "குடிக்க ஏதாவது வேண்டுமா?"),
                Dialogue("Customer", "A glass of water, please.", "ஒரு கிளாஸ் தண்ணீர், தயவுசெய்து.")
            )
        ),
        Conversation(
            id = "2",
            title = "At the Doctor's",
            titleTamil = "மருத்துவரிடம்",
            scenario = "Visiting a doctor",
            dialogues = listOf(
                Dialogue("Doctor", "What seems to be the problem?", "என்ன பிரச்சனை?"),
                Dialogue("Patient", "I have a headache and fever.", "எனக்கு தலைவலியும் காய்ச்சலும் இருக்கிறது."),
                Dialogue("Doctor", "How long have you had these symptoms?", "இந்த அறிகுறிகள் எவ்வளவு நாளாக இருக்கின்றன?"),
                Dialogue("Patient", "Since yesterday.", "நேற்றிலிருந்து.")
            )
        ),
        Conversation(
            id = "3",
            title = "Shopping",
            titleTamil = "ஷாப்பிங்",
            scenario = "Buying clothes at a store",
            dialogues = listOf(
                Dialogue("Customer", "How much is this shirt?", "இந்த சட்டையின் விலை என்ன?"),
                Dialogue("Shopkeeper", "It's 500 rupees.", "500 ரூபாய்."),
                Dialogue("Customer", "Do you have it in blue?", "நீல நிறத்தில் இருக்கிறதா?"),
                Dialogue("Shopkeeper", "Yes, let me get it for you.", "ஆம், நான் எடுத்து வருகிறேன்.")
            )
        )
    )
    
    private val stories = listOf(
        Story(
            id = "1",
            title = "The Thirsty Crow",
            titleTamil = "தாகமுள்ள காகம்",
            content = "Once upon a time, a thirsty crow was searching for water. He found a pot with very little water at the bottom. The crow couldn't reach the water. He thought of an idea. He started dropping pebbles into the pot. Slowly, the water level rose and the crow could drink the water.",
            contentTamil = "ஒரு காலத்தில், தாகமுள்ள ஒரு காகம் தண்ணீர் தேடியது. பானையின் அடியில் கொஞ்சம் தண்ணீர் இருந்தது. காகத்தால் தண்ணீரை எட்ட முடியவில்லை. அது ஒரு யோசனை நினைத்தது. சிறு கற்களை பானையில் போட ஆரம்பித்தது. மெதுவாக தண்ணீர் மட்டம் உயர்ந்தது, காகம் தண்ணீர் குடித்தது.",
            moral = "Where there's a will, there's a way.",
            category = "Moral Stories"
        ),
        Story(
            id = "2",
            title = "The Hare and the Tortoise",
            titleTamil = "முயலும் ஆமையும்",
            content = "A hare was making fun of a tortoise for being slow. The tortoise challenged the hare to a race. The hare ran fast and took a nap, thinking he would easily win. The tortoise kept walking slowly but steadily. When the hare woke up, the tortoise had already crossed the finish line.",
            contentTamil = "ஒரு முயல் ஆமையை மெதுவாக இருப்பதற்காக கேலி செய்தது. ஆமை முயலை ஓட்டப்பந்தயத்திற்கு சவால் விட்டது. முயல் வேகமாக ஓடி, எளிதில் வெற்றி பெறலாம் என்று நினைத்து தூங்கியது. ஆமை மெதுவாக ஆனால் தொடர்ந்து நடந்தது. முயல் எழுந்தபோது, ஆமை ஏற்கனவே முடிவுக்கோட்டை கடந்துவிட்டது.",
            moral = "Slow and steady wins the race.",
            category = "Moral Stories"
        ),
        Story(
            id = "3",
            title = "The Fox and the Grapes",
            titleTamil = "நரியும் திராட்சையும்",
            content = "A hungry fox saw some grapes hanging high on a vine. He tried to reach them but couldn't. After many attempts, he gave up and said, 'Those grapes are probably sour anyway.'",
            contentTamil = "பசியுள்ள ஒரு நரி கொடியில் உயரமாக தொங்கும் திராட்சைப்பழங்களைப் பார்த்தது. அது அவற்றை எட்ட முயன்றது ஆனால் முடியவில்லை. பல முயற்சிகளுக்குப் பிறகு, அது விட்டுவிட்டு, 'அந்த திராட்சை புளிப்பாக இருக்கும்' என்று சொன்னது.",
            moral = "It's easy to despise what you cannot have.",
            category = "Moral Stories"
        )
    )
    
    private val thirukkulals = listOf(
        Thirukkural(
            id = "1",
            number = 1,
            kural = "அகர முதல எழுத்தெல்லாம் ஆதி\nபகவன் முதற்றே உலகு",
            meaning = "எழுத்துக்கள் எல்லாம் அகரத்தை முதலாகக் கொண்டிருக்கின்றன; அதுபோல உலகம் கடவுளை முதலாகக் கொண்டிருக்கிறது.",
            englishMeaning = "As the letter A is the first of all letters, so the eternal God is first in the world.",
            chapter = "கடவுள் வாழ்த்து",
            section = "அறத்துப்பால்"
        ),
        Thirukkural(
            id = "2",
            number = 2,
            kural = "கற்றதனால் ஆய பயனென்கொல் வாலறிவன்\nநற்றாள் தொழாஅர் எனின்",
            meaning = "தூய அறிவு வடிவான இறைவனின் திருவடிகளை தொழாவிட்டால், ஒருவர் கற்றதனால் என்ன பயன்?",
            englishMeaning = "What is the use of learning, if one does not worship the good feet of the pure intelligence?",
            chapter = "கடவுள் வாழ்த்து",
            section = "அறத்துப்பால்"
        ),
        Thirukkural(
            id = "3",
            number = 3,
            kural = "மலர்மிசை ஏகினான் மாணடி சேர்ந்தார்\nநிலமிசை நீடுவாழ் வார்",
            meaning = "மலர் போன்ற மனத்தில் எழுந்தருளும் இறைவனின் சிறந்த திருவடிகளை சேர்ந்தவர்கள் இப்பூமியில் நெடுநாள் வாழ்வார்கள்.",
            englishMeaning = "They who reach the feet of Him who walks upon the flower of the mind shall flourish long on earth.",
            chapter = "கடவுள் வாழ்த்து",
            section = "அறத்துப்பால்"
        ),
        Thirukkural(
            id = "4",
            number = 4,
            kural = "வேண்டுதல் வேண்டாமை இலானடி சேர்ந்தார்க்கு\nயாண்டும் இடும்பை இல",
            meaning = "விருப்பு வெறுப்பு இல்லாத இறைவனின் திருவடிகளை சேர்ந்தவர்களுக்கு எந்நாளும் துன்பம் இல்லை.",
            englishMeaning = "To those who reach the feet of Him who is free from desire and aversion, there is no sorrow.",
            chapter = "கடவுள் வாழ்த்து",
            section = "அறத்துப்பால்"
        ),
        Thirukkural(
            id = "5",
            number = 5,
            kural = "இருள்சேர் இருவினையும் சேரா இறைவன்\nபொருள்சேர் புகழ்புரிந்தார் மாட்டு",
            meaning = "இறைவனின் உண்மையான புகழை விரும்புபவர்களை அறியாமையால் வரும் நல்வினை தீவினை என்னும் இருவினைகளும் சேரா.",
            englishMeaning = "The two deeds of darkness will not approach those who desire the true praise of God.",
            chapter = "கடவுள் வாழ்த்து",
            section = "அறத்துப்பால்"
        )
    )
    
    private val proverbs: List<Proverb> by lazy {
        val assetProverbs = AppContextProvider.getOrNull()
            ?.let { ProverbsAssetDataSource.loadProverbs(it) }
            .orEmpty()

        if (assetProverbs.isNotEmpty()) {
            assetProverbs
        } else {
            listOf(
                Proverb("1", "ஆறிலும் சாவு நூறிலும் சாவு", "Death at six or death at hundred", "Death is inevitable regardless of age"),
                Proverb("2", "கற்றது கைமண் அளவு, கல்லாதது உலகளவு", "What we learned is a handful, what we haven't is the world", "Knowledge is infinite"),
                Proverb("3", "ஊரோடு ஒத்து வாழ்", "Live in harmony with your community", "Adapt to your surroundings"),
                Proverb("4", "அகத்தின் அழகு முகத்தில் தெரியும்", "Inner beauty reflects on the face", "Inner qualities show outwardly"),
                Proverb("5", "ஆத்திரக்காரனுக்கு புத்தி மட்டு", "An angry person has limited wisdom", "Anger clouds judgment")
            )
        }
    }
    
    private val abbreviations = listOf(
        Abbreviation("1", "etc.", "et cetera", "And other similar things", "General"),
        Abbreviation("2", "i.e.", "id est", "That is", "General"),
        Abbreviation("3", "e.g.", "exempli gratia", "For example", "General"),
        Abbreviation("4", "NASA", "National Aeronautics and Space Administration", "US space agency", "Organization"),
        Abbreviation("5", "UNESCO", "United Nations Educational, Scientific and Cultural Organization", "UN agency", "Organization"),
        Abbreviation("6", "CPU", "Central Processing Unit", "Computer processor", "Technology"),
        Abbreviation("7", "RAM", "Random Access Memory", "Computer memory", "Technology"),
        Abbreviation("8", "HTML", "HyperText Markup Language", "Web markup language", "Technology")
    )
    
    private val letterTemplates = listOf(
        LetterTemplate(
            id = "1",
            title = "Leave Application",
            titleTamil = "விடுப்பு விண்ணப்பம்",
            category = "Official",
            content = "Subject: Leave Application\n\nRespected Sir/Madam,\n\nI am writing to request leave from [start date] to [end date] due to [reason]. I will ensure all my work is completed before my leave.\n\nThank you for considering my request.\n\nYours faithfully,\n[Your Name]",
            contentTamil = "பொருள்: விடுப்பு விண்ணப்பம்\n\nமதிப்பிற்குரிய ஐயா/அம்மா,\n\n[காரணம்] காரணமாக [தொடக்க தேதி] முதல் [முடிவு தேதி] வரை விடுப்பு கோருகிறேன். எனது வேலைகள் அனைத்தும் விடுப்புக்கு முன் முடிக்கப்படும்.\n\nநன்றி.\n\nஉங்கள் உண்மையுள்ள,\n[உங்கள் பெயர்]"
        ),
        LetterTemplate(
            id = "2",
            title = "Job Application",
            titleTamil = "வேலை விண்ணப்பம்",
            category = "Official",
            content = "Subject: Application for [Position]\n\nDear Hiring Manager,\n\nI am writing to express my interest in the [Position] role at [Company Name]. With my experience in [field], I believe I would be a valuable addition to your team.\n\nPlease find my resume attached for your review.\n\nThank you for your consideration.\n\nSincerely,\n[Your Name]",
            contentTamil = "பொருள்: [பதவி] விண்ணப்பம்\n\nஅன்புள்ள பணியமர்த்தல் மேலாளர்,\n\n[நிறுவனப் பெயர்] நிறுவனத்தில் [பதவி] பணிக்கு விண்ணப்பிக்கிறேன். [துறை] அனுபவத்துடன் உங்கள் குழுவிற்கு பங்களிக்க முடியும் என நம்புகிறேன்.\n\nநன்றி.\n\nஅன்புடன்,\n[உங்கள் பெயர்]"
        ),
        LetterTemplate(
            id = "3",
            title = "Complaint Letter",
            titleTamil = "புகார் கடிதம்",
            category = "Official",
            content = "Subject: Complaint Regarding [Issue]\n\nDear Sir/Madam,\n\nI am writing to bring to your attention [describe the issue]. This has caused [describe the impact].\n\nI request you to [state the action you want taken]. I hope this matter will be resolved at the earliest.\n\nThank you.\n\nYours faithfully,\n[Your Name]",
            contentTamil = "பொருள்: [பிரச்சனை] பற்றிய புகார்\n\nஐயா/அம்மா,\n\n[பிரச்சனையை விவரிக்கவும்] என்பதை உங்கள் கவனத்திற்கு கொண்டு வர எழுதுகிறேன். இது [தாக்கத்தை விவரிக்கவும்] ஏற்படுத்தியுள்ளது.\n\n[நடவடிக்கை] எடுக்க வேண்டுகிறேன். இப்பிரச்சனை விரைவில் தீர்க்கப்படும் என நம்புகிறேன்.\n\nநன்றி.\n\nஉங்கள் உண்மையுள்ள,\n[உங்கள் பெயர்]"
        )
    )
    
    private val wordCategories = listOf(
        CategoryItem("1", "Animals", "விலங்குகள்", "pets", 50),
        CategoryItem("2", "Fruits", "பழங்கள்", "apple", 30),
        CategoryItem("3", "Vegetables", "காய்கறிகள்", "eco", 40),
        CategoryItem("4", "Colors", "நிறங்கள்", "palette", 15),
        CategoryItem("5", "Numbers", "எண்கள்", "numbers", 20),
        CategoryItem("6", "Body Parts", "உடல் பாகங்கள்", "accessibility", 35),
        CategoryItem("7", "Family Relations", "குடும்ப உறவுகள்", "family_restroom", 25),
        CategoryItem("8", "Food Items", "உணவு வகைகள்", "restaurant", 60),
        CategoryItem("9", "Occupations", "தொழில்கள்", "work", 45),
        CategoryItem("10", "Transportation", "போக்குவரத்து", "directions_car", 20)
    )
    
    private val scientificNames = listOf(
        ScientificName("1", "Mango", "மாம்பழம்", "Mangifera indica", "Fruits"),
        ScientificName("2", "Tiger", "புலி", "Panthera tigris", "Animals"),
        ScientificName("3", "Rice", "அரிசி", "Oryza sativa", "Grains"),
        ScientificName("4", "Neem", "வேம்பு", "Azadirachta indica", "Plants"),
        ScientificName("5", "Elephant", "யானை", "Elephas maximus", "Animals")
    )
    
    private val inventions = listOf(
        Invention("1", "Light Bulb", "மின் விளக்கு", "Thomas Edison", "தாமஸ் எடிசன்", "1879", "Invented the practical incandescent light bulb"),
        Invention("2", "Telephone", "தொலைபேசி", "Alexander Graham Bell", "அலெக்சாண்டர் கிரஹாம் பெல்", "1876", "Invented the first practical telephone"),
        Invention("3", "Airplane", "விமானம்", "Wright Brothers", "ரைட் சகோதரர்கள்", "1903", "Achieved the first powered flight"),
        Invention("4", "Computer", "கணினி", "Charles Babbage", "சார்லஸ் பாபேஜ்", "1837", "Designed the first mechanical computer"),
        Invention("5", "Internet", "இணையம்", "Tim Berners-Lee", "டிம் பெர்னர்ஸ்-லீ", "1989", "Invented the World Wide Web")
    )
    
    override fun getQuoteOfTheDay(): Flow<Quote?> = flow { emit(sampleQuote) }
    
    override fun getArticleOfTheDay(): Flow<Article?> = flow { emit(sampleArticle) }
    
    override fun getGrammarTopics(): Flow<List<GrammarTopic>> = flow { emit(grammarTopics) }
    
    override fun getGrammarTopic(id: String): Flow<GrammarTopic?> = flow { 
        emit(grammarTopics.find { it.id == id }) 
    }
    
    override fun getPhrases(): Flow<List<Phrase>> = flow { emit(phrases) }
    
    override fun getPhrasesByCategory(category: String): Flow<List<Phrase>> = flow { 
        emit(phrases.filter { it.category == category }) 
    }
    
    override fun getConversations(): Flow<List<Conversation>> = flow { emit(conversations) }
    
    override fun getConversation(id: String): Flow<Conversation?> = flow { 
        emit(conversations.find { it.id == id }) 
    }
    
    override fun getStories(): Flow<List<Story>> = flow { emit(stories) }
    
    override fun getStory(id: String): Flow<Story?> = flow { 
        emit(stories.find { it.id == id }) 
    }
    
    override fun getThirukkulals(): Flow<List<Thirukkural>> = flow { emit(thirukkulals) }
    
    override fun getThirukkural(id: String): Flow<Thirukkural?> = flow { 
        emit(thirukkulals.find { it.id == id }) 
    }
    
    override fun getThirukkuralByChapter(chapter: String): Flow<List<Thirukkural>> = flow { 
        emit(thirukkulals.filter { it.chapter == chapter }) 
    }
    
    override fun getProverbs(): Flow<List<Proverb>> = flow { emit(proverbs) }
    
    override fun getAbbreviations(): Flow<List<Abbreviation>> = flow { emit(abbreviations) }
    
    override fun getAbbreviationsByCategory(category: String): Flow<List<Abbreviation>> = flow { 
        emit(abbreviations.filter { it.category == category }) 
    }
    
    override fun getLetterTemplates(): Flow<List<LetterTemplate>> = flow { emit(letterTemplates) }
    
    override fun getLetterTemplate(id: String): Flow<LetterTemplate?> = flow { 
        emit(letterTemplates.find { it.id == id }) 
    }
    
    override fun getWordCategories(): Flow<List<CategoryItem>> = flow { emit(wordCategories) }
    
    override fun getWordsByCategory(categoryId: String): Flow<List<Word>> = flow {
        // Return sample words for any category
        emit(listOf(
            Word("cat1", "Cat", "பூனை", "Pūṉai", "noun"),
            Word("dog1", "Dog", "நாய்", "Nāy", "noun"),
            Word("bird1", "Bird", "பறவை", "Paṟavai", "noun")
        ))
    }
    
    override fun getScientificNames(): Flow<List<ScientificName>> = flow { emit(scientificNames) }
    
    override fun getInventions(): Flow<List<Invention>> = flow { emit(inventions) }
}
