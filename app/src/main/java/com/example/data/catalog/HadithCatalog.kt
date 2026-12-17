package com.example.data.catalog

import com.example.data.local.HadithEntity

data class HadithChapterInfo(
    val number: Int,
    val title: String,
    val arabicTitle: String
)

data class HadithCollectionInfo(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val urduTitle: String,
    val compiler: String,
    val description: String,
    val apiArabicEdition: String,
    val apiEnglishEdition: String,
    val apiUrduEdition: String,
    val coverColorHex: Long,
    val accentGoldHex: Long,
    val chapters: List<HadithChapterInfo>
)

object HadithCatalog {
    val collections: List<HadithCollectionInfo> = listOf(
        HadithCollectionInfo(
            id = "bukhari",
            title = "Sahih al-Bukhari",
            arabicTitle = "صحيح البخاري",
            urduTitle = "صحیح بخاری",
            compiler = "Imam Muhammad ibn Ismail al-Bukhari",
            description = "Primary canonical collection of authentic prophetic narrations.",
            apiArabicEdition = "ara-bukhari",
            apiEnglishEdition = "eng-bukhari",
            apiUrduEdition = "urd-bukhari",
            coverColorHex = 0xFF07543D,
            accentGoldHex = 0xFFC6A15B,
            chapters = listOf(
                HadithChapterInfo(1, "Revelation", "بدء الوحي"),
                HadithChapterInfo(2, "Belief (Iman)", "الإيمان"),
                HadithChapterInfo(3, "Knowledge", "العلم"),
                HadithChapterInfo(8, "Prayers (Salat)", "الصلاة"),
                HadithChapterInfo(78, "Good Manners (Al-Adab)", "الأدب"),
                HadithChapterInfo(80, "Invocations (Ad-Da'awat)", "الدعوات")
            )
        ),
        HadithCollectionInfo(
            id = "muslim",
            title = "Sahih Muslim",
            arabicTitle = "صحيح مسلم",
            urduTitle = "صحیح مسلم",
            compiler = "Imam Muslim ibn al-Hajjaj",
            description = "Authentic collection organized thematically with strict isnad criteria.",
            apiArabicEdition = "ara-muslim",
            apiEnglishEdition = "eng-muslim",
            apiUrduEdition = "urd-muslim",
            coverColorHex = 0xFF064E3B,
            accentGoldHex = 0xFFC6A15B,
            chapters = listOf(
                HadithChapterInfo(1, "The Book of Faith", "كتاب الإيمان"),
                HadithChapterInfo(2, "Purification", "كتاب الطهارة"),
                HadithChapterInfo(4, "Prayer", "كتاب الصلاة"),
                HadithChapterInfo(45, "Virtue & Good Manners", "كتاب البر والصلة والآداب"),
                HadithChapterInfo(48, "Remembrance & Supplication", "كتاب الذكر والدعاء")
            )
        ),
        HadithCollectionInfo(
            id = "tirmidhi",
            title = "Jami at-Tirmidhi",
            arabicTitle = "جامع الترمذي",
            urduTitle = "جامع ترمذی",
            compiler = "Imam Abu 'Isa al-Tirmidhi",
            description = "Sunan compilation noted for juristic commentary and chain grading.",
            apiArabicEdition = "ara-tirmidhi",
            apiEnglishEdition = "eng-tirmidhi",
            apiUrduEdition = "urd-tirmidhi",
            coverColorHex = 0xFF13483A,
            accentGoldHex = 0xFFD2AF6A,
            chapters = listOf(
                HadithChapterInfo(1, "Purification", "أبواب الطهارة"),
                HadithChapterInfo(2, "Salat (Prayer)", "أبواب الصلاة"),
                HadithChapterInfo(27, "Righteousness & Ties", "أبواب البر والصلة"),
                HadithChapterInfo(48, "Supplications", "أبواب الدعوات")
            )
        ),
        HadithCollectionInfo(
            id = "abudawud",
            title = "Sunan Abu Dawood",
            arabicTitle = "سنن أبي داود",
            urduTitle = "سنن ابوداؤد",
            compiler = "Imam Sulayman ibn al-Ash'ath",
            description = "Legal Sunan collection focusing on worship and jurisprudential rulings.",
            apiArabicEdition = "ara-abudawud",
            apiEnglishEdition = "eng-abudawud",
            apiUrduEdition = "urd-abudawud",
            coverColorHex = 0xFF1D4D3D,
            accentGoldHex = 0xFFC6A15B,
            chapters = listOf(
                HadithChapterInfo(1, "Purification", "كتاب الطهارة"),
                HadithChapterInfo(2, "Prayer", "كتاب الصلاة"),
                HadithChapterInfo(8, "Detailed Prayer & Witr", "كتاب الوتر"),
                HadithChapterInfo(43, "General Behavior", "كتاب الأدب")
            )
        ),
        HadithCollectionInfo(
            id = "nasai",
            title = "Sunan an-Nasa'i",
            arabicTitle = "سنن النسائي",
            urduTitle = "سنن نسائی",
            compiler = "Imam Ahmad ibn Shu'ayb an-Nasa'i",
            description = "Celebrated Sunan compilation with rigorous narrator authentication.",
            apiArabicEdition = "ara-nasai",
            apiEnglishEdition = "eng-nasai",
            apiUrduEdition = "urd-nasai",
            coverColorHex = 0xFF0A4435,
            accentGoldHex = 0xFFC6A15B,
            chapters = listOf(
                HadithChapterInfo(1, "Purification", "كتاب الطهارة"),
                HadithChapterInfo(5, "Salah", "كتاب الصلاة"),
                HadithChapterInfo(13, "Forgetfulness in Prayer", "كتاب السهو"),
                HadithChapterInfo(50, "Seeking Refuge", "كتاب الاستعاذة")
            )
        ),
        HadithCollectionInfo(
            id = "ibnmajah",
            title = "Sunan Ibn Majah",
            arabicTitle = "سنن ابن ماجه",
            urduTitle = "سنن ابن ماجہ",
            compiler = "Imam Muhammad ibn Yazid Ibn Majah",
            description = "Sixth canonical Sunan collection covering worship, ethics, and wisdom.",
            apiArabicEdition = "ara-ibnmajah",
            apiEnglishEdition = "eng-ibnmajah",
            apiUrduEdition = "urd-ibnmajah",
            coverColorHex = 0xFF184A3E,
            accentGoldHex = 0xFFD1AE6C,
            chapters = listOf(
                HadithChapterInfo(1, "The Sunnah", "المقدمة"),
                HadithChapterInfo(5, "Establishing Prayer", "إقامة الصلاة"),
                HadithChapterInfo(33, "Etiquette", "كتاب الأدب"),
                HadithChapterInfo(34, "Supplication", "كتاب الدعاء")
            )
        ),
        HadithCollectionInfo(
            id = "riyadussalihin",
            title = "Riyad-us-Saliheen",
            arabicTitle = "رياض الصالحين",
            urduTitle = "ریاض الصالحین",
            compiler = "Imam Yahya ibn Sharaf an-Nawawi",
            description = "The Meadows of the Righteous, arranged on sincerity, character, and devotion.",
            apiArabicEdition = "ara-riyadussalihin",
            apiEnglishEdition = "eng-riyadussalihin",
            apiUrduEdition = "urd-riyadussalihin",
            coverColorHex = 0xFF2E4D3C,
            accentGoldHex = 0xFFC6A15B,
            chapters = listOf(
                HadithChapterInfo(1, "Sincerity & Intention", "باب الإخلاص وإحضار النية"),
                HadithChapterInfo(2, "Repentance", "باب التوبة"),
                HadithChapterInfo(3, "Patience", "باب الصبر"),
                HadithChapterInfo(16, "Remembrance of Allah", "كتاب الأذكار")
            )
        )
    )

