package com.seleniumide;

import javafx.beans.property.BooleanProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.input.KeyCombination;

/**
 * Small factory for creating the application menu bar.
 */
public final class MenuFactory {
    private MenuFactory() {}

    public static MenuBar create(EventHandler<ActionEvent> newHandler,
                                 EventHandler<ActionEvent> openHandler,
                                 EventHandler<ActionEvent> saveHandler,
                                 EventHandler<ActionEvent> configHandler,
                                 EventHandler<ActionEvent> refreshHandler,
                                 BooleanProperty saveEnabledProperty,
                                 EventHandler<ActionEvent> resetViewsHandler,
                                 EventHandler<ActionEvent> defaultThemeHandler,
                                 EventHandler<ActionEvent> darkThemeHandler,
                                 EventHandler<ActionEvent> runTestsHandler) {
       MenuBar menuBar = new MenuBar();
        
        // --- File Menu ---
        Menu fileMenu = new Menu("File");
        MenuItem newProject = new MenuItem("New Project");
        if (newHandler != null) newProject.setOnAction(newHandler);
        
        MenuItem openProject = new MenuItem("Open Project");
        if (openHandler != null) openProject.setOnAction(openHandler);
        
        MenuItem saveProject = new MenuItem("Save");
        if (saveHandler != null) saveProject.setOnAction(saveHandler);
        if (saveEnabledProperty != null) {
            saveProject.disableProperty().bind(saveEnabledProperty.not());
        }
        saveProject.setAccelerator(KeyCombination.keyCombination("Shortcut+S"));

        MenuItem saveAll = new MenuItem("Save All");
        // No handler for now
        
        MenuItem refresh = new MenuItem("Refresh");
        if (refreshHandler != null) refresh.setOnAction(refreshHandler);

        MenuItem resetViews = new MenuItem("Reset Views");
        if (resetViewsHandler != null) resetViews.setOnAction(resetViewsHandler);
        
        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(e -> javafx.application.Platform.exit());

        fileMenu.getItems().addAll(newProject, openProject, new SeparatorMenuItem(), saveProject, saveAll, new SeparatorMenuItem(), refresh, new SeparatorMenuItem(), resetViews, new SeparatorMenuItem(), exit);

        // --- Edit Menu ---
        Menu editMenu = new Menu("Edit");
        editMenu.getItems().addAll(
                new MenuItem("Undo"),
                new MenuItem("Redo"),
                new SeparatorMenuItem(),
                new MenuItem("Cut"),
                new MenuItem("Copy"),
                new MenuItem("Paste")
        );

        // --- View Menu ---
        Menu viewMenu = new Menu("View");
        Menu themesMenu = new Menu("Themes");
        MenuItem defaultTheme = new MenuItem("Default Theme");
        if (defaultThemeHandler != null) defaultTheme.setOnAction(defaultThemeHandler);
        MenuItem darkTheme = new MenuItem("Dark Theme");
        if (darkThemeHandler != null) darkTheme.setOnAction(darkThemeHandler);
        themesMenu.getItems().addAll(defaultTheme, darkTheme);
        
        viewMenu.getItems().addAll(
                new MenuItem("Zoom In"),
                new MenuItem("Zoom Out"),
                new SeparatorMenuItem(),
                new CheckMenuItem("Show Toolbar"),
                new CheckMenuItem("Show Status Bar"),
                new SeparatorMenuItem(),
                themesMenu
        );

        // --- Tools Menu ---
        Menu toolsMenu = new Menu("Tools");
        MenuItem config = new MenuItem("Config...");
        if (configHandler != null) config.setOnAction(configHandler);
        toolsMenu.getItems().addAll(
                config,
                new MenuItem("Options..."),
                new MenuItem("Manage Plugins...")
        );

        // --- Help Menu ---
        Menu helpMenu = new Menu("Help");
        helpMenu.getItems().addAll(
                new MenuItem("About SeleniumIDE")
        );
        menuBar.getMenus().addAll(fileMenu, editMenu, viewMenu, toolsMenu, helpMenu);
        return menuBar;
    }
}
