package com.example.a216383_nuqmanhakim_drjai_project2.data

import com.example.a216383_nuqmanhakim_drjai_project2.Aduan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AduanRepository(private val aduanDao: AduanDao) {

    val allReports: Flow<List<Aduan>> = aduanDao.getAllAduan().map { entities ->
        entities.map { it.toDomainModel() }
    }

    suspend fun insert(aduan: Aduan) {
        aduanDao.insert(aduan.toEntity()) //Convert from UI model to Database model
    }

    suspend fun update(aduan: Aduan) {
        aduanDao.update(aduan.toEntity())
    }

    suspend fun delete(aduan: Aduan) {
        aduanDao.delete(aduan.toEntity())
    }

    suspend fun deleteAll() {
        aduanDao.deleteAll()
    }
}
