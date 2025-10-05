package devoir1

abstract class Vehicule(
    val immatriculation: String,
    val marque: String,
    val modele: String,
    var kilometrage: Int,
    var disponible: Boolean = true
) {
    open fun afficherDetails() {
        println("Immatriculation: $immatriculation | Marque: $marque | Modèle: $modele | Kilométrage: $kilometrage | Disponible: $disponible")
    }
    fun estDisponible() = disponible
    fun marquerIndisponible() { disponible = false }
    fun marquerDisponible() { disponible = true }
    fun mettreAJourKilometrage(km: Int) { kilometrage = km }
}

class Voiture( immatriculation: String, marque: String, modele: String, kilometrage: Int, disponible: Boolean = true,
               val nombrePortes: Int, val typeCarburant: String):Vehicule(immatriculation, marque, modele, kilometrage, disponible) {
    override fun afficherDetails() {
        println("Voiture | $marque $modele | IMM: $immatriculation | Portes: $nombrePortes" +
                " | Carburant: $typeCarburant | Km: $kilometrage | Disponible: $disponible")
    }
}

class Moto(immatriculation: String,marque: String, modele: String, kilometrage: Int,
           disponible: Boolean = true, val cylindree: Int) : Vehicule(immatriculation, marque, modele, kilometrage, disponible) {
    override fun afficherDetails() {
        println("Moto | $marque $modele | IMM: $immatriculation | Cylindrée: ${cylindree}cc | Km: $kilometrage | Disponible: $disponible")
    }
}

class Conducteur(val nom: String, val prenom: String, val numeroPermis: String) {
    fun afficherDetails() {
        println("Conducteur: $nom $prenom | Permis: $numeroPermis")
    }
}

class Reservation(val vehicule: Vehicule, val conducteur: Conducteur,
                  val dateDebut: String, val dateFin: String,
                  val kilometrageDebut: Int, var kilometrageFin: Int? = null) {
    fun afficherDetails() {
    println("Réservation | Vehicule: ${vehicule.immatriculation} |" +
            " Conducteur: ${conducteur.nom} ${conducteur.prenom} |" +
            " Du: $dateDebut Au: $dateFin | Km départ: $kilometrageDebut |" +
            " Km fin: ${kilometrageFin ?: "non renseigné"}")
}
    fun cloturerReservation(kilometrageRetour: Int) {
        kilometrageFin = kilometrageRetour
        vehicule.mettreAJourKilometrage(kilometrageRetour)
        vehicule.marquerDisponible()
        println("Réservation clôturée pour ${vehicule.immatriculation}. Kilométrage retour : $kilometrageRetour")
    }

}

class VehiculeIndisponibleException(message: String) : Exception(message)
class VehiculeNonTrouveException(message: String) : Exception(message)

class ParcAutomobile {
    val vehicules = mutableListOf<Vehicule>()
    val reservations = mutableListOf<Reservation>()

    fun ajouterVehicule(vehicule: Vehicule) {
        vehicules.add(vehicule)
        println("Véhicule ajouté : ${vehicule.marque} ${vehicule.modele} (IMM: ${vehicule.immatriculation})")
    }

    fun supprimerVehicule(immatriculation: String) {
        val v = vehicules.find { it.immatriculation == immatriculation } ?:
        throw VehiculeNonTrouveException("Véhicule $immatriculation non trouvé.")
        vehicules.remove(v)
        println("Véhicule supprimé : $immatriculation")
    }

    fun reserverVehicule(immatriculation: String, conducteur: Conducteur, dateDebut: String, dateFin: String) {
        val v = vehicules.find { it.immatriculation == immatriculation } ?: throw VehiculeNonTrouveException("Véhicule $immatriculation non trouvé.")
        if (!v.estDisponible()) throw VehiculeIndisponibleException("Le véhicule $immatriculation n'est pas disponible.")
        v.marquerIndisponible()
        val res = Reservation(v, conducteur, dateDebut, dateFin, v.kilometrage)
        reservations.add(res)
        println("Réservation effectuée : ${conducteur.nom} -> ${v.immatriculation} du $dateDebut au $dateFin")
    }

    fun afficherVehiculesDisponibles() {
        val disponibles = vehicules.filter { it.disponible }
        if (disponibles.isEmpty()) println("Aucun véhicule disponible.")
        else {
            println("Véhicules disponibles :")
            disponibles.forEach { it.afficherDetails() }
        }
    }

    fun afficherReservations() {
        if (reservations.isEmpty()) println("Aucune réservation en cours.")
        else {
            println("Reservations en cours :")
            reservations.forEach { it.afficherDetails() }
        }
    }
}

// Exemple de main
fun main() {
    val parc = ParcAutomobile()

    val v1 = Voiture("RZ-123", "Renault", "Clio",
        120000, true, 5, "Essence")
    val v2 = Moto("YM-001", "Yamaha",
        "R1", 10000, true, 1000)
    val v3 = Voiture("RZ-113", "Renault",
        "Clio", 120000, true, 5, "Essence")

    parc.ajouterVehicule(v1)
    parc.ajouterVehicule(v2)
    parc.ajouterVehicule(v3)
    parc.supprimerVehicule("RZ-113")

    val conducteur = Conducteur("Hammad", "Wissal", "P123456")
    conducteur.afficherDetails()

    try {
        parc.reserverVehicule("RZ-123", conducteur, "01/10/2025", "05/10/2025")
    } catch (e: Exception) {
        println("Erreur lors de la réservation : ${e.message}")
    }

    parc.afficherVehiculesDisponibles()
    parc.afficherReservations()


    if (parc.reservations.isNotEmpty()) {
        val res = parc.reservations[0]
        res.cloturerReservation(120045)
    }

    parc.afficherVehiculesDisponibles()
}