    fun getCollection(id: String): HadithCollectionInfo =
        collections.firstOrNull { it.id == id } ?: collections.first()

    val starterHadiths: List<HadithEntity> = listOf(
        HadithEntity(
            id = "bukhari:1",
            collectionId = "bukhari",
            chapterNumber = 1,
            chapterTitle = "Revelation",
            hadithNumber = 1,
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            englishText = "Deeds are evaluated by their intentions, and each person attains what they sincerely intended.",
            urduText = "اعمال کا دارومدار نیتوں پر ہے اور ہر شخص کو وہی ملے گا جس کی اس نے نیت کی۔",
            narrator = "Umar ibn al-Khattab (RA)",
            reference = "Sahih al-Bukhari 1",
            grade = "Sahih"
        ),
        HadithEntity(
            id = "bukhari:5027",
            collectionId = "bukhari",
            chapterNumber = 78,
            chapterTitle = "Good Manners (Al-Adab)",
            hadithNumber = 5027,
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            englishText = "The finest among you are those who learn the Quran and impart it to others.",
            urduText = "تم میں سب سے بہتر وہ ہے جو قرآن سیکھے اور سکھائے۔",
            narrator = "Uthman ibn Affan (RA)",
            reference = "Sahih al-Bukhari 5027",
            grade = "Sahih"
        ),
        HadithEntity(
            id = "muslim:55",
            collectionId = "muslim",
            chapterNumber = 1,
            chapterTitle = "The Book of Faith",
            hadithNumber = 55,
            arabicText = "الدِّينُ النَّصِيحَةُ",
            englishText = "The essence of religion is sincere goodwill and counsel.",
            urduText = "دین خیرخواہی اور خلوص کا نام ہے۔",
            narrator = "Tamim ad-Dari (RA)",
            reference = "Sahih Muslim 55",
            grade = "Sahih"
        ),
        HadithEntity(
            id = "tirmidhi:1987",
            collectionId = "tirmidhi",
            chapterNumber = 27,
            chapterTitle = "Righteousness & Ties",
            hadithNumber = 1987,
            arabicText = "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
            englishText = "Remain conscious of Allah wherever you are, follow a misstep with a good deed to wipe it out, and meet people with noble character.",
            urduText = "جہاں کہیں بھی ہو اللہ سے ڈرو، برائی کے بعد نیکی کرو جو اسے مٹا دے، اور لوگوں سے اچھے اخلاق سے پیش آؤ۔",
            narrator = "Abu Dharr & Mu'adh ibn Jabal (RA)",
            reference = "Jami` at-Tirmidhi 1987",
            grade = "Hasan Sahih"
        ),
        HadithEntity(
            id = "abudawud:4941",
            collectionId = "abudawud",
            chapterNumber = 43,
            chapterTitle = "General Behavior",
            hadithNumber = 4941,
            arabicText = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            englishText = "The Merciful One grants mercy to those who are compassionate. Show compassion to those upon the earth, and He above the heavens will show compassion to you.",
            urduText = "رحم کرنے والوں پر رحمٰن رحم فرماتا ہے، زمین والوں پر رحم کرو آسمان والا تم پر رحم فرمائے گا۔",
            narrator = "Abdullah ibn Amr (RA)",
            reference = "Sunan Abi Dawud 4941",
            grade = "Sahih"
        ),
        HadithEntity(
            id = "nasai:1137",
            collectionId = "nasai",
            chapterNumber = 13,
            chapterTitle = "Forgetfulness in Prayer",
            hadithNumber = 1137,
            arabicText = "أَقْرَبُ مَا يَكُونُ الْعَبْدُ مِنْ رَبِّهِ وَهُوَ سَاجِدٌ فَأَكْثِرُوا الدُّعَاءَ",
            englishText = "A worshipper is nearest to their Lord while in prostration, so supplicate abundantly during it.",
            urduText = "بندہ اپنے رب کے سب سے زیادہ قریب سجدے کی حالت میں ہوتا ہے، پس اس میں کثرت سے دعا کرو۔",
            narrator = "Abu Hurayrah (RA)",
            reference = "Sunan an-Nasa'i 1137",
            grade = "Sahih"
        ),
        HadithEntity(
            id = "ibnmajah:224",
            collectionId = "ibnmajah",
            chapterNumber = 1,
            chapterTitle = "The Sunnah",
            hadithNumber = 224,
            arabicText = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            englishText = "Pursuing beneficial knowledge is a duty upon every Muslim.",
            urduText = "علم حاصل کرنا ہر مسلمان پر فرض ہے۔",
            narrator = "Anas ibn Malik (RA)",
            reference = "Sunan Ibn Majah 224",
            grade = "Sahih"
        ),
        HadithEntity(
            id = "riyadussalihin:1408",
            collectionId = "riyadussalihin",
            chapterNumber = 16,
            chapterTitle = "Remembrance of Allah",
            hadithNumber = 1408,
            arabicText = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            englishText = "Two phrases are effortless upon the tongue, weighty upon the scale, and dear to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-Azim.",
            urduText = "دو کلمے زبان پر ہلکے، میزان میں بھاری اور رحمٰن کو بہت پیارے ہیں: سبحان اللہ وبحمدہ، سبحان اللہ العظیم۔",
            narrator = "Abu Hurayrah (RA)",
            reference = "Riyad-us-Saliheen 1408",
            grade = "Sahih"
        )
    )

    fun dailyHadith(dayOfYear: Int): HadithEntity =
        starterHadiths[dayOfYear % starterHadiths.size]
}
