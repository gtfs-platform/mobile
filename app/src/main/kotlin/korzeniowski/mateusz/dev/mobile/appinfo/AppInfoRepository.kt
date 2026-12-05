package korzeniowski.mateusz.dev.mobile.appinfo

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/** What the app knows about itself. */
interface AppInfoRepository {
    suspend fun versionName(): String
}

class PackageAppInfoRepository @Inject constructor(@param:ApplicationContext private val context: Context) :
    AppInfoRepository {
    override suspend fun versionName(): String =
        requireNotNull(context.packageManager.getPackageInfo(context.packageName, 0).versionName)
}

@Module
@InstallIn(SingletonComponent::class)
interface AppInfoModule {
    @Binds
    fun appInfoRepository(repository: PackageAppInfoRepository): AppInfoRepository
}
