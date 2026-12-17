# Satellites et balises (Pelagia)

Application Java de simulation et de visualisation d'un réseau océanographique composé de **balises autonomes** sous-marines équipées de capteurs et de **satellites** en orbite chargés de collecter leurs données.

---

## Fonctionnalités actuelles

### Modèle de simulation (`core`)
- **Entités du plateau (`Board`, `BoardElement`)** :
  - **Balises (`Beacon`)** : disposent d'une mémoire à capacité limitée (`capacity`), d'un intervalle d'acquisition (`measureInterval`), d'un ensemble de capteurs et d'une stratégie de déplacement.
  - **Satellites (`Satellite`)** : évoluent sur leur orbite avec rebouclage horizontal autour du plateau, disposent d'un indicateur de disponibilité (`isAvailable`) et d'une portée de communication (`communicationRange`).
- **Stratégies de déplacement (`MovementStrategy`)** :
  - `HorizontalMovement` : translation horizontale à profondeur constante ;
  - `VerticalMovement` : déplacement vertical en profondeur ;
  - `SinusoidalMovement` : avancée horizontale couplée à une oscillation verticale autour d'une profondeur de référence ;
  - `StationaryMovement` : maintien en position fixe.
- **Cycle de vie autonome d'une balise (`BeaconState`)** :
  1. `CollectingState` : déplacement dans l'océan et acquisition périodique de mesures jusqu'à remplissage de la mémoire ;
  2. `AscendingState` : remontée verticale vers la surface (`SEA_LEVEL = 0`) après mémorisation de la profondeur et de la stratégie courantes ;
  3. `TransmittingState` : attente en surface d'un satellite disponible à portée horizontale, transfert des mesures vers le satellite et vidage de la mémoire de la balise ;
  4. `TopDownState` : redescente verticale vers la profondeur mémorisée, restauration du comportement de collecte et retour en `CollectingState`.
- **Instruments de mesure (`Sensor` & `MeasureValue`)** :
  - `TemperatureSensor` → `ScalarValue` (`°C`) ;
  - `SalinitySensor` → `ScalarValue` (`PSU`) ;
  - `TurbiditySensor` → `ScalarValue` (`NTU`) ;
  - `OceanCurrentSensor` → `CurrentValue` (vitesse en `m/s` et direction cardinale `Direction`).

### Moteur et visualisation Swing (`simulation`)
- **Moteur découplé de l'interface (`SimulationEngine`)** : gestion du temps simulé, exécution des pas (`step(dt)`), enregistrement des traînées (balises et satellites), réinitialisation du scénario (`ScenarioFactory`) et diffusion d'événements via `EventHandler` / `SatellitesAndBeaconsListener`.
- **Interface graphique moderne et lisible (`BeaconDashboard`)** :
  - **Carte 2D (`SimulationMapPanel`)** : ciel et orbites des satellites (icônes à panneaux solaires, voyant de disponibilité, distinction des satellites géostationnaires `GÉO`, cônes et marquages de portée en surface, compteur de mesures reçues), zone océanique graduée en profondeur, balises avec icône, mini-jauge mémoire et indicateurs d'état directs (chevrons de remontée/redescente, ondes radio en surface), faisceau animé `⇄ B-XX → SAT-XX` lors des transferts, légende intégrée et infobulles détaillées au survol ;
  - **Inspecteur structuré (`BeaconInspectorPanel`)** : vue live de toutes les balises (mémoire + badge d'état coloré), fiche détaillée de la balise sélectionnée (état, déplacement, position, jauge mémoire, capteurs et dernières mesures), et synthèse temps réel des satellites (disponibilité, tag `GÉO`, mesures reçues) ;
  - **Tableau détaillé (`MeasuresDialog`)** : consultation triable à lignes alternées de l'ensemble des mesures stockées dans la balise sélectionnée ;
  - **Barre de contrôle (`ControlBarPanel`)** : lecture/pause, réinitialisation, réglage de la vitesse (`0,1×` à `3,0×`), badge de transferts actifs, horloge et statut de la simulation.

---

## Architecture et choix de conception

### Organisation des packages

```text
src/
├── core/
│   ├── common/          # Position, Direction, Utils (constante SEA_LEVEL)
│   ├── elements/        # Board, BoardElement, Beacon, Satellite, Sensor, Measure, MeasureValue, BeaconState, Field
│   ├── states/          # CollectingState, AscendingState, TransmittingState, TopDownState
│   ├── movements/       # MovementStrategy, HorizontalMovement, VerticalMovement, SinusoidalMovement, StationaryMovement
│   ├── sensors/         # TemperatureSensor, SalinitySensor, TurbiditySensor, OceanCurrentSensor
│   ├── values/          # ScalarValue, CurrentValue
│   ├── exceptions/      # PositionInvalidException
│   ├── eventHandler/    # Bus d'événements générique (EventHandler, AbstractEvent)
│   ├── events/          # Événements de changement d'état des balises
│   └── interfaces/      # SatellitesAndBeaconsListener
└── simulation/
    ├── BeaconDashboard.java   # Point d'entrée Swing
    ├── engine/                # SimulationEngine, ScenarioFactory
    └── ui/
        ├── SimulationTheme.java
        ├── SimulationFormatter.java
        ├── dialogs/           # MeasuresDialog
        └── panels/            # SimulationMapPanel, BeaconInspectorPanel, ControlBarPanel
```

### Principes et patrons de conception retenus

- **Séparation modèle / moteur / vue** : le package `core` ne dépend ni de Swing ni de l'interface graphique, ce qui facilite l'évolution du modèle et l'ajout futur d'un langage de commandes ou de la persistance.
- **Patron Strategy (`MovementStrategy`)** : permet d'ajouter de nouvelles trajectoires ou de modifier dynamiquement le mouvement d'une entité sans modifier `Beacon` ni `Satellite`.
- **Patron State (`BeaconState`)** : isole chaque phase du cycle d'une balise et ses transitions dans une classe dédiée :

```mermaid
stateDiagram-v2
    [*] --> CollectingState
    CollectingState --> AscendingState : capacité mémoire atteinte
    AscendingState --> TransmittingState : surface atteinte (y <= SEA_LEVEL)
    TransmittingState --> TopDownState : satellite disponible à portée (transfert effectué)
    TopDownState --> CollectingState : profondeur initiale retrouvée
```

- **Extensibilité des instruments (`Sensor` / `MeasureValue`)** : introduire un nouveau capteur ou un nouveau type de grandeur physique revient à ajouter une sous-classe de `Sensor` et/ou une implémentation de `MeasureValue`, sans modifier la boucle de collecte.
- **Patron Observer / Bus d'événements (`EventHandler`, `AbstractEvent`, `SatellitesAndBeaconsListener`)** : le modèle (`core`) et `SimulationEngine` diffusent des événements typés (transitions d'état des balises, transferts de données, pas et réinitialisation de simulation) auxquels `BeaconDashboard` s'abonne sans couplage inverse.
- **Factory (`ScenarioFactory`)** : centralise la création du scénario par défaut (5 balises hétérogènes et 4 satellites sur des orbites espacées).

