package com.seleniumide.ui.panels;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dedicated console panel for runtime logs with simple toolbar
 */
public class ConsolePanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(ConsolePanel.class);

    private final TextArea consoleArea;
    private final CheckBox autoScroll;

    public ConsolePanel() {
        super(6);
        setPadding(new Insets(6));
        setStyle("-fx-border-color: #d0d0d0; -fx-background-color: transparent;");

        HBox toolbar = new HBox(8);
        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> clear());

        autoScroll = new CheckBox("Auto Scroll");
        autoScroll.setSelected(true);

        toolbar.getChildren().addAll(clearBtn, autoScroll);

        consoleArea = new TextArea();
        consoleArea.setEditable(false);
        consoleArea.setWrapText(false);
        consoleArea.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 11px;");
        VBox.setVgrow(consoleArea, Priority.ALWAYS);

        getChildren().addAll(toolbar, consoleArea);
    }

    public void appendLog(String line) {
        if (line == null) return;
        consoleArea.appendText(line + "\n");
        if (autoScroll.isSelected()) {
            consoleArea.setScrollTop(Double.MAX_VALUE);
        }
    }

    public void clear() {
        consoleArea.clear();
    }

    public TextArea getTextArea() {
        return consoleArea;
    }
}
