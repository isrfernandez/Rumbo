package app.rumbo.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    /** Reloj del sistema en la zona horaria del móvil. En tests se sustituye por uno fijo. */
    @Provides
    fun provideClock(): Clock = Clock.systemDefaultZone()
}
