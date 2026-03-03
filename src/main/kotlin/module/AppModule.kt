package org.delcom.module

import org.delcom.repositories.IPlantRepository
import org.delcom.repositories.PlantRepository
import org.delcom.repositories.IMountainRepository
import org.delcom.repositories.MountainRepository
import org.delcom.services.PlantService
import org.delcom.services.ProfileService
import org.delcom.services.MountainService
import org.koin.dsl.module

val appModule = module {

    // =========================
    // Plant
    // =========================
    single<IPlantRepository> {
        PlantRepository()
    }

    single {
        PlantService(get())
    }

    // =========================
    // Mountain
    // =========================
    single<IMountainRepository> {
        MountainRepository()
    }

    single {
        MountainService(get())
    }

    // =========================
    // Profile
    // =========================
    single {
        ProfileService()
    }
}