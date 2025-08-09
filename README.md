I'll try to document the most important topics here.

    A Room/World/Stage (whatever you prefer to call it) is composed of:
        GUI
        Stage itself
        Game Manager

# Game Screen

1. **GUI**  
   The GUI is a Stage object that contains all the user interface elements such as messages, buttons, tables, etc.  
   This class also implements a PhaseListener to receive a signal every time the world changes turns or something important happens.
   When a Unit is focused, if the unit is a player unit, the UI will render one button for each action in the unit.

1. **Stage**  
   The main stage where all the actors reside. This class generates the world using a MapBuilder class.  
   The MapBuilder checks the Tiled file and loads all the objects, units, walls, and other elements into the stage.
   The stage also detect click events and notify to game manager.

1. **Game Manager**  
   The Game Manager is not an actor, but this singleton is used to connect the GUI and World with the units in the stage.  
   The Game Manager also receives events like clicks from the stage and notifies the selected unit.

# Units

Unit aims to be the base class for all the others player units.
A list of Vector2 positions representing the unit's attack range. Ideal for implementing various attack patterns.

1. **Player Units**
   A Hero or Warrior or Wizard should extend from Unit.
   A unit has a list of actions.
   Actions uses the command pattern to trigger different methods.

1. **Enemy Units**
   EUnit should be used as enemy for example, because this will be managed by the CPU and events will be different from the Unit.

- Unit
  - PlayerUnit
    - Archer
    - Knight
    - Wizard
  - EnemyUnit
    - Thief

# Actions

Actions represent the possible commands or abilities that a unit can perform during its turn. The system uses the Command Pattern, allowing each action to encapsulate its own logic and state.
Each action can have a target or not.
BaseAction is the base class where the other actions will extend.
Action are separated in two steps:

- Start
- Target Selected

Some actions don't require a target, so that will be resolved in the start() method.
On the other hand, when an action requires a target, the GameManager stores the current action, waiting for a valid target, and onTargetSelected() will be called.

Unit.class have a click listener and will execute the pending action if exist one.

# Game Architecture

In the stage, the tree of objects would be like this:

- Game Screen
  - Gui Stage (menu,buttons,etc)
  - World Stage
    - Enemy Group
      - Thief
    - Player Group
      - Knight
      - Archer
      - Wizard
    - Cursor
    - Life bars (in game ui)
  - Game Manager Singleton

# Build

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3.
- `html`: Web platform using GWT and WebGL. Supports only Java projects.

## Gradle

This project uses [Gradle](https://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `--continue`: when using this flag, errors will not stop the tasks from running.
- `--daemon`: thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: when using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: this flag forces validation of all dependencies. Useful for snapshot versions.
- `build`: builds sources and archives of every project.
- `cleanEclipse`: removes Eclipse project data.
- `cleanIdea`: removes IntelliJ project data.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `eclipse`: generates Eclipse project data.
- `html:dist`: compiles GWT sources. The compiled application can be found at `html/build/dist`: you can use any HTTP server to deploy it.
- `html:superDev`: compiles GWT sources and runs the application in SuperDev mode. It will be available at [localhost:8080/html](http://localhost:8080/html). Use only during development.
- `idea`: generates IntelliJ project data.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/lib`.
- `lwjgl3:run`: starts the application.
- `test`: runs unit tests (if any).

Html dist for example the next command:
`./gradlew html:dist`

Will result in:
`.\html\build\dist`
