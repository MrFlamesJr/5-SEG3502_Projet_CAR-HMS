package seg3502.carhms.domain.hikers.repositories

import seg3502.carhms.domain.hikers.entities.Hiker

// TODO point 6 : renommer ou ajouter des recherches selon les diagrammes de séquence
interface HikerRepository {
    fun save(hiker: Hiker): Hiker
    fun find(id: String): Hiker?

    // register : courriel déjà utilisé
    fun findByEmail(email: String): Hiker?
}
