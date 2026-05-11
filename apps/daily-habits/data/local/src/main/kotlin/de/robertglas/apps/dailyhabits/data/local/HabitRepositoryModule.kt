package de.robertglas.apps.dailyhabits.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import de.robertglas.apps.dailyhabits.data.repository.HabitRepository
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "daily_habits_prefs")

@Module
@InstallIn(SingletonComponent::class)
abstract class HabitRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: RoomHabitRepository): HabitRepository

    companion object {
        @Provides
        @Singleton
        fun provideHabitDatabase(@ApplicationContext context: Context): HabitDatabase =
            Room.databaseBuilder(context, HabitDatabase::class.java, "habits.db").build()

        @Provides
        fun provideHabitDao(db: HabitDatabase): HabitDao = db.habitDao()

        @Provides
        @Singleton
        fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.dataStore
    }
}
