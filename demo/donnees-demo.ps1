# Creates the demo data by calling the REST API, so every rule of the application applies.
# It works only on the Docker project "stages-demo", never on the real data.

$ErrorActionPreference = 'Stop'

$projet = 'stages-demo'
# 127.0.0.1 and not localhost: this is exactly the address that Docker opens
$api = 'http://127.0.0.1:8080/api'

function Invoke-Api($methode, $chemin, $jeton, $donnees) {
    $options = @{ Method = $methode; Uri = "$api$chemin"; ContentType = 'application/json' }
    if ($jeton) {
        $options.Headers = @{ Authorization = "Bearer $jeton" }
    }
    if ($donnees) {
        # PowerShell 5.1 does not send the accents in UTF-8 by itself
        $options.Body = [Text.Encoding]::UTF8.GetBytes((ConvertTo-Json $donnees))
    }
    Invoke-RestMethod @options
}

function Get-Jeton($username, $motDePasse) {
    (Invoke-Api POST '/auth/login' $null @{ username = $username; password = $motDePasse }).token
}

# The password is hidden while it is typed, and it is never written in a file
function Read-MotDePasse($question) {
    $secret = Read-Host $question -AsSecureString
    (New-Object Net.NetworkCredential('', $secret)).Password
}

function Get-Jour($decalage) {
    (Get-Date).AddDays($decalage).ToString('yyyy-MM-dd')
}

# ---------- 1. Checks: the demo project only, and empty ----------

