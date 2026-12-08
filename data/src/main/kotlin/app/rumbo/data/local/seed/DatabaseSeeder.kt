package app.rumbo.data.local.seed

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import app.rumbo.data.local.RumboDatabase
import javax.inject.Provider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Precarga el catálogo de bebidas y los hitos la primera vez que se crea la base de datos. */
class DatabaseSeeder(
    private val database: Provider<RumboDatabase>,
) : RoomDatabase.Callback() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        scope.launch {
            val rumbo = database.get()
            rumbo.drinkTypeDao().insertAll(DefaultCatalog.drinks)
            rumbo.milestoneDao().insertAll(DefaultMilestones.all)
        }
    }
}
