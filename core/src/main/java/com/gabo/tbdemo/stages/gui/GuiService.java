package com.gabo.tbdemo.stages.gui;

public class GuiService {
    private static GuiService instance;
    private GuiStage gui;

    public boolean isMessageShowing = false;

    public static GuiService getInstance() {
        if (instance == null) {
            instance = new GuiService();
        }
        return instance;
    }

    public void setGui(GuiStage gui) {
        this.gui = gui;
    }

    public void showMessage(String message) {
        isMessageShowing = true;
        this.gui.showMessage(message, () -> {
            isMessageShowing = false;
        });
    }
}
