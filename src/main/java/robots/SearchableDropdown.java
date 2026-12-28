package robots;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class SearchableDropdown<T> {
    private final ComboBox<T> comboBox;
    private final List<T> allItems = new ArrayList<>();
    private final Function<String, T> parser;
    private final Consumer<T> onSelected;

    private boolean selectingValue = false;
    private boolean filteringItems = false;

    public SearchableDropdown( ComboBox<T> comboBox, Function<String, T> parser, Consumer<T> onSelected) {
        this.comboBox = comboBox;
        this.parser = parser;
        this.onSelected = onSelected;
        configure();
    }

    public void setItems(Collection<T> items, T preferredSelection) {
        allItems.clear();
        if (items != null) { allItems.addAll(items); }

        filteringItems = true;
        try {
            comboBox.getItems().setAll(allItems);
            if (allItems.isEmpty()) {
                comboBox.getSelectionModel().clearSelection();
                comboBox.setValue(null);
                comboBox.getEditor().clear();
            } else if (preferredSelection != null && allItems.contains(preferredSelection)) {
                comboBox.getSelectionModel().select(preferredSelection);
            } else {
                comboBox.setValue(null);
            }
        } finally {
            filteringItems = false;
        }
    }

    public T getCurrentValue() {
        return resolveValue(comboBox.getValue());
    }

    private void configure() {
        comboBox.setEditable(true);
        comboBox.setConverter(new StringConverter<>() {
            @Override public String toString(T value) {
                return value == null ? "" : String.valueOf(value);
            }

            @Override public T fromString(String text) {
                if (text == null || text.isBlank()) {
                    return null;
                }
                T parsed = parser.apply(text.trim());
                return parsed != null ? parsed : comboBox.getValue();
            }
        });

        TextField editor = comboBox.getEditor();
        editor.textProperty().addListener((obs, oldText, query) -> {
             if (selectingValue || filteringItems) { return; }
            Platform.runLater(this::filterItems);
        });

        comboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            T resolved = resolveValue(newVal);
            if (selectingValue || filteringItems || resolved == null || !allItems.contains(resolved)) return;
            selectingValue = true;
            try {
                comboBox.hide();
                onSelected.accept(resolved);
            } finally {
                String textVal = String.valueOf(resolved);
                Platform.runLater(() -> {
                    try {
                        comboBox.getItems().setAll(allItems);
                        comboBox.setVisibleRowCount(allItems.size());
                        comboBox.getSelectionModel().select(resolved);
                        editor.setText(textVal);
                        editor.deselect();
                        editor.positionCaret(textVal.length());
                        if (comboBox.getParent() != null) {
                            comboBox.getParent().requestFocus();
                        }
                    } finally {
                        selectingValue = false;
                    }
                });
            }
        });
    }

    private void filterItems() {
        if (selectingValue || filteringItems) return;
        TextField editor = comboBox.getEditor();
        String typed = editor.getText() == null ? "" : editor.getText();
        String searched = typed.trim().toLowerCase();
        int caret = editor.getCaretPosition();

        List<T> validSearches = searched.isEmpty()
            ? allItems
            : allItems.stream()
                .filter(item -> String.valueOf(item).toLowerCase().contains(searched.toLowerCase()))
                .toList();

        filteringItems = true;
        try {
            comboBox.getItems().setAll(validSearches);
        } finally {
            Platform.runLater(() -> {
                try {
                    if (!searched.equals(editor.getText())) {
                        editor.setText(searched);
                        editor.positionCaret(Math.max(0, Math.min(caret + 1, searched.length())));
                    }
                    comboBox.hide();
                    comboBox.setVisibleRowCount(Math.max(1, Math.min(validSearches.size(), 25)));
                    comboBox.show();
                } finally {
                    filteringItems = false;
                }
            });
        }
    }

    private T resolveValue(Object raw) {
        if (raw == null) {
            return null;
        }
        if (!allItems.isEmpty() && allItems.get(0).getClass().isInstance(raw)) {
            @SuppressWarnings("unchecked")
            T typed = (T) raw;
            return typed;
        }
        if (raw instanceof String s) {
            return parser.apply(s.trim());
        }
        return null;
    }
}
