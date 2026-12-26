package com.example.a216383_nuqmanhakim_drjai_project2

import android.app.Application
import com.example.a216383_nuqmanhakim_drjai_project2.data.AduanDatabase
import com.example.a216383_nuqmanhakim_drjai_project2.data.AduanRepository

class WhistleApplication : Application() {
    val database by lazy { AduanDatabase.getDatabase(this) }
    val repository by lazy { AduanRepository(database.aduanDao()) }
}
