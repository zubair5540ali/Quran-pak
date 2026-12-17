package com.example.data.catalog

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val urdu: String,
    val reference: String,
    val repeatTarget: Int = 1
)

data class TasbeehPreset(
    val id: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val englishMeaning: String,
    val defaultTarget: Int
)

object DuasAzkarCatalog {
    val categories: List<String> = listOf(
        "Morning Azkar",
        "Evening Azkar",
        "After Prayer Azkar",
        "Sleeping Duas",
        "Waking Duas",
        "Travel Duas",
        "Daily Masnoon Duas",
        "Verified Supplications"
    )

    val duas: List<DuaItem> = listOf(
        // Morning Azkar
        DuaItem(
            id = "morning_1",
            category = "Morning Azkar",
            title = "Morning Praise & Sovereignty",
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Asbahna wa asbahal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamdu wa huwa 'ala kulli shay'in qadir",
            english = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner; to Him belongs all sovereignty and praise, and He is over all things omnipotent.",
            urdu = "ہم نے صبح کی اور اللہ کے ملک نے صبح کی، اور تمام تعریف اللہ کے لیے ہے، اللہ کے سوا کوئی معبود نہیں وہ اکیلا ہے اس کا کوئی شریک نہیں، اسی کے لیے بادشاہت اور اسی کے لیے تعریف ہے اور وہ ہر چیز پر قادر ہے۔",
            reference = "Sahih Muslim 2723",
            repeatTarget = 1
        ),
        DuaItem(
            id = "morning_2",
            category = "Morning Azkar",
            title = "Sayyid al-Istighfar (Master Supplication for Forgiveness)",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka, wa ana 'ala 'ahdika wa wa'dika mastata'tu, a'udhu bika min sharri ma sana'tu, abu'u laka bini'matika 'alayya, wa abu'u bidhanbi faghfir li fa'innahu la yaghfirudh-dhunuba illa Anta",
            english = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant, and I abide to Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your favor upon me and I acknowledge my sin, so forgive me, for verily none can forgive sins except You.",
            urdu = "اے اللہ! تو میرا رب ہے، تیرے سوا کوئی معبود نہیں، تو نے مجھے پیدا کیا اور میں تیرا بندہ ہوں، اور میں اپنی طاقت کے مطابق تیرے عہد اور وعدے پر قائم ہوں، میں اپنے کیے کے شر سے تیری پناہ مانگتا ہوں، مجھ پر تیری نعمتوں کا اقرار کرتا ہوں اور اپنے گناہ کا اقرار کرتا ہوں، پس مجھے بخش دے کیونکہ تیرے سوا گناہ کوئی نہیں بخشتا۔",
            reference = "Sahih al-Bukhari 6306",
            repeatTarget = 1
        ),
        DuaItem(
            id = "morning_3",
            category = "Morning Azkar",
            title = "Sufficiency in Allah",
            arabic = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            transliteration = "Hasbiyallahu la ilaha illa Huwa, 'alayhi tawakkaltu wa Huwa Rabbul-'Arshil-'Azim",
            english = "Allah is sufficient for me. There is no deity worthy of worship except Him. In Him I put my trust, and He is the Lord of the Mighty Throne.",
            urdu = "میرے لیے اللہ کافی ہے، اس کے سوا کوئی معبود نہیں، اسی پر میں نے بھروسہ کیا اور وہ عرش عظیم کا مالک ہے۔",
            reference = "Quran 9:129 • Sunan Abi Dawud 5081",
            repeatTarget = 7
        ),

        // Evening Azkar
        DuaItem(
            id = "evening_1",
            category = "Evening Azkar",
            title = "Evening Praise & Sovereignty",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Amsayna wa amsal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamdu wa huwa 'ala kulli shay'in qadir",
            english = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone, without partner; to Him belongs all sovereignty and praise, and He is over all things omnipotent.",
            urdu = "ہم نے شام کی اور اللہ کے ملک نے شام کی، اور تمام تعریف اللہ کے لیے ہے، اس کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اسی کی بادشاہت اور تعریف ہے اور وہ ہر چیز پر قادر ہے۔",
            reference = "Sahih Muslim 2723",
            repeatTarget = 1
        ),
        DuaItem(
            id = "evening_2",
            category = "Evening Azkar",
            title = "Protection in the Evening",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'as-mihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim",
            english = "In the name of Allah with whose name nothing on earth or in the heavens can cause harm, and He is the All-Hearing, the All-Knowing.",
            urdu = "اللہ کے نام کے ساتھ، جس کے نام کی برکت سے زمین و آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی، اور وہ خوب سننے والا، سب کچھ جاننے والا ہے۔",
            reference = "Sunan Abi Dawud 5088 • Jami` at-Tirmidhi 3388",
            repeatTarget = 3
        ),

        // After Prayer Azkar
        DuaItem(
            id = "after_prayer_1",
            category = "After Prayer Azkar",
            title = "Seeking Forgiveness & Peace After Salah",
            arabic = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            transliteration = "Astaghfirullah (3x). Allahumma Antas-Salam wa minkas-salam, tabarakta ya Dhal-Jalali wal-Ikram",
            english = "I seek forgiveness from Allah (three times). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
            urdu = "میں اللہ سے بخشش مانگتا ہوں (تین بار)۔ اے اللہ! تو سلامتی والا ہے اور تیری ہی طرف سے سلامتی ہے، تو بابرکت ہے اے عظمت و بزرگی والے۔",
            reference = "Sahih Muslim 591",
            repeatTarget = 3
        ),
        DuaItem(
            id = "after_prayer_2",
            category = "After Prayer Azkar",
            title = "Tasbih Fatimah After Obligatory Prayer",
            arabic = "سُبْحَانَ اللَّهِ (33) • الْحَمْدُ لِلَّهِ (33) • اللَّهُ أَكْبَرُ (33)",
            transliteration = "SubhanAllah (33x), Alhamdulillah (33x), Allahu Akbar (33x)",
            english = "Glory be to Allah (33 times), All praise is for Allah (33 times), Allah is the Greatest (33 times).",
            urdu = "سبحان اللہ (33 بار)، الحمد للہ (33 بار)، اللہ اکبر (33 بار)۔",
            reference = "Sahih Muslim 597",
            repeatTarget = 33
        ),

        // Sleeping Duas
        DuaItem(
            id = "sleep_1",
            category = "Sleeping Duas",
            title = "Before Going to Sleep",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya",
            english = "In Your name, O Allah, I die and I live.",
            urdu = "اے اللہ! تیرے ہی نام کے ساتھ میں مرتا ہوں (سوتا ہوں) اور زندہ ہوتا ہوں (جاگتا ہوں)۔",
            reference = "Sahih al-Bukhari 6324",
            repeatTarget = 1
        ),
        DuaItem(
            id = "sleep_2",
            category = "Sleeping Duas",
            title = "Entrusting One's Soul to Allah",
            arabic = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            transliteration = "Bismika Rabbi wada'tu janbi, wa bika arfa'uhu, fa'in amsakta nafsi farhamha, wa in arsaltaha fahfazha bima tahfazu bihi 'ibadakas-salihin",
            english = "In Your name, my Lord, I lie down and in Your name I rise. If You should take my soul, then have mercy upon it, and if You should return it, then protect it as You protect Your righteous servants.",
            urdu = "اے میرے رب! تیرے ہی نام سے میں نے اپنا پہلو رکھا اور تیرے ہی نام سے اٹھاؤں گا، پس اگر تو میری جان روک لے تو اس پر رحم فرما اور اگر چھوڑ دے تو اس کی اس طرح حفاظت فرما جس طرح تو اپنے نیک بندوں کی حفاظت فرماتا ہے۔",
            reference = "Sahih al-Bukhari 6320 • Sahih Muslim 2714",
            repeatTarget = 1
        ),

        // Waking Duas
        DuaItem(
            id = "wake_1",
            category = "Waking Duas",
            title = "Upon Waking Up",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "Alhamdu lillahil-ladhi ahyana ba'da ma amatana wa ilayhin-nushur",
            english = "All praise is for Allah who gave us life after having taken it from us, and unto Him is the resurrection.",
            urdu = "تمام تعریفیں اس اللہ کے لیے ہیں جس نے ہمیں موت (نیند) دینے کے بعد دوبارہ زندگی بخشی اور اسی کی طرف لوٹ کر جانا ہے۔",
            reference = "Sahih al-Bukhari 6312",
            repeatTarget = 1
        ),

        // Travel Duas
        DuaItem(
            id = "travel_1",
            category = "Travel Duas",
            title = "Dua When Beginning a Journey",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            transliteration = "Subhanal-ladhi sakhkhara lana hadha wa ma kunna lahu muqrinin, wa inna ila Rabbina lamunqalibun",
            english = "Glory to Him who has subjected this to us, and we could never have it by our efforts. And surely, to our Lord we shall return.",
            urdu = "پاک ہے وہ ذات جس نے اسے ہمارے تابع کر دیا حالانکہ ہم اسے قابو میں لانے والے نہ تھے، اور بے شک ہم اپنے رب کی طرف لوٹ کر جانے والے ہیں۔",
            reference = "Quran 43:13–14 • Sahih Muslim 1342",
            repeatTarget = 1
        ),

        // Daily Masnoon Duas
        DuaItem(
            id = "masnoon_1",
            category = "Daily Masnoon Duas",
            title = "Leaving the Home",
            arabic = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Bismillahi, tawakkaltu 'alallahi, wa la hawla wa la quwwata illa billah",
            english = "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            urdu = "اللہ کے نام سے، میں نے اللہ پر بھروسہ کیا، اور نیکی کرنے کی طاقت اور برائی سے بچنے کی قوت صرف اللہ ہی کی طرف سے ہے۔",
            reference = "Sunan Abi Dawud 5095 • Jami` at-Tirmidhi 3426",
            repeatTarget = 1
        ),
        DuaItem(
            id = "masnoon_2",
            category = "Daily Masnoon Duas",
            title = "Before Eating",
            arabic = "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ",
            transliteration = "Bismillahi wa 'ala barakatillah",
            english = "In the name of Allah and with the blessings of Allah.",
            urdu = "اللہ کے نام سے اور اللہ کی برکت کے ساتھ۔",
            reference = "Sahih al-Bukhari 5376",
            repeatTarget = 1
        ),
        DuaItem(
            id = "masnoon_3",
            category = "Daily Masnoon Duas",
            title = "Seeking Beneficial Knowledge",
            arabic = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma",
            english = "My Lord, increase me in knowledge.",
            urdu = "اے میرے رب! میرے علم میں اضافہ فرما۔",
            reference = "Quran 20:114",
            repeatTarget = 1
        ),

        // Verified Supplications
        DuaItem(
            id = "supplication_1",
            category = "Verified Supplications",
            title = "Good in Both Worlds (Rabbana Atina)",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar",
            english = "Our Lord, give us in this world that which is good and in the Hereafter that which is good, and protect us from the punishment of the Fire.",
            urdu = "اے ہمارے رب! ہمیں دنیا میں بھلائی عطا فرما اور آخرت میں بھی بھلائی عطا فرما اور ہمیں آگ کے عذاب سے بچا۔",
            reference = "Quran 2:201 • Sahih al-Bukhari 6389",
            repeatTarget = 1
        ),
        DuaItem(
            id = "supplication_2",
            category = "Verified Supplications",
            title = "Dua for Parents",
            arabic = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            transliteration = "Rabbir-hamhuma kama rabbayani saghira",
            english = "My Lord, have mercy upon them as they brought me up when I was small.",
            urdu = "اے میرے رب! ان دونوں پر رحم فرما جیسا کہ انہوں نے بچپن میں میری پرورش کی۔",
            reference = "Quran 17:24",
            repeatTarget = 1
        )
    )

    val tasbeehPresets: List<TasbeehPreset> = listOf(
        TasbeehPreset("subhanallah", "SubhanAllah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah", 33),
        TasbeehPreset("alhamdulillah", "Alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise belongs to Allah", 33),
        TasbeehPreset("allahuakbar", "Allahu Akbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", 34),
        TasbeehPreset("astaghfirullah", "Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", 100),
        TasbeehPreset("tahlil", "La ilaha illallah", "لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illallah", "There is no deity worthy of worship except Allah", 100),
        TasbeehPreset("salawat", "Durood / Salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Allahumma salli 'ala Muhammad", "O Allah, send peace and blessings upon Muhammad", 100)
    )
}
