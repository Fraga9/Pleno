package com.example.pleno.data.mapper

import com.example.pleno.data.local.entity.DailyCheckEntity
import com.example.pleno.data.local.entity.WaterLogEntity
import com.example.pleno.domain.model.DailyCheck
import com.example.pleno.domain.model.WaterLog

// ========== DailyCheck Mappers ==========

fun DailyCheckEntity.toDomain(): DailyCheck {
    return DailyCheck(
        date = date,
        creatineTaken = creatineTaken,
        sleepCompleted = sleepCompleted,
        lastUpdated = lastUpdated
    )
}

fun DailyCheck.toEntity(): DailyCheckEntity {
    return DailyCheckEntity(
        date = date,
        creatineTaken = creatineTaken,
        sleepCompleted = sleepCompleted,
        lastUpdated = lastUpdated
    )
}

// ========== WaterLog Mappers ==========

fun WaterLogEntity.toDomain(): WaterLog {
    return WaterLog(
        id = id,
        date = date,
        amountMl = amountMl,
        timestamp = timestamp
    )
}

fun WaterLog.toEntity(): WaterLogEntity {
    return WaterLogEntity(
        id = id,
        date = date,
        amountMl = amountMl,
        timestamp = timestamp
    )
}
