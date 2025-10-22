package com.gabo.tbdemo.stages.gui;

public class GuiService {
    private static GuiService instance;
    private GUI gui;

    public boolean isMessageShowing = false;

    public static GuiService getInstance() {
        if (instance == null) {
            instance = new GuiService();
        }
        return instance;
    }

    public void setGui(GUI gui) {
        this.gui = gui;
    }

    public void showMessage(String message) {
        isMessageShowing = true;
        this.gui.showMessage(message, () -> {
            isMessageShowing = false;
        });
    }
}
