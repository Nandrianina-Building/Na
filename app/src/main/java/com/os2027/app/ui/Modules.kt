package com.os2027.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

/** Décrit un module « liste » : quels champs de l'élément générique il utilise et comment il les nomme. */
data class ModuleDef(
    val key: String,
    val title: String,
    val hint: String,
    val icon: ImageVector,
    val itemName: String,
    val titleLabel: String = "Titre",
    val subtitleLabel: String? = null,
    val categoryLabel: String = "Catégorie",
    val categories: List<String> = emptyList(),
    val statusLabel: String = "Statut",
    val statuses: List<String> = emptyList(),
    val dayLabel: String? = null,
    val endDayLabel: String? = null,
    val amountLabel: String? = null,
    val amountIsMoney: Boolean = true,
    val linkLabel: String? = null,
    val extraLabel: String? = null,
    val notesLabel: String = "Notes",
    val favoriteLabel: String? = null,
    val infoBanner: String? = null
)

val MODULES: List<ModuleDef> = listOf(
    ModuleDef(
        "edu", "Études", "Matières, cours, examens, notes", Icons.Rounded.School, "élément d'étude",
        titleLabel = "Intitulé", subtitleLabel = "Établissement ou matière",
        categories = listOf("Établissement", "Formation", "Matière", "Cours", "Examen", "Devoir", "Note", "Livre", "Certification", "Compétence à acquérir"),
        statuses = listOf("À faire", "En cours", "Terminé", "Abandonné"),
        dayLabel = "Date", endDayLabel = "Date limite", amountLabel = "Heures d'étude", amountIsMoney = false,
        linkLabel = "Lien ou ressource", extraLabel = "Note ou résultat"
    ),
    ModuleDef(
        "fortytwo", "42 Network", "Projets, XP, examens, campus", Icons.Rounded.Terminal, "élément 42",
        titleLabel = "Nom", subtitleLabel = "Difficulté ou niveau",
        categories = listOf("Parcours", "Projet obligatoire", "Projet facultatif", "Examen", "Évaluation", "Événement campus", "Camarade", "Objectif hebdomadaire"),
        statuses = listOf("À faire", "En cours", "Terminé", "Validé", "Échoué", "Abandonné"),
        dayLabel = "Date de début ou de rentrée", endDayLabel = "Date limite", amountLabel = "XP", amountIsMoney = false,
        linkLabel = "Dépôt GitHub", extraLabel = "Résultat",
        infoBanner = "La date de rentrée peut rester vide : renseignez-la quand elle est connue."
    ),
    ModuleDef(
        "career", "Carrière", "Candidatures, entretiens, expériences", Icons.Rounded.Work, "élément de carrière",
        titleLabel = "Poste ou intitulé", subtitleLabel = "Entreprise",
        categories = listOf("Candidature", "Entreprise", "Entretien", "Stage ou contrat", "Freelance", "CV ou portfolio"),
        statuses = listOf("À envoyer", "Envoyée", "Entretien", "Offre reçue", "Acceptée", "Refusée"),
        dayLabel = "Date d'envoi ou d'entretien", endDayLabel = "Date de relance", amountLabel = "Revenu ou salaire visé",
        linkLabel = "Lien (offre, portfolio)", extraLabel = "Contact", notesLabel = "Notes et motif de refus"
    ),
    ModuleDef(
        "dev", "Atelier dev", "Technologies, snippets, commandes", Icons.Rounded.Code, "ressource technique",
        titleLabel = "Nom", subtitleLabel = "Langage ou outil",
        categories = listOf("Technologie", "Snippet", "Note technique", "Commande utile", "Erreur fréquente", "Tutoriel", "Exercice"),
        statuses = listOf("À apprendre", "En cours", "Maîtrisé"), statusLabel = "Niveau",
        linkLabel = "Lien", notesLabel = "Contenu (code, explication)"
    ),
    ModuleDef(
        "contacts", "Contacts", "Famille, amis, collègues", Icons.Rounded.People, "contact",
        titleLabel = "Nom", subtitleLabel = "Téléphone ou e-mail",
        categories = listOf("Famille", "Ami", "Camarade", "Professionnel", "Collaborateur", "Association"),
        dayLabel = "Anniversaire", extraLabel = "Organisation", favoriteLabel = "Personne à contacter bientôt"
    ),
    ModuleDef(
        "health", "Santé", "Sport, sommeil, rendez-vous, suivi", Icons.Rounded.Favorite, "suivi santé",
        titleLabel = "Intitulé", subtitleLabel = "Valeur ou durée",
        categories = listOf("Séance de sport", "Sommeil", "Hydratation", "Alimentation", "Rendez-vous médical", "Examen", "Vaccination", "Traitement", "Allergie", "Autre"),
        dayLabel = "Date", extraLabel = "Praticien ou lieu", notesLabel = "Résultat ou détail",
        infoBanner = "Données privées, stockées uniquement sur ce téléphone. Ce suivi ne remplace pas un professionnel de santé."
    ),
    ModuleDef(
        "assets", "Mes biens", "Inventaire, garanties, prêts", Icons.Rounded.Inventory2, "bien",
        titleLabel = "Nom", subtitleLabel = "Marque et modèle",
        categories = listOf("Informatique", "Téléphonie", "Électronique", "Mobilier", "Vêtements", "Livres", "Accessoires", "Équipement"),
        statuses = listOf("En ma possession", "Prêté", "Emprunté", "Vendu", "Perdu", "À réparer"),
        dayLabel = "Date d'achat", endDayLabel = "Fin de garantie", amountLabel = "Prix d'achat",
        extraLabel = "Numéro de série", notesLabel = "Réparations, valeur estimée"
    ),
    ModuleDef(
        "home", "Logement", "Factures, entretien, ménage", Icons.Rounded.Home, "élément de logement",
        titleLabel = "Intitulé", subtitleLabel = "Fournisseur",
        categories = listOf("Eau", "Électricité", "Internet", "Loyer", "Entretien", "Réparation", "Équipement", "Tâche ménagère", "Document"),
        statuses = listOf("À faire ou à payer", "Fait ou payé"),
        dayLabel = "Date de paiement ou d'échéance", amountLabel = "Montant"
    ),
    ModuleDef(
        "digital", "Vie numérique", "Comptes, domaines, abonnements", Icons.Rounded.Language, "élément numérique",
        titleLabel = "Nom du service", subtitleLabel = "Identifiant ou adresse",
        categories = listOf("E-mail", "Compte", "Réseau social", "Site ou domaine", "Hébergement", "Abonnement", "Licence", "Appareil", "Stockage"),
        dayLabel = "Date de renouvellement", amountLabel = "Coût", linkLabel = "Lien", extraLabel = "Informations de sécurité",
        infoBanner = "N'enregistrez jamais de mot de passe ici : utilisez un gestionnaire de mots de passe."
    ),
    ModuleDef(
        "leisure", "Loisirs", "Films, séries, jeux, musique", Icons.Rounded.SportsEsports, "loisir",
        titleLabel = "Titre", subtitleLabel = "Artiste, auteur ou plateforme",
        categories = listOf("Film", "Série", "Animé", "Manga", "Livre", "Musique", "Jeu vidéo", "Sport", "Événement", "Voyage de loisir", "Autre"),
        statuses = listOf("À découvrir", "En cours", "Terminé", "Abandonné"), favoriteLabel = "Favori"
    ),
    ModuleDef(
        "travel", "Voyages", "Voyages, transports, véhicules", Icons.Rounded.Flight, "voyage ou déplacement",
        titleLabel = "Intitulé", subtitleLabel = "Destination ou véhicule",
        categories = listOf("Voyage", "Réservation", "Transport", "Véhicule", "Assurance"),
        statuses = listOf("Prévu", "Effectué", "Annulé"),
        dayLabel = "Départ ou date", endDayLabel = "Retour ou échéance", amountLabel = "Budget ou dépense",
        linkLabel = "Lien de réservation", notesLabel = "Itinéraire, hébergement, souvenirs"
    ),
    ModuleDef(
        "shopping", "Courses et achats", "Recettes, listes, envies", Icons.Rounded.ShoppingBag, "élément",
        titleLabel = "Article ou recette", subtitleLabel = "Magasin ou source",
        categories = listOf("Liste de courses", "Recette", "Menu", "Article souhaité", "Achat réalisé"),
        statuses = listOf("À acheter", "Acheté", "Abandonné"),
        dayLabel = "Date", amountLabel = "Prix estimé ou payé", favoriteLabel = "Priorité d'achat",
        notesLabel = "Ingrédients, détails, garantie"
    ),
    ModuleDef(
        "reviews", "Bilans écrits", "Vos bilans hebdomadaires, mensuels, annuels", Icons.Rounded.Assessment, "bilan",
        titleLabel = "Période", categories = listOf("Hebdomadaire", "Mensuel", "Annuel"),
        dayLabel = "Début de période", notesLabel = "Points positifs, difficultés, priorités"
    )
)

fun moduleOf(key: String): ModuleDef? = MODULES.firstOrNull { it.key == key }

/** Modules proposés dans le hub du profil (le registre des bilans reste accessible depuis l'écran Bilans). */
val HUB_MODULES: List<ModuleDef> = MODULES.filter { it.key != "reviews" }
