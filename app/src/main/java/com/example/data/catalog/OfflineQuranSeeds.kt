package com.example.data.catalog

import com.example.data.local.AyahEntity

object OfflineQuranSeeds {
    val starterAyahs: List<AyahEntity> = listOf(
        // Surah 1: Al-Fatihah (1..7)
        AyahEntity(
            globalNumber = 1, surahNumber = 1, numberInSurah = 1,
            arabicText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            englishText = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
            urduText = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔",
            juz = 1, page = 1
        ),
        AyahEntity(
            globalNumber = 2, surahNumber = 1, numberInSurah = 2,
            arabicText = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
            englishText = "All praise is due to Allah, Lord of all the worlds.",
            urduText = "سب تعریفیں اللہ ہی کے لیے ہیں جو تمام جہانوں کا پالنے والا ہے۔",
            juz = 1, page = 1
        ),
        AyahEntity(
            globalNumber = 3, surahNumber = 1, numberInSurah = 3,
            arabicText = "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            englishText = "The Entirely Merciful, the Especially Merciful.",
            urduText = "بڑا مہربان، نہایت رحم فرمانے والا۔",
            juz = 1, page = 1
        ),
        AyahEntity(
            globalNumber = 4, surahNumber = 1, numberInSurah = 4,
            arabicText = "مَٰلِكِ يَوْمِ ٱلدِّينِ",
            englishText = "Sovereign Master of the Day of Recompense.",
            urduText = "بدلے کے دن کا مالک۔",
            juz = 1, page = 1
        ),
        AyahEntity(
            globalNumber = 5, surahNumber = 1, numberInSurah = 5,
            arabicText = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            englishText = "You alone we worship, and You alone we ask for help.",
            urduText = "ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد چاہتے ہیں۔",
            juz = 1, page = 1
        ),
        AyahEntity(
            globalNumber = 6, surahNumber = 1, numberInSurah = 6,
            arabicText = "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
            englishText = "Guide us onto the straight path.",
            urduText = "ہمیں سیدھے راستے پر چلا۔",
            juz = 1, page = 1
        ),
        AyahEntity(
            globalNumber = 7, surahNumber = 1, numberInSurah = 7,
            arabicText = "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
            englishText = "The path of those upon whom You have bestowed favor, not of those who earned wrath nor of those who went astray.",
            urduText = "ان لوگوں کا راستہ جن پر تو نے انعام فرمایا، نہ ان کا جن پر غضب ہوا اور نہ گمراہوں کا۔",
            juz = 1, page = 1
        ),

        // Key Verses in Al-Baqarah (Ayat al-Kursi & 2:186 & 2:286)
        AyahEntity(
            globalNumber = 193, surahNumber = 2, numberInSurah = 186,
            arabicText = "وَإِذَا سَأَلَكَ عِبَادِى عَنِّى فَإِنِّى قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ ٱلدَّاعِ إِذَا دَعَانِ",
            englishText = "When My servants ask you about Me, indeed I am near; I answer the call of the supplicant when they call upon Me.",
            urduText = "اور جب میرے بندے آپ سے میرے بارے میں پوچھیں تو میں قریب ہوں، دعا کرنے والے کی دعا قبول کرتا ہوں جب وہ مجھے پکارے۔",
            juz = 2, page = 28
        ),
        AyahEntity(
            globalNumber = 262, surahNumber = 2, numberInSurah = 255,
            arabicText = "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ",
            englishText = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass nothing of His knowledge except what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            urduText = "اللہ کے سوا کوئی معبود نہیں، وہ زندہ ہے اور سب کو تھامنے والا ہے، اسے نہ اونگھ آتی ہے نہ نیند، آسمانوں اور زمین میں جو کچھ ہے سب اسی کا ہے، کون ہے جو اس کی اجازت کے بغیر اس کے ہاں سفارش کر سکے، وہ ان کے آگے اور پیچھے کے تمام حالات جانتا ہے، اور وہ اس کے علم میں سے کسی چیز کا احاطہ نہیں کر سکتے مگر جتنا وہ چاہے، اس کی کرسی آسمانوں اور زمین پر حاوی ہے اور ان دونوں کی حفاظت اسے نہیں تھکاتی، اور وہی سب سے بلند و عظیم ہے۔",
            juz = 3, page = 42
        ),
        AyahEntity(
            globalNumber = 293, surahNumber = 2, numberInSurah = 286,
            arabicText = "لَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            englishText = "Allah does not burden any soul beyond what it can bear.",
            urduText = "اللہ کسی جان پر اس کی طاقت سے بڑھ کر بوجھ نہیں ڈالتا۔",
            juz = 3, page = 49
        ),

        // Ar-Ra'd 13:28
        AyahEntity(
            globalNumber = 1735, surahNumber = 13, numberInSurah = 28,
            arabicText = "ٱلَّذِينَ ءَامَنُوا۟ وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ ٱللَّهِ ۗ أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            englishText = "Those who believe and whose hearts find tranquility in the remembrance of Allah — surely in the remembrance of Allah do hearts find tranquility.",
            urduText = "جو ایمان لائے اور جن کے دل اللہ کے ذکر سے مطمئن ہوتے ہیں، یاد رکھو اللہ ہی کے ذکر سے دلوں کو سکون ملتا ہے۔",
            juz = 13, page = 252
        ),

        // Surah 103: Al-Asr (complete)
        AyahEntity(
            globalNumber = 6177, surahNumber = 103, numberInSurah = 1,
            arabicText = "وَٱلْعَصْرِ",
            englishText = "By time,",
            urduText = "زمانے کی قسم،",
            juz = 30, page = 601
        ),
        AyahEntity(
            globalNumber = 6178, surahNumber = 103, numberInSurah = 2,
            arabicText = "إِنَّ ٱلْإِنسَٰنَ لَفِى خُسْرٍ",
            englishText = "Indeed, mankind is in loss,",
            urduText = "بے شک انسان گھاٹے میں ہے،",
            juz = 30, page = 601
        ),
        AyahEntity(
            globalNumber = 6179, surahNumber = 103, numberInSurah = 3,
            arabicText = "إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّٰلِحَٰتِ وَتَوَاصَوْا۟ بِٱلْحَقِّ وَتَوَاصَوْا۟ بِٱلصَّبْرِ",
            englishText = "Except those who believe, do righteous deeds, and advise one another to truth and advise one another to patience.",
            urduText = "سوائے ان لوگوں کے جو ایمان لائے اور نیک عمل کیے اور ایک دوسرے کو حق اور صبر کی نصیحت کی۔",
            juz = 30, page = 601
        ),

        // Surah 112: Al-Ikhlas (complete)
        AyahEntity(
            globalNumber = 6222, surahNumber = 112, numberInSurah = 1,
            arabicText = "قُلْ هُوَ ٱللَّهُ أَحَدٌ",
            englishText = "Say: He is Allah, the One.",
            urduText = "کہہ دیجیے وہ اللہ ایک ہے۔",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6223, surahNumber = 112, numberInSurah = 2,
            arabicText = "ٱللَّهُ ٱلصَّمَدُ",
            englishText = "Allah, the Eternal Refuge.",
            urduText = "اللہ بے نیاز ہے۔",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6224, surahNumber = 112, numberInSurah = 3,
            arabicText = "لَمْ يَلِدْ وَلَمْ يُولَدْ",
            englishText = "He neither begets nor is born,",
            urduText = "نہ اس نے کسی کو جنا اور نہ وہ جنا گیا،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6225, surahNumber = 112, numberInSurah = 4,
            arabicText = "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌ",
            englishText = "Nor is there to Him any equivalent.",
            urduText = "اور اس کا کوئی ہمسر نہیں۔",
            juz = 30, page = 604
        ),

        // Surah 113: Al-Falaq (complete)
        AyahEntity(
            globalNumber = 6226, surahNumber = 113, numberInSurah = 1,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ",
            englishText = "Say: I seek refuge in the Lord of daybreak,",
            urduText = "کہہ دیجیے میں صبح کے رب کی پناہ مانگتا ہوں،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6227, surahNumber = 113, numberInSurah = 2,
            arabicText = "مِن شَرِّ مَا خَلَقَ",
            englishText = "From the evil of that which He created,",
            urduText = "ہر مخلوق کے شر سے،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6228, surahNumber = 113, numberInSurah = 3,
            arabicText = "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
            englishText = "And from the evil of darkness when it settles,",
            urduText = "اور اندھیری رات کے شر سے جب وہ چھا جائے،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6229, surahNumber = 113, numberInSurah = 4,
            arabicText = "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ",
            englishText = "And from the evil of the blowers in knots,",
            urduText = "اور گرہوں میں پھونکنے والیوں کے شر سے،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6230, surahNumber = 113, numberInSurah = 5,
            arabicText = "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            englishText = "And from the evil of an envier when he envies.",
            urduText = "اور حسد کرنے والے کے شر سے جب وہ حسد کرے۔",
            juz = 30, page = 604
        ),

        // Surah 114: An-Nas (complete)
        AyahEntity(
            globalNumber = 6231, surahNumber = 114, numberInSurah = 1,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ",
            englishText = "Say: I seek refuge in the Lord of mankind,",
            urduText = "کہہ دیجیے میں لوگوں کے رب کی پناہ مانگتا ہوں،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6232, surahNumber = 114, numberInSurah = 2,
            arabicText = "مَلِكِ ٱلنَّاسِ",
            englishText = "The Sovereign of mankind,",
            urduText = "لوگوں کے بادشاہ،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6233, surahNumber = 114, numberInSurah = 3,
            arabicText = "إِلَٰهِ ٱلنَّاسِ",
            englishText = "The God of mankind,",
            urduText = "لوگوں کے معبود،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6234, surahNumber = 114, numberInSurah = 4,
            arabicText = "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ",
            englishText = "From the evil of the retreating whisperer,",
            urduText = "وسوسہ ڈالنے والے پیچھے ہٹ جانے والے کے شر سے،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6235, surahNumber = 114, numberInSurah = 5,
            arabicText = "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ",
            englishText = "Who whispers into the breasts of mankind,",
            urduText = "جو لوگوں کے سینوں میں وسوسہ ڈالتا ہے،",
            juz = 30, page = 604
        ),
        AyahEntity(
            globalNumber = 6236, surahNumber = 114, numberInSurah = 6,
            arabicText = "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ",
            englishText = "From among the jinn and mankind.",
            urduText = "جنوں اور انسانوں میں سے۔",
            juz = 30, page = 604
        )
    )

    fun dailyAyah(dayOfYear: Int): AyahEntity {
        val featured = starterAyahs.filter { it.surahNumber in listOf(1, 2, 13, 103, 112) }
        return featured[dayOfYear % featured.size]
    }
}
