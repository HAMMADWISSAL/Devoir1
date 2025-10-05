package devoir1

open class Personne(val nom: String, val prenom: String, val email: String) {
    fun afficherInfos() {
        println("Nom: $nom, Prénom: $prenom, Email: $email")
    }
}
class Utilisateur(val idUtilisateur: Int, nom: String, prenom: String, email: String) : Personne(nom, prenom, email) {
    val emprunts = mutableListOf<Emprunt>()
    fun emprunterLivre(livre: Livre, dateEmprunt: String) {
        if (livre.disponiblePourEmprunt()) {
            val emprunt = Emprunt(this, livre, dateEmprunt)
            emprunts.add(emprunt)
            livre.mettreAJourStock(livre.nombreExemplaires - 1)
            println("Emprunt effectué: ${this.nom} ${this.prenom} -> '${livre.titre}' le $dateEmprunt")
        } else {
            println("Impossible d'emprunter '${livre.titre}' : aucun exemplaire disponible.")
        }
    }
    fun afficherEmprunts() {
        if (emprunts.isEmpty()) {
            println("Aucun emprunt pour $nom $prenom")
        } else {
            emprunts.forEach { it.afficherDetails() }
        }
    }
}
class Livre(var titre: String, var auteur: String, var isbn: String, var nombreExemplaires: Int) {
    fun afficherDetails() {
        println("Titre: $titre\nAuteur: $auteur\nISBN: $isbn\nExemplaires: $nombreExemplaires")
    }
    fun disponiblePourEmprunt() = nombreExemplaires > 0
    fun mettreAJourStock(nouveauStock: Int) { nombreExemplaires = nouveauStock }
}

class Emprunt(val utilisateur: Utilisateur, val livre: Livre, val dateEmprunt: String, var dateRetour: String? = null) {
    fun afficherDetails() {
        println("Utilisateur: ${utilisateur.nom} ${utilisateur.prenom} | Livre: ${livre.titre} | Emprunt: $dateEmprunt | Retour: ${dateRetour ?: "non retourné"}")
    }
    fun retournerLivre(dateRetour: String) {
        if (this.dateRetour == null) {
            this.dateRetour = dateRetour
            livre.mettreAJourStock(livre.nombreExemplaires + 1)
            println("Livre '${livre.titre}' retourné le $dateRetour")
        } else {
            println("Ce livre a déjà été retourné le ${this.dateRetour}")
        }
    }
}

abstract class GestionBibliotheque {
    val utilisateurs = mutableListOf<Utilisateur>()
    val livres = mutableListOf<Livre>()
    abstract fun ajouterUtilisateur(utilisateur: Utilisateur)
    abstract fun ajouterLivre(livre: Livre)
    abstract fun afficherTousLesLivres()
}

class Bibliotheque : GestionBibliotheque() {
    override fun ajouterUtilisateur(utilisateur: Utilisateur) {
        utilisateurs.add(utilisateur)
        println("Utilisateur ajouté : ${utilisateur.nom} ${utilisateur.prenom} (ID: ${utilisateur.idUtilisateur})")
    }
    override fun ajouterLivre(livre: Livre) {
        livres.add(livre)
        println("Livre ajouté : '${livre.titre}'")
    }
    override fun afficherTousLesLivres() {
        if (livres.isEmpty()) println("Aucun livre dans la bibliothèque.")
        else livres.forEach { it.afficherDetails() }
    }
    fun rechercherLivreParTitre(titre: String): Livre? = livres.find { it.titre.equals(titre, ignoreCase = true) }
}

// Exemple de main pour tester
fun main() {
    val biblio = Bibliotheque()

    val livre1 = Livre("Kotlin pour débutants", "Auteur A", "ISBN123", 3)
    val livre2 = Livre("Structures de données", "Auteur B", "ISBN456", 1)
    val livre3 = Livre("Algorithmes", "Auteur C", "ISBN789", 0)

    val user1 = Utilisateur(1, "Hammad", "Wissal", "wissal@example.com")
    val user2 = Utilisateur(2, "Maaz", "anass", "anass@example.com")

    biblio.ajouterLivre(livre1)
    biblio.ajouterLivre(livre2)
    biblio.ajouterLivre(livre3)
    println("-------------------------------------------------")
    biblio.ajouterUtilisateur(user1)
    biblio.ajouterUtilisateur(user2)
    println("-------------------------------------------------")
    user1.emprunterLivre(livre1, "01/10/2025")
    user2.emprunterLivre(livre3, "02/10/2025")

    println("-------------------------------------------------")
    user1.afficherEmprunts()
    println("-------------------------------------------------")
    // Recherche
    val found = biblio.rechercherLivreParTitre("Kotlin pour débutants")
    println("Recherche: ${found?.titre ?: "Livre non trouvé"}")
    println("-------------------------------------------------")
    biblio.afficherTousLesLivres()
}
