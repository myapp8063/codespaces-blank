package com.apitestingide.util;

import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;
import org.reactfx.Subscription;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonSyntaxHighlighter {

    private static final Pattern JSON_SYNTAX_PATTERN = Pattern.compile(
            "(?<KEY>\"(?:\\\\\"|[^\"])*?\"\\s*):"
            + "|(?<STRING>\"(?:\\\\\"|[^\"])*?\")"
            + "|(?<NUMBER>\\b-?\\d+(\\.\\d+)?([eE][-+]?\\d+)?\\b)"
            + "|(?<BOOLEAN>\\b(true|false)\\b)"
            + "|(?<NULL>\\bnull\\b)"
            + "|(?<BRACE>[\\[\\]{}])"
    );

    public static Subscription applyHighlighting(CodeArea codeArea) {
        return codeArea
                .multiPlainChanges()
                .successionEnds(Duration.ofMillis(500))
                .subscribe(ignore -> codeArea.setStyleSpans(0, computeHighlighting(codeArea.getText())));
    }

    public static StyleSpans<Collection<String>> computeHighlighting(String text) {
        Matcher matcher = JSON_SYNTAX_PATTERN.matcher(text);
        int lastKwEnd = 0;
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();
        while (matcher.find()) {
            String styleClass =
                    matcher.group("KEY") != null ? "json-key" :
                    matcher.group("STRING") != null ? "json-string" :
                    matcher.group("NUMBER") != null ? "json-number" :
                    matcher.group("BOOLEAN") != null ? "json-boolean" :
                    matcher.group("NULL") != null ? "json-null" :
                    matcher.group("BRACE") != null ? "json-brace" :
                    null; // never happens
            if (styleClass != null) {
                spansBuilder.add(Collections.emptyList(), matcher.start() - lastKwEnd);
                spansBuilder.add(Collections.singleton(styleClass), matcher.end() - matcher.start());
                lastKwEnd = matcher.end();
            }
        }
        spansBuilder.add(Collections.emptyList(), text.length() - lastKwEnd);
        return spansBuilder.create();
    }
}