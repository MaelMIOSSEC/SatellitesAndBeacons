*Miossec Maël*

# Documentation technique : Projet Satellites et balises

*Conception logicielle — Architecture, modélisation UML, justification des choix et validation*

> **Ressources associées dans le dépôt** : diagramme de classes éditable au format Draw.io dans [`docs/uml_class_diagram.drawio`](uml_class_diagram.drawio).

---

## Table des matières

1. [Présentation générale et cas d'utilisation](#1-présentation-générale-et-cas-dutilisation)
2. [Structuration du modèle de la simulation (package `core`)](#2-structuration-du-modèle-de-la-simulation-package-core)
3. [Gestion des comportements et des interactions](#3-gestion-des-comportements-et-des-interactions)
4. [Représentation des capteurs et des mesures](#4-représentation-des-capteurs-et-des-mesures)
5. [Organisation de la visualisation et couplage événementiel](#5-organisation-de-la-visualisation-et-couplage-événementiel)
6. [Validation et tests unitaires automatisés (JUnit 5)](#6-validation-et-tests-unitaires-automatisés-junit-5)
7. [Conception cible des évolutions prévues](#7-conception-cible-des-évolutions-prévues)
8. [Démarche de conception et justification des choix](#8-démarche-de-conception-et-justification-des-choix)

---

## 1. Présentation générale et cas d'utilisation

L'application **« Satellites et balises »** simule une campagne océanographique dans laquelle des balises sous-marines autonomes explorent un milieu marin, collectent des mesures physiques à l'aide de capteurs embarqués et transmettent leurs données à des satellites en orbite ou géostationnaires. L'objectif central de cette conception est d'offrir une architecture logicielle modulaire, lisible et évolutive, capable d'accueillir de nouveaux déplacements, de nouveaux capteurs, un langage de commandes ainsi qu'un mécanisme de persistance sans remettre en cause le cœur de la simulation.

Le tableau ci-dessous synthétise les quatre objectifs fonctionnels du cahier des charges et leur état d'avancement dans la version actuelle du projet :

| Objectif du sujet | Périmètre couvert | Statut |
| --- | --- | --- |
| **1. Simulation du monde** | Modèle complet (`Board`, `Beacon`, `Satellite`, 4 stratégies de mouvement, 4 états, 4 capteurs, transfert progressif, saturation et renouvellement orbital). | ✅ Implémenté |
| **2. Visualisation temps réel** | Interface Swing moderne (carte 2D jour/nuit, cônes de portée, liseré de transfert animé, inspecteur live, tableau des mesures, infobulles et légende). | ✅ Implémenté |
| **3. Langage de commandes** | Conception cible de l'AST, de la grammaire concrète, de l'analyseur et de l'interpréteur documentée en section 7.1. | 🟡 Conception prévue |
| **4. Persistance et reprise** | Conception cible du mécanisme de sauvegarde/restauration cohérente à chaud documentée en section 7.2. | 🟡 Conception prévue |
| **Validation & Documentation** | Suite de 40 tests unitaires JUnit 5 (0 échec), JavaDoc complète (0 warning) et modélisation UML multi-vues. | ✅ Implémenté |

### 1.1. Diagramme de cas d'utilisation

Le diagramme de cas d'utilisation distingue les interactions pilotées par l'opérateur humain (contrôle de lecture, vitesse, inspection des balises et satellites, consultation détaillée des mesures) des processus autonomes exécutés par les balises et les satellites. Les deux évolutions à venir (langage de commandes et persistance) sont clairement matérialisées en pointillés.

*Figure 1 — Diagramme de cas d'utilisation de l'application Satellites et balises :*

![Diagramme de cas d'utilisation UML](images/uml_usecase.png)

---

## 2. Structuration du modèle de la simulation (package `core`)

L'architecture logicielle repose sur une séparation stricte en deux grandes couches : le package `core` (modèle métier pur, totalement indépendant de Swing et de l'affichage) et le package `simulation` (moteur temporel, fabrique de scénarios et interface graphique). Cette découpe garantit que la simulation peut être exécutée en mode *headless* (tests unitaires, futur interpréteur de commandes ou reprise sur sauvegarde) sans aucune dépendance graphique.

### 2.1. Organisation des packages et responsabilités

| Package | Classes principales | Responsabilité |
| --- | --- | --- |
| **▸ Couche modèle (`core`)** | | |
| **`core.common`** | `Position`, `Direction`, `Utils` | Primitives spatiales (`x`, `y`), directions cardinales et constante `SEA_LEVEL = 0`. |
| **`core.elements`** | `Board`, `BoardElement`, `Beacon`, `Satellite`, `Sensor`, `Measure`, `MeasureValue`, `BeaconState`, `Field` | Entités du monde simulé, stockage borné (`capacity = 100`), contrat des états et des capteurs. |
| **`core.movements`** | `MovementStrategy`, `HorizontalMovement`, `VerticalMovement`, `SinusoidalMovement`, `StationaryMovement` | Patron *Strategy* encapsulant les lois de déplacement indépendamment des entités. |
| **`core.states`** | `CollectingState`, `AscendingState`, `TransmittingState`, `TopDownState` | Patron *State* gérant le cycle de vie autonome des balises et le transfert progressif. |
| **`core.sensors` & `core.values`** | `TemperatureSensor`, `SalinitySensor`, `TurbiditySensor`, `OceanCurrentSensor` ; `ScalarValue`, `CurrentValue` | Acquisition de grandeurs physiques scalaires ou vectorielles extensibles. |
| **`core.eventHandler` & `core.events` & `core.interfaces`** | `EventHandler`, `AbstractEvent`, `SatellitesAndBeaconsListener`, 8 événements concrets | Bus d'événements typé découplant le modèle métier de tout observateur (UI, tests, logs). |
| **▸ Couche moteur et visualisation (`simulation`)** | | |
| **`simulation.engine`** | `SimulationEngine`, `ScenarioFactory` | Horloge simulée, exécution des pas `step(dt)`, historique des traînées et scénario par défaut. |
| **`simulation` & `simulation.ui.*`** | `BeaconDashboard`, `SimulationMapPanel`, `BeaconInspectorPanel`, `ControlBarPanel`, `MeasuresDialog`, `SimulationTheme`, `SimulationFormatter` | Interface Swing abonnée à `EventHandler` : carte 2D, inspecteur temps réel, barre de contrôle et tableau des mesures. |

### 2.2. Diagramme de classes du modèle métier

Toutes les entités du plateau héritent de la classe abstraite `BoardElement`, qui factorise l'identifiant (`label`), la position (`Position`), la stratégie de déplacement (`MovementStrategy`), la vitesse (`speed`), la mémoire (`List<Measure>`) ainsi que sa capacité maximale (`capacity`, fixée à `100` par défaut). Remonter `measures` et `capacity` dans `BoardElement` évite toute duplication entre `Beacon` et `Satellite`, tout en permettant de borner uniformément la mémoire embarquée des deux catégories d'entités.

*Figure 2 — Diagramme de classes UML du modèle métier (package `core`) :*

![Diagramme de classes UML du modèle métier](images/uml_classes_core.png)

Ce découpage met en évidence trois principes clés : `Board` agrège les éléments et expose un `EventHandler` unique ; `Satellite` spécialise `move(dt, board)` avec un rebouclage horizontal autour de la Terre (qui vide sa mémoire et lui attribue un nouvel identifiant séquentiel `SAT-06`, `SAT-07`, …) tandis que `Beacon` spécialise `move(dt, board)` avec rebond aux limites du plateau et délègue son cycle de vie à `BeaconState`.

---

## 3. Gestion des comportements et des interactions

### 3.1. Stratégies de déplacement (patron Strategy)

Chaque entité délègue le calcul de sa prochaine position à une implémentation de l'interface `MovementStrategy` via `nextPosition(currentPosition, timeStep, speed)`. Quatre stratégies sont fournies : `HorizontalMovement`, `VerticalMovement`, `StationaryMovement` (utilisée aussi bien pour une balise fixe que pour le satellite géostationnaire `SAT-05`) et `SinusoidalMovement` (qui mémorise une profondeur de référence `baseY` et un temps cumulé `elapsed` pour osciller verticalement tout en progressant en `X`). Lors d'un rebond sinusoïdal sur un bord horizontal, `Beacon.move()` inverse uniquement la vitesse `X` et borne les coordonnées sans ré-appeler `nextPosition()`, évitant ainsi un double incrément d'`elapsed`.

### 3.2. Cycle de vie autonome d'une balise (patron State)

Le comportement d'une balise est régi par le patron *State* autour de l'interface `BeaconState` et de sa méthode `update(beacon, dt, board, nextElapsed)`. Chaque phase isole sa propre logique et ses propres variables locales (vitesse de remontée `ASCENT_SPEED = 2.0`, vitesse de redescente `DESCENT_SPEED = 2.0`, débit de transfert `TRANSFER_RATE = 25.0` mesures/s, satellite cible verrouillé `targetSatellite` et tampon fractionnaire `transferBuffer`), sans alourdir la classe `Beacon`.

- **`CollectingState`** : déplace la balise et déclenche `collectMeasures(nextElapsed)` à chaque intervalle (`1,0 s`). L'acquisition s'arrête exactement à `capacity` (sans jamais dépasser même avec plusieurs capteurs), mémorise la profondeur et la stratégie courantes (`rememberMovement()`), bascule immédiatement en `AscendingState` et émet `AscendingStateChangedEvent`.
- **`AscendingState`** : fait remonter la balise verticalement vers `SEA_LEVEL` (`y = 0`). Dès que `atSurface()` est vrai, la balise passe en `TransmittingState` et émet `TransmittingStateChangedEvent`.
- **`TransmittingState`** : recherche un satellite vérifiant `sat.canAcceptMeasures()` (disponible **et** non plein) dans sa portée horizontale (`communicationRange = 6.0`). Le satellite sélectionné est verrouillé (`setAvailable(false)`) pendant le transfert progressif par lots (`toSend` plafonné par le buffer, la mémoire restante de la balise et la capacité libre du satellite), avec émission d'un `DataTransferredEvent` à chaque lot. Si le satellite sort de portée ou devient plein (`isFull()`) avant la fin, il est immédiatement libéré (`releaseSatellite()`) pour ne jamais bloquer la balise vis-à-vis des autres satellites disponibles. Une fois la balise vide, elle libère le satellite, passe en `TopDownState` et émet `TopDownStateChangedEvent`.
- **`TopDownState`** : redescend vers `lastPosition.getY()`, restaure la stratégie de collecte (`restoreMovement()`), repasse en `CollectingState` et émet `CollectingStateChangedEvent` (avec garde anti-null si `lastPosition` n'était pas renseignée).

*Figure 3 — Diagramme d'états-transitions UML du cycle de vie autonome d'une balise :*

![Diagramme d'états-transitions UML d'une balise](images/uml_state_beacon.png)

### 3.3. Interactions et déroulé d'un transfert (diagramme de séquence)

La gestion du temps est centralisée dans `SimulationEngine.step(dt)`, cadencé par un `javax.swing.Timer` de `60 ms` dans `BeaconDashboard` (pas élémentaire de `0,06 s` pondéré par le multiplicateur de vitesse de `0,1×` à `3,0×`). Le diagramme de séquence ci-dessous illustre un pas complet pendant une transmission active, mettant en lumière le rôle du bus `EventHandler` dans la notification découplée vers l'interface.

*Figure 4 — Diagramme de séquence UML d'un pas de simulation conduisant à un transfert de données :*

![Diagramme de séquence UML d'un transfert](images/uml_sequence_transfer.png)

---

## 4. Représentation des capteurs et des mesures

Conformément au cahier des charges, chaque balise embarque une instrumentation propre adaptée à sa campagne, et le modèle doit permettre d'introduire de nouveaux capteurs ou de nouvelles natures de grandeurs sans modifier la boucle de collecte ni le mécanisme de transmission. Une mesure (`Measure`) regroupe systématiquement quatre informations nécessaires à son interprétation : la position 2D (`Position`), l'horodatage simulé (`time` en secondes), le nom du capteur d'origine (`sensorLabel`) et une valeur polymorphe implémentant l'interface `MeasureValue`.

| Capteur (`Sensor`) | Type de valeur (`MeasureValue`) | Plage simulée & unité | Balises équipées par défaut |
| --- | --- | --- | --- |
| **`TemperatureSensor`** | `ScalarValue (double, String)` | 8,0 à 20,0 °C | B-01, B-02, B-05 |
| **`SalinitySensor`** | `ScalarValue (double, String)` | 32,0 à 37,0 PSU | B-02, B-04 |
| **`TurbiditySensor`** | `ScalarValue (double, String)` | 2,0 à 15,0 NTU | B-03, B-05 |
| **`OceanCurrentSensor`** | `CurrentValue (double, Direction)` | 0,10 à 0,50 m/s · N/S/E/O | B-01, B-03 |

Le stockage direct de `sensorLabel` dans `Measure` garantit une attribution fiable entre chaque mesure et son instrument, y compris lorsque la limite de capacité interrompt un cycle multi-capteurs ou lorsque plusieurs balises agrègent leurs mesures sur un même satellite. Pour introduire demain un capteur de pression ou de pH, il suffit de créer une sous-classe de `Sensor` (et éventuellement une nouvelle implémentation de `MeasureValue`) sans aucune modification de `Beacon` ni de `TransmittingState`.

---

## 5. Organisation de la visualisation et couplage événementiel

La communication entre le modèle métier, le moteur et la vue Swing repose sur un bus d'événements unique : `EventHandler` (`core.eventHandler`), qui utilise un registre `Map<Class<? extends AbstractEvent>, Set<Object>>` appuyé sur `CopyOnWriteArraySet` afin d'autoriser les désabonnements sûrs en cours de diffusion. `SimulationEngine` détient une instance persistante d'`EventHandler` qu'il injecte dans chaque nouveau `Board` lors des appels à `loadScenario()` : les abonnements de `BeaconDashboard` survivent ainsi automatiquement aux réinitialisations.

*Figure 5 — Diagramme de classes UML du bus d'événements (`EventHandler`), du moteur et de la vue Swing :*

![Diagramme de classes UML du bus EventHandler, du moteur et de la vue](images/uml_classes_events_ui.png)

### 5.1. Lisibilité de l'interface graphique

L'interface graphique (style épuré inspiré de Revolut Web, coins arrondis et palette sémantique cohérente) a été pensée pour rendre immédiatement compréhensibles les cinq phénomènes exigés par le sujet :

- **Déplacements et traînées** : carte 2D graduée en profondeur (`0 m` à `60 m`) avec traînées colorées derrière chaque balise et chaque satellite en orbite, plus bascule interactive jour/nuit (clic sur le soleil ou la lune).
- **Activité courante des balises** : code couleur unifié (émeraude = Collecte, bleu = Remontée, ambre = Attente, orange = Transfert, violet = Descente) visible simultanément dans la légende, sur les icônes (chevrons `▲`/`▼`, ondes radio animées, mini-jauge mémoire) et dans la liste live de l'inspecteur.
- **Équipements et mesures** : fiche détaillée de la balise sélectionnée (capteurs, dernières lectures formatées) et fenêtre modale `MeasuresDialog` présentant le tableau triable de toutes les mesures en mémoire.
- **Conditions de communication** : cônes de portée translucides projetés jusqu'à la surface, voyant LED de disponibilité (vert = Disponible, orange = Occupé, corail = Plein), badge violet `GÉO` pour le satellite géostationnaire et infobulles détaillées au survol.
- **Déroulement des transferts** : faisceau pointillé animé avec impulsions lumineuses et étiquette centrale `⇄ B-XX → SAT-XX`, diminution en direct de la jauge mémoire de la balise, incrémentation simultanée du compteur du satellite et badge global `⇄ N transfert actif` dans la barre de contrôle.

*Figure 6 — Aperçu de l'interface graphique en cours de transfert (`B-01 → SAT-03`) :*

![Aperçu de l'interface graphique en cours de transfert](images/preview_day.png)

---

## 6. Validation et tests unitaires automatisés (JUnit 5)

Une suite complète de **40 tests unitaires et d'intégration JUnit 5** (dossier `test/`, bibliothèques JUnit 5.11.4 embarquées dans `lib/` et configurées dans `SatellitesAndBeacons.iml`) vérifie l'ensemble des composants métier et leurs interactions afin de prévenir toute régression lors des évolutions futures.

| Classe de test | Nb | Comportements vérifiés | Résultat |
| --- | :---: | --- | --- |
| **`MovementStrategyTest`** | 5 | Déplacements horizontal (+/-), vertical, stationnaire, sinusoïdal (mémorisation `baseY` et phase). | ✅ OK (5/5) |
| **`SensorsTest`** | 4 | Plages de valeurs, unités (°C, PSU, NTU, m/s + `Direction`) et attribution de `sensorLabel`. | ✅ OK (4/4) |
| **`BeaconTest`** | 7 | État initial, plafonnement strict à `capacity` multi-capteurs, rebonds (sans double `elapsed`), `atSurface()`, stratégie nulle. | ✅ OK (7/7) |
| **`SatelliteTest`** | 5 | Wrap-around gauche/droite avec vidage + renommage séquentiel (`SAT-06`, `SAT-07`), géostationnaire, `isFull()` / `canAcceptMeasures()`. | ✅ OK (5/5) |
| **`BeaconLifecycleStatesTest`** | 8 | Intervalle de collecte, remontée, transfert progressif, satellite plein ignoré, saturation en cours de transfert, perte de portée, redescente. | ✅ OK (8/8) |
| **`EventHandlerTest`** | 3 | Dispatch sélectif par classe, désabonnement sûr pendant `send()`, émission des 4 états + `DataTransferredEvent` sur un cycle complet. | ✅ OK (3/3) |
| **`SimulationEngineTest`** | 5 | Scénario par défaut (5 balises, 5 satellites dont 1 GÉO), horloge, traînées, `countMovingBeacons()`, `reset()` et cycle bout-en-bout. | ✅ OK (5/5) |
| **`SimulationFormatterTest`** | 3 | Formatage temps, positions, pluriels français (0/1/N), valeurs scalaires/courants, états de transmission et détection GÉO. | ✅ OK (3/3) |
| **Total** | **40** | **Couverture complète des parties 1 et 2 du cahier des charges (0 échec, 0 warning `javac`/`javadoc`).** | **✅ 40 / 40 OK** |

### 6.1. Extrait de test JUnit 5 et résultat d'exécution

L'extrait suivant (issu de [`test/core/eventHandler/EventHandlerTest.java`](../test/core/eventHandler/EventHandlerTest.java)) illustre la validation conjointe du cycle de vie d'une balise, du transfert progressif vers un satellite et de la diffusion ordonnée des événements métier :

```java
@Test
void fullBeaconCycleEmitsAllStateTransitionsAndDataTransferredEvents() {
    // Collecte 2 mesures -> AscendingStateChangedEvent
    beacon.getState().update(beacon, 1.0, board, 1.0);
    beacon.getState().update(beacon, 1.0, board, 2.0);
    // Remontée à la surface -> TransmittingStateChangedEvent
    beacon.getState().update(beacon, 1.0, board, 3.0);
    // Transfert progressif -> DataTransferredEvent + TopDownStateChangedEvent
    beacon.getState().update(beacon, 0.2, board, 3.2);
    // Redescente à profondeur initiale -> CollectingStateChangedEvent
    beacon.getState().update(beacon, 1.0, board, 4.2);

    assertEquals(List.of(AscendingStateChangedEvent.class, TransmittingStateChangedEvent.class,
            TopDownStateChangedEvent.class, CollectingStateChangedEvent.class), stateEvents);
    assertEquals(1, transferEvents.size());
    assertEquals(2, transferEvents.get(0).getCount());
}
```

Exécution de la suite JUnit 5 (40 tests) :

```text
> javac -Xlint:all ... && java -cp "out/main:out/test:lib/*" JUnitRunner
Test run finished after 267 ms
[         9 containers found      ]   [         9 containers successful ]
[        40 tests found           ]   [        40 tests successful      ]
[         0 tests failed          ]   [         0 compiler/javadoc warns]
```

---

## 7. Conception cible des évolutions prévues

> **Note d'avancement** : les deux modules ci-dessous (langage de commandes et persistance) ne sont pas encore codés dans le dépôt actuel. Cette section formalise leur architecture cible afin d'assurer une intégration naturelle sur le socle `core` / `EventHandler` déjà réalisé.

### 7.1. Langage de commandes (AST, analyseur et interpréteur)

Pour construire et faire évoluer une simulation sans recompiler l'application, le langage de commandes sera structuré en trois couches distinctes respectant le patron *Interpreter / Visitor* :

- **Représentation abstraite (AST, package `dsl.ast`)** : un nœud racine `ProgramNode` contenant une liste ordonnée de `CommandNode` (`CreateBeaconCommand`, `CreateSatelliteCommand`, `DeleteEntityCommand`, `ConfigureEntityCommand`, `SetMovementCommand`, `EquipSensorCommand`, `TriggerActionCommand`, `StyleEntityCommand`). L'AST est totalement indépendant de la syntaxe textuelle et peut être testé directement en Java.
- **Syntaxe concrète et analyseur (`dsl.parser`, ANTLR 4)** : une grammaire dédiée reconnaissant des instructions lisibles (ex. `create beacon B-06 at (40, 25) speed 1.4 movement sinusoidal(3.0, 0.1) ; equip B-06 with temperature, salinity ; style B-06 color #00A870 ;`). Le parseur transforme le flux de tokens en arbre syntaxique concret puis un visiteur ANTLR construit l'AST typé tout en signalant les erreurs lexicales/syntaxiques avec numéro de ligne.
- **Interpréteur (`dsl.interpreter.SimulationInterpreter`)** : parcourt l'AST et agit sur `SimulationEngine` / `Board` (ajout ou suppression d'entités, mise à jour dynamique de `MovementStrategy` ou de `Sensor`, déclenchement d'une remontée forcée, personnalisation de la couleur dans `BeaconDashboard` via un événement dédié).

### 7.2. Persistance et reprise d'une simulation

La sauvegarde d'une simulation en cours ne doit pas se limiter à sa configuration initiale : elle doit capturer un instantané cohérent de l'ensemble du graphe d'objets afin qu'après fermeture complète et redémarrage, la simulation reprenne exactement au même point.

- **Moment de sauvegarde cohérent** : la capture s'effectue exclusivement entre deux pas complets de `SimulationEngine.step(dt)` (sur le thread Swing EDT, timer temporairement mis en pause), garantissant qu'aucune entité n'est dans un état intermédiaire à moitié mis à jour.
- **Format ouvert et DTO dédiés (JSON)** : plutôt que la sérialisation binaire Java (fragile face aux évolutions de classes et aux références Swing), un modèle de DTO sérialisables en JSON conservera : les dimensions du `Board`, `elapsedSeconds`, le compteur séquentiel des satellites (`NEXT_SATELLITE_NUMBER`), toutes les entités avec leur position, vitesse, capacité, mesures complètes (y compris `sensorLabel` et type de `MeasureValue`), la stratégie de mouvement avec son état interne (`baseY` et `elapsed` pour `SinusoidalMovement`), et l'état courant de chaque balise (`lastPosition`, `lastMeasureTime`, et pour `TransmittingState` le `transferBuffer` ainsi que l'identifiant du `targetSatellite`).
- **Préservation des relations entre objets** : la relation entre une balise en `TransmittingState` et son `targetSatellite` verrouillé est sérialisée via le label unique du satellite, puis résolue en deux passes lors de la restauration (1. instanciation des satellites et balises ; 2. reconnexion des références croisées et réinjection de l'`EventHandler` persistant dans le `Board` restauré).

---

## 8. Démarche de conception et justification des choix

Chaque choix d'architecture a été guidé par trois critères : la séparation nette des responsabilités, la lisibilité immédiate du domaine et la capacité d'évolution sans modification du cœur existant. Le tableau ci-dessous résume les décisions majeures et leur justification.

| Problème de conception | Choix retenu | Alternative écartée | Justification & bénéfice d'évolutivité |
| --- | --- | --- | --- |
| **Découplage Modèle ↔ Vue** | Bus `EventHandler` + `AbstractEvent` porté par `SimulationEngine` et partagé avec `Board` | Appels directs Swing depuis `core` ou double système `SimulationListener` + `EventHandler` | Un seul mécanisme *Observer* cohérent ; `core` reste 100 % testable sans UI ; les abonnements survivent aux `reset()`. |
| **Diversité des trajectoires** | Patron *Strategy* (`MovementStrategy`) | Sous-classes `HorizontalBeacon`, `SinusoidalBeacon`, etc. | Évite l'explosion combinatoire (balise/satellite × mouvement) et permet de changer de trajectoire à chaud (utile pour le DSL). |
| **Alternance des activités d'une balise** | Patron *State* (4 classes implémentant `BeaconState`) | `Enum` + gros bloc `switch`/`if` dans `Beacon.update()` | Chaque phase encapsule sa vitesse, ses gardes et ses variables (`targetSatellite`, `transferBuffer`) ; ajout d'un nouvel état isolé. |
| **Extensibilité des instruments** | Hiérarchie `Sensor` + interface `MeasureValue` + `sensorLabel` sur `Measure` | Attributs figés (`double temp`, `double salinity`) ou déduction par modulo `i % sensors.size()` | Nouveau capteur / type de donnée ajoutable sans toucher à `Beacon` ni au stockage ; attribution exacte même en cas de saturation. |
| **Capacité et échanges réalistes** | `capacity` remontée dans `BoardElement`, transfert progressif (`25 mes./s`), libération sur saturation/perte de portée, renouvellement au wrap | Transfert instantané en 1 tick et mémoire satellite infinie | Rend visible la disponibilité dynamique des satellites, le déroulement réel du transfert et évite tout blocage de balise. |
| **Gestion du temps** | Temps simulé discret à pas variable `dt` (`step(dt)`) piloté par `Timer` 60 ms | Threads dédiés par entité avec `Thread.sleep()` | Déterminisme complet pour les tests unitaires, vitesse réglable (`0,1×`–`3,0×`), absence de race conditions Swing et sauvegarde cohérente entre deux pas. |

---

*Projet Satellites et balises — Documentation technique et UML (Miossec Maël)*
