package com.example.a216383_nuqmanhakim_drjai_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.a216383_nuqmanhakim_drjai_project2.Aduan

@Entity(tableName = "aduan_table")
data class AduanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val officer: String = "",
    val badge: String = "",
    val location: String = "",
    val amount: String = "",
    val agency: String = ""
)

fun AduanEntity.toDomainModel(): Aduan {
    return Aduan(
        id = id,
        officer = officer,
        badge = badge,
        location = location,
        amount = amount,
        agency = agency
    )
}

fun Aduan.toEntity(): AduanEntity {
    return AduanEntity(
        id = id,
        officer = officer,
        badge = badge,
        location = location,
        amount = amount,
        agency = agency
    )
}
