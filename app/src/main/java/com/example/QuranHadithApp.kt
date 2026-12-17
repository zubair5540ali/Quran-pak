package com.example

import android.app.Application
import com.example.audio.QuranAudioController
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.NetworkClient
import com.example.data.repository.HadithRepository
import com.example.data.repository.LibraryRepository
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: AppDatabase = AppDatabase.getInstance(application)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application)
    val quranRepository: QuranRepository = QuranRepository(
        quranDao = database.quranDao(),
        quranApi = NetworkClient.quranApi
    )
    val hadithRepository: HadithRepository = HadithRepository(
        hadithDao = database.hadithDao(),
        hadithApi = NetworkClient.hadithApi
    )
    val libraryRepository: LibraryRepository = LibraryRepository(
        context = application,
        userLibraryDao = database.userLibraryDao(),
        spiritualDao = database.spiritualDao(),
        audioLibraryDao = database.audioLibraryDao(),
        okHttpClient = NetworkClient.okHttpClient
    )
    val audioController: QuranAudioController = QuranAudioController(
        context = application,
        libraryRepository = libraryRepository
    )
}

class QuranHadithApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.quranRepository.ensureSeeded()
            container.hadithRepository.ensureSeeded()
            container.libraryRepository.ensureTasbeehInitialized()
        }
    }
}