$conteneur = docker ps --quiet --filter "label=com.docker.compose.project=$projet" `
    --filter 'label=com.docker.compose.service=backend' --filter 'publish=8080'
if (-not $conteneur) {
    Write-Host "Refus : le projet Docker '$projet' n'est pas démarré sur le port 8080. Rien n'a été créé."
    exit 1
}

$motDePasseAdmin = Read-MotDePasse 'Mot de passe de admin (ADMIN_PASSWORD du fichier .env)'
try {
    $admin = Get-Jeton 'admin' $motDePasseAdmin
} catch {
    Write-Host "Connexion de admin impossible : $($_.Exception.Message) Rien n'a été créé."
    exit 1
}

$etudiants = (Invoke-Api GET '/admin/etudiants' $admin).content
$enseignants = Invoke-Api GET '/admin/enseignants/tous' $admin
$entreprises = Invoke-Api GET '/admin/entreprises/tous' $admin
if ($etudiants -or $enseignants -or $entreprises) {
    Write-Host "Refus : des données existent déjà. Rien n'a été créé."
    exit 1
}

$motDePasse = Read-MotDePasse 'Mot de passe à donner aux comptes de démonstration'
$confirmation = Read-MotDePasse 'Le même mot de passe, une deuxième fois'
if (-not $motDePasse -or $motDePasse -cne $confirmation) {
    Write-Host "Refus : mot de passe vide ou différent. Rien n'a été créé."
    exit 1
}

# ---------- 2. The data ----------

$listeEnseignants = @(
    @{ username = 'sonia.trabelsi'; prenom = 'Sonia'; nom = 'Trabelsi' }
    @{ username = 'hichem.gharbi'; prenom = 'Hichem'; nom = 'Gharbi' }
    @{ username = 'leila.bensalah'; prenom = 'Leïla'; nom = 'Ben Salah' }
)

# The last student has no teacher, and the last two have no internship:
# this can be done live in the video
$listeEtudiants = @(
    @{ username = 'yasmine.jlassi'; prenom = 'Yasmine'; nom = 'Jlassi'; enseignant = 'sonia.trabelsi' }
    @{ username = 'aymen.bouazizi'; prenom = 'Aymen'; nom = 'Bouazizi'; enseignant = 'hichem.gharbi' }
    @{ username = 'mariem.chaabane'; prenom = 'Mariem'; nom = 'Chaabane'; enseignant = 'sonia.trabelsi' }
    @{ username = 'oussama.hammami'; prenom = 'Oussama'; nom = 'Hammami'; enseignant = 'sonia.trabelsi' }
    @{ username = 'nour.mejri'; prenom = 'Nour'; nom = 'Mejri'; enseignant = 'hichem.gharbi' }
    @{ username = 'skander.ayari'; prenom = 'Skander'; nom = 'Ayari'; enseignant = 'leila.bensalah' }
    @{ username = 'rim.khelifi'; prenom = 'Rim'; nom = 'Khelifi'; enseignant = 'leila.bensalah' }
    @{ username = 'youssef.dridi'; prenom = 'Youssef'; nom = 'Dridi' }
)

# Invented companies
$listeEntreprises = @(
    @{ nom = 'Carthage Digital'; adresse = 'Les Berges du Lac, Tunis'; email = 'contact@carthage.example.com'; telephone = '71 000 001' }
    @{ nom = 'Sahel Logiciels'; adresse = 'Avenue Habib Bourguiba, Sousse'; email = 'contact@sahel.example.com'; telephone = '73 000 002' }
    @{ nom = 'Sfax Data'; adresse = 'Route de Tunis, Sfax'; email = 'contact@sfaxdata.example.com'; telephone = '74 000 003' }
    @{ nom = 'Médina Systèmes'; adresse = 'Technopole El Ghazala, Ariana'; email = 'contact@medina.example.com'; telephone = '70 000 004' }
)

# debut and fin: number of days from today.
# avancement: percentage of the 4 steps. validees: number of steps validated by the teacher.
$listeStages = @(
    @{ etudiant = 'yasmine.jlassi'; entreprise = 'Carthage Digital'; debut = -130; fin = -10
        sujet = 'Application de gestion des rendez-vous médicaux'
        avancement = 100, 100, 100, 100; validees = 4
        livrables = 'Cahier des charges', 'Rapport final'
        observation = 'Travail complet et bien présenté.'; recommandation = 'Préparer la soutenance.' }
    @{ etudiant = 'aymen.bouazizi'; entreprise = 'Sahel Logiciels'; debut = -120; fin = -5
        sujet = 'Plateforme de réservation de salles'
        avancement = 100, 100, 100, 100; validees = 4
        livrables = 'Dossier de conception', 'Rapport final'
        observation = 'Objectifs atteints.'; recommandation = 'Ajouter une page de conclusion au rapport.' }
    @{ etudiant = 'mariem.chaabane'; entreprise = 'Sfax Data'; debut = -60; fin = 60
        sujet = 'Tableau de bord des ventes'
        avancement = 100, 100, 60, 10; validees = 2
        livrables = 'Cahier des charges', 'Maquettes des écrans'
        observation = 'Bonne analyse du besoin.'; recommandation = 'Tester avec de vraies données de vente.' }
    # The first step is at 100 % but not validated: the teacher can validate it live
    @{ etudiant = 'oussama.hammami'; entreprise = 'Carthage Digital'; debut = -30; fin = 90
        sujet = "Site de suivi des livraisons"
        avancement = 100, 40, 0, 0; validees = 0
        livrables = , 'Cahier des charges'
        observation = 'Le cahier des charges est clair.'; recommandation = 'Commencer les diagrammes UML.' }
    @{ etudiant = 'nour.mejri'; entreprise = 'Médina Systèmes'; debut = -45; fin = 75
        sujet = 'Gestion du stock d''une pharmacie'
        avancement = 100, 80, 20, 0; validees = 1
        livrables = , 'Diagramme de classes'
        observation = 'Un peu de retard sur la réalisation.'; recommandation = 'Fixer un objectif par semaine.' }
    # Not started yet
    @{ etudiant = 'skander.ayari'; entreprise = 'Sahel Logiciels'; debut = 15; fin = 135
        sujet = 'Application mobile pour les clubs universitaires'
        avancement = 0, 0, 0, 0; validees = 0 }
)

# ---------- 3. Creation ----------

function Add-Suivi($stage, $stageId, $enseignant) {
    $jetonEtudiant = Get-Jeton $stage.etudiant $motDePasse
    $jetonEnseignant = Get-Jeton $enseignant $motDePasse

    $etapes = Invoke-Api GET '/etudiant/stage/etapes' $jetonEtudiant
    for ($i = 0; $i -lt 4; $i++) {
        if ($stage.avancement[$i] -gt 0) {
            $avancement = @{ pourcentage = $stage.avancement[$i]; commentaire = 'Avancement déclaré' }
            Invoke-Api PUT "/etudiant/etapes/$($etapes[$i].id)" $jetonEtudiant $avancement | Out-Null
        }
        if ($i -lt $stage.validees) {
            Invoke-Api PUT "/enseignant/etapes/$($etapes[$i].id)/validation" $jetonEnseignant | Out-Null
        }
    }

    foreach ($titre in $stage.livrables) {
        $livrable = @{ titre = $titre; description = 'Version à relire'; lien = 'https://example.com/document' }
        Invoke-Api POST '/etudiant/stage/livrables' $jetonEtudiant $livrable | Out-Null
    }

    $reunion = @{ date = Get-Jour ($stage.debut + 2); sujet = 'Réunion de démarrage' }
    if ($stage.debut -lt 0) {
        $reunion.compteRendu = 'Présentation du sujet et du planning.'
    }
    Invoke-Api POST "/enseignant/stages/$stageId/reunions" $jetonEnseignant $reunion | Out-Null

    if ($stage.observation) {
        $observation = @{ contenu = $stage.observation; recommandation = $stage.recommandation }
        Invoke-Api POST "/enseignant/stages/$stageId/observations" $jetonEnseignant $observation | Out-Null
    }
}

# Each table gives the id created by the API for a username or a company name
$idEnseignants = @{}
$idEtudiants = @{}
$idEntreprises = @{}
$enseignantDe = @{}

try {
    foreach ($e in $listeEnseignants) {
        $e.email = "$($e.username)@example.com"
        $e.password = $motDePasse
        $idEnseignants[$e.username] = (Invoke-Api POST '/admin/enseignants' $admin $e).id
    }
    Write-Host "$($listeEnseignants.Count) enseignants créés"

    foreach ($e in $listeEtudiants) {
        $compte = @{ username = $e.username; prenom = $e.prenom; nom = $e.nom
            email = "$($e.username)@example.com"; password = $motDePasse }
        $id = (Invoke-Api POST '/admin/etudiants' $admin $compte).id
        $idEtudiants[$e.username] = $id
        if ($e.enseignant) {
            $affectation = @{ enseignantId = $idEnseignants[$e.enseignant] }
            Invoke-Api PUT "/admin/etudiants/$id/enseignant" $admin $affectation | Out-Null
            $enseignantDe[$e.username] = $e.enseignant
        }
    }
    Write-Host "$($listeEtudiants.Count) étudiants créés"

    foreach ($e in $listeEntreprises) {
        $idEntreprises[$e.nom] = (Invoke-Api POST '/admin/entreprises' $admin $e).id
    }
    Write-Host "$($listeEntreprises.Count) entreprises créées"

    foreach ($s in $listeStages) {
        $stage = @{ sujet = $s.sujet; dateDebut = Get-Jour $s.debut; dateFin = Get-Jour $s.fin
            etudiantId = $idEtudiants[$s.etudiant]; entrepriseId = $idEntreprises[$s.entreprise] }
        $stageId = (Invoke-Api POST '/admin/stages' $admin $stage).id
        Add-Suivi $s $stageId $enseignantDe[$s.etudiant]
    }
    Write-Host "$($listeStages.Count) stages créés, avec leur suivi"
} catch {
    Write-Host "Erreur : $($_.Exception.Message) $($_.ErrorDetails.Message)"
    Write-Host 'Les données sont incomplètes : remettez la démonstration à zéro (voir README.md).'
    exit 1
}

Write-Host ''
Write-Host 'Terminé. Comptes à utiliser sur http://localhost:4200 ou http://localhost:8080 :'
Write-Host '  admin            administrateur'
Write-Host '  sonia.trabelsi   enseignante de 3 étudiants'
Write-Host '  oussama.hammami  étudiant avec un stage en cours'
