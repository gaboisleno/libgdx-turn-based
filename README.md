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
1. **Player Units**
    Unit aims to be the base class for all the others player units. A Hero or Warrior or Wizard should extend from Unit.
    A unit has a list of actions.
    Actions uses the command pattern to trigger different methods.

1. **Enemy Units**
    EUnit should be used as enemy for example, because this will be managed by the CPU and events will be different from the Unit.