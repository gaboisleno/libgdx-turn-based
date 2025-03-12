I'll try to document the most important topics here.

    A Room/World/Stage (whatever you prefer to call it) is composed of:
        GUI
        Stage itself
        Game Manager

1.1 GUI
The GUI is a Stage object that contains all the user interface elements such as messages, buttons, tables, etc.
This class also implements a PhaseListener to receive a signal every time the world changes turns or something important happens.

1.2 Stage
The main stage where all the actors reside. This class generates the world using a MapBuilder class.
The MapBuilder checks the Tiled file and loads all the objects, units, walls, and other elements into the stage.

1.3 Game Manager
The Game Manager is not an actor, but this singleton is used to connect the GUI with the units in the stage.