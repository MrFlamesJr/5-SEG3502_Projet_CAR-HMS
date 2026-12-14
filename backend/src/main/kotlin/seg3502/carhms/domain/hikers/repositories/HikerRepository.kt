package seg3502.carhms.domain.hikers.repositories

import seg3502.carhms.domain.hikers.entities.Hiker

interface HikerRepository {
    fun save(hiker: Hiker): Hiker
    fun find(id: String): Hiker?

    // register : courriel déjà utilisé
    fun findByEmail(email: String): Hiker?

    // liste des randonneurs pour l'administrateur
    fun findAll(): List<Hiker>
}
