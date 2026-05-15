package com.mindmatrix.nallanudi.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.mindmatrix.nallanudi.data.local.NallaNudiDao
import com.mindmatrix.nallanudi.data.local.NallaNudiDatabase
import com.mindmatrix.nallanudi.data.preferences.PreferencesRepositoryImpl
import com.mindmatrix.nallanudi.data.remote.gemini.GeminiApiService
import com.mindmatrix.nallanudi.data.repository.AuthRepositoryImpl
import com.mindmatrix.nallanudi.data.repository.CloudRepositoryImpl
import com.mindmatrix.nallanudi.data.repository.DictionaryRepositoryImpl
import com.mindmatrix.nallanudi.data.repository.GeminiRepositoryImpl
import com.mindmatrix.nallanudi.domain.repository.AuthRepository
import com.mindmatrix.nallanudi.domain.repository.CloudRepository
import com.mindmatrix.nallanudi.domain.repository.DictionaryRepository
import com.mindmatrix.nallanudi.domain.repository.GeminiRepository
import com.mindmatrix.nallanudi.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NallaNudiDatabase =
        Room.databaseBuilder(context, NallaNudiDatabase::class.java, "nalla_nudi.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideDao(database: NallaNudiDatabase): NallaNudiDao = database.dao()
    @Provides @Singleton fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    @Provides @Singleton fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides @Singleton
    fun provideGeminiService(): GeminiApiService {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()
        return Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(GeminiApiService::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindModule {
    @Binds @Singleton abstract fun bindAuth(impl: AuthRepositoryImpl): AuthRepository
    @Binds @Singleton abstract fun bindDictionary(impl: DictionaryRepositoryImpl): DictionaryRepository
    @Binds @Singleton abstract fun bindCloud(impl: CloudRepositoryImpl): CloudRepository
    @Binds @Singleton abstract fun bindGemini(impl: GeminiRepositoryImpl): GeminiRepository
    @Binds @Singleton abstract fun bindPrefs(impl: PreferencesRepositoryImpl): PreferencesRepository
}