---

## Compilation, exécution et JavaDoc

### Prérequis
- **JDK 17** ou supérieur (utilisation des `record`, *pattern matching* `instanceof` et `@Serial`).

### Compiler et lancer en ligne de commande

```bash
mkdir -p out/production/SatellitesAndBeacons
find src -name "*.java" > sources.txt
javac -d out/production/SatellitesAndBeacons @sources.txt
rm sources.txt
java -cp out/production/SatellitesAndBeacons simulation.BeaconDashboard
```

### Depuis IntelliJ IDEA
1. Ouvrir le projet (`SatellitesAndBeacons.iml`).
2. Vérifier que le SDK du projet est en **Java 17+**.
3. Exécuter la méthode `main` de `simulation.BeaconDashboard`.

### Lancer les tests unitaires (JUnit 5)

Les tests se trouvent dans `test/` (avec les dépendances JUnit 5 configurées dans `lib/` et `SatellitesAndBeacons.iml`) :
- **Depuis IntelliJ IDEA** : clic droit sur le dossier `test/` → **Run 'All Tests'**.

### Générer la JavaDoc

```bash
javadoc -d docs/javadoc -sourcepath src -subpackages core:simulation
```

La documentation HTML est alors disponible dans `docs/javadoc/index.html`.

---

## Feuille de route (évolutions prévues par le sujet)

- [ ] **Évolutions du scénario** : ajout d'un satellite géostationnaire et vitesses orbitales variées dans le scénario par défaut.
- [ ] **Langage de commandes** : représentation abstraite (AST), grammaire concrète (ex. ANTLR), interpréteur et scénarios d'exemple pour créer/modifier/configurer la simulation sans recompilation.
- [ ] **Persistance et reprise** : sauvegarde et restauration complètes de l'état courant de la simulation (entités, états, mesures, horloge et paramètres internes des mouvements).
- [x] **Tests unitaires (modèle & simulation)** : 37 tests JUnit 5 dans `test/` couvrant les déplacements, capteurs, balises, satellites (capacité et tour de la Terre), cycle d'états, moteur et formatage.
- [ ] **Tests futurs** : tests dédiés au langage de commandes et à la persistance une fois implémentés.
- [ ] **Documentation UML** : diagrammes de classes, d'états, de séquence et de cas d'utilisation détaillant les choix d'architecture.
