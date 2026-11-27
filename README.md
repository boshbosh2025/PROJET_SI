# AutoLoc API

Plateforme de gestion de location de véhicules multi-agences (Spring Boot 3.3.5, Java 17, MySQL).

## Modèle (diagramme de classes)

| Association | Implémentation JPA |
|---|---|
| Agence 1 — * Employe | `@ManyToOne` dans `Employe` / `@OneToMany(mappedBy)` dans `Agence` |
| Agence 1 — * Vehicule | `@ManyToOne` dans `Vehicule` / `@OneToMany(mappedBy)` dans `Agence` |
| Vehicule 1 — * Maintenance | `@ManyToOne` dans `Maintenance` |
| Vehicule * — * Equipement | `@ManyToMany` + `@JoinTable(vehicule_equipement)` côté `Vehicule` |
| Client 1 — * Reservation | `@ManyToOne` dans `Reservation` |
| Vehicule 1 — * Reservation | `@ManyToOne` dans `Reservation` |
| Reservation 1 — 1 Contrat | `@OneToOne` (clé étrangère `id_reservation`, unique) dans `Contrat` |
| Contrat 1 ◆— * Paiement (composition) | `@OneToMany(cascade = ALL, orphanRemoval = true)` dans `Contrat` |

**9 entités → 10 tables** : agence, employe, vehicule, equipement, vehicule_equipement, maintenance, client, reservation, contrat, paiement.

## Procédure Atelier 2 (régénérer la base)

1. Supprimer les tables existantes : dans `application.properties`, mettre `spring.jpa.hibernate.ddl-auto=create`.
2. Lancer l'application une fois (`mvn spring-boot:run`) : Hibernate supprime puis recrée toutes les tables.
3. Vérifier dans MySQL : `USE autoloc_db; SHOW TABLES;` → **10 tables**.
4. Arrêter l'application et remettre `spring.jpa.hibernate.ddl-auto=update`.

(Alternative sans Hibernate : importer `autoloc_db.sql`, qui crée les mêmes 10 tables avec des données de test.)

## Lancer le projet

1. Renseigner `spring.datasource.password` dans `src/main/resources/application.properties`.
2. `mvn spring-boot:run`
3. Swagger UI : http://localhost:8081/swagger-ui.html

## Architecture

```
domain/          entités JPA + énumérations
repository/      9 JpaRepository
service/         9 interfaces        service/impl/  9 implémentations (CRUD complet)
web/controller/  AgenceController, VehiculeController, ClientController, EmployeController (@Operation / @ApiResponse)
exception/       404 / 409 / 400 gérés globalement
config/          OpenApiConfig
```

## Endpoints

`/api/agences`, `/api/vehicules`, `/api/clients`, `/api/employes` : GET, GET/{id}, POST, PUT/{id}, DELETE/{id}.

Rattachements dans le JSON :
- véhicule → agence : `"agence": { "idAgence": 1 }`
- véhicule → équipements : `"equipements": [ { "idEquipement": 1 } ]`


## Affectations (@ManyToOne et @ManyToMany)

| Scénario | Endpoint | Méthode de service |
|---|---|---|
| RH : mutation d'un agent, étape 1 | `PUT /api/employes/{idEmploye}/desaffecter` | `desaffecterEmploye(idEmploye)` |
| RH : mutation d'un agent, étape 2 | `PUT /api/employes/{idEmploye}/affecter/{idAgence}` | `affecterEmploye(idEmploye, idAgence)` |
| Véhicule neuf rattaché à l'agence de Sfax | `PUT /api/vehicules/{idVehicule}/agence/{idAgence}` | `affecterVehicule(idVehicule, idAgence)` |
| Client demande un siège bébé : installation | `PUT /api/vehicules/{idVehicule}/equipements/{idEquipement}` | `affecterEquipement(idVehicule, idEquipement)` |
| Retour du véhicule : retrait du siège bébé | `DELETE /api/vehicules/{idVehicule}/equipements/{idEquipement}` | `desaffecterEquipement(idVehicule, idEquipement)` |

Règles métier (erreurs renvoyées par `GlobalExceptionHandler`) :
- un employé n'appartient qu'à une seule agence : `affecter` sur un employé déjà affecté renvoie **409** (il faut d'abord `desaffecter`) ;
- `desaffecter` sur un employé sans agence renvoie **409** ;
- installer deux fois le même équipement, ou retirer un équipement non installé, renvoie **409** ;
- employé, véhicule, agence ou équipement inexistant : **404**.

Exemple de mutation vers Tunis (agence 1) : `PUT /api/employes/4/desaffecter` puis `PUT /api/employes/4/affecter/1`.

## La base de données reste la même

Aucune nouvelle table ni colonne : les relations `@ManyToOne` (`id_agence`) et `@ManyToMany` (`vehicule_equipement`) existaient déjà.
Seule différence : `employe.id_agence` et `vehicule.id_agence` doivent accepter `NULL` (un employé désaffecté, un véhicule neuf sans agence).
- Base générée par Hibernate (`ddl-auto=update` ou `create`) : rien à faire, les colonnes sont déjà nullables.
- Base importée depuis une ancienne version de `autoloc_db.sql` : exécuter
  ```sql
  ALTER TABLE employe  MODIFY id_agence BIGINT NULL;
  ALTER TABLE vehicule MODIFY id_agence BIGINT NULL;
  ```
  (ou réimporter le nouveau `autoloc_db.sql`, déjà corrigé).

## Tests Postman

Importer `postman/AutoLoc.postman_collection.json` et lancer la collection dans l'ordre
(Agences → Vehicules → Clients → Employes → Affectations → Nettoyage). Pour l'étape « équipement », importer d'abord `autoloc_db.sql`.

## Lancer sans installer Maven (Maven Wrapper)

Depuis le terminal d'IntelliJ (Windows PowerShell), à la racine du projet :

```
.\mvnw.cmd spring-boot:run
```

Le wrapper télécharge Maven automatiquement au premier lancement (connexion internet requise).


## Atelier Keywords (Spring Data JPA, méthodes dérivées uniquement)

Questions traitées : 1, 2, 3, 4, 5, 8, 11, 14 (aucun JPQL ni SQL natif).

| Q | Entité | Méthode du Repository | Mot-clé | Endpoint |
|---|---|---|---|---|
| 1 | Vehicule | `findByMarque(String)` | — | `GET /api/vehicules/marque/{marque}` |
| 2 | Vehicule | `findByCategorie(CategorieVehicule)` | — | `GET /api/vehicules/categorie/{categorie}` |
| 3 | Vehicule | `findByStatut(StatutVehicule)` (service : `DISPONIBLE`) | — | `GET /api/vehicules/disponibles` |
| 4 | Agence | `findByVilleIgnoreCase(String)` | `IgnoreCase` | `GET /api/agences/ville/{ville}` |
| 5 | Vehicule | `findByMarqueContainingIgnoreCase(String)` | `Containing` | `GET /api/vehicules/recherche?marque=` |
| 8 | Vehicule | `findByTarifJournalierGreaterThan(BigDecimal)` | `GreaterThan` | `GET /api/vehicules/tarif-superieur?valeur=100` |
| 11 | Vehicule | `findByMarqueAndStatut(String, StatutVehicule)` | `And` | `GET /api/vehicules/marque/{marque}/disponibles` |
| 14 | Reservation | `findByDateDebutAfter(LocalDate)` | `After` | `GET /api/reservations/debut-apres?date=AAAA-MM-JJ` |

Les requêtes de test sont dans le dossier « Recherches (Atelier Keywords) » de la collection Postman.
