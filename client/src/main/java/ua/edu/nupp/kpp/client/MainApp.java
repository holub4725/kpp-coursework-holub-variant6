package ua.edu.nupp.kpp.client;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainApp extends Application {
    private static final Logger LOG = Logger.getLogger(MainApp.class.getName());
    private final HttpRoadDefectsClient api = new HttpRoadDefectsClient();

    private final TableView<Location> locations = new TableView<>();
    private final TableView<Defect> defects = new TableView<>();
    private final TableView<WorkOrder> workOrders = new TableView<>();
    private final TableView<Crew> crews = new TableView<>();

    private final Label locationsStatus = new Label("Оновлення ще не виконувалось");
    private final Label defectsRefreshResult = new Label("Оновлення ще не виконувалось");
    private final Label workOrdersStatus = new Label("Оновлення ще не виконувалось");
    private final Label crewsStatus = new Label("Оновлення ще не виконувалось");

    private final ProgressBar importProgress = new ProgressBar(0);
    private final Label importStatus = new Label("CSV не імпортовано");

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane(
                new Tab("Локації", locationPane()),
                new Tab("Дефекти", defectPane()),
                new Tab("Наряди", workOrderPane()),
                new Tab("Бригади", crewPane())
        );
        tabs.getTabs().forEach(t -> t.setClosable(false));
        stage.setScene(new Scene(tabs, 1100, 660));
        stage.setTitle("Моніторинг дефектів дорожньої інфраструктури");
        stage.show();
        refreshAll();
    }

    @SuppressWarnings("unused")
    private int importDefects() throws IOException {
        Path file = Path.of("sample-data", "defects.csv");
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        int imported = 0;

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(";", -1);
            if (parts.length != 6) {
                throw new IllegalArgumentException("Некоректна кількість стовпців: " + parts.length);
            }

            long locationId = Long.parseLong(parts[0].trim());
            String description = parts[1].trim();
            String state = parts[2].trim();
            double f1 = Double.parseDouble(parts[3].trim());
            double f2 = Double.parseDouble(parts[4].trim());
            double f3 = Double.parseDouble(parts[5].trim());

            api.addDefect(new Defect(null, locationId, description, state, f1, f2, f3, 0.0));
            imported++;
        }
        return imported;
    }

    private Pane locationPane() {
        locations.getColumns().setAll(
                col("ID", "id"),
                col("Код", "code"),
                col("Назва", "name"),
                col("Район", "district")
        );

        TextField code = new TextField();
        TextField name = new TextField();
        TextField district = new TextField();

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button refresh = new Button("Оновити");

        add.setOnAction(e -> safe(() -> {
            api.addLocation(new Location(null, code.getText().trim(), name.getText().trim(), district.getText().trim()));
            refreshLocations();
        }));

        update.setOnAction(e -> safe(() -> {
            Location l = selected(locations);
            l.setCode(code.getText().trim());
            l.setName(name.getText().trim());
            l.setDistrict(district.getText().trim());
            api.updateLocation(l);
            refreshLocations();
        }));

        delete.setOnAction(e -> safe(() -> {
            api.deleteLocation(selected(locations).getId());
            refreshLocations();
        }));

        refresh.setOnAction(e -> refreshLocations());

        locations.getSelectionModel().selectedItemProperty().addListener((o, a, l) -> {
            if (l != null) {
                code.setText(nullToEmpty(l.getCode()));
                name.setText(nullToEmpty(l.getName()));
                district.setText(nullToEmpty(l.getDistrict()));
            }
        });

        VBox tableBox = new VBox(8, locations, locationsStatus);
        VBox.setVgrow(locations, Priority.ALWAYS);

        VBox form = new VBox(8,
                new Label("Код"), code,
                new Label("Назва"), name,
                new Label("Район"), district,
                buttonRow(add, update, delete, refresh)
        );

        return layout(tableBox, form);
    }

    private Pane defectPane() {
        defects.getColumns().setAll(
                col("ID", "id"),
                col("Location", "locationId"),
                col("Опис", "description"),
                col("Стан", "state"),
                col("F1", "f1"),
                col("F2", "f2"),
                col("F3", "f3"),
                col("Індекс", "integralIndex")
        );

        TextField locationId = new TextField();
        TextField description = new TextField();
        TextField state = new TextField();
        TextField f1 = new TextField();
        TextField f2 = new TextField();
        TextField f3 = new TextField();
        TextField integralIndex = new TextField();

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button refresh = new Button("Оновити");
        Button importCsv = new Button("Імпортувати CSV");

        importCsv.setOnAction(e -> {
            importCsv.setDisable(true);
            ImportDefectsTask task = new ImportDefectsTask(
                    Path.of("sample-data", "defects.csv"), api);

            importProgress.progressProperty().unbind();
            importStatus.textProperty().unbind();
            importProgress.progressProperty().bind(task.progressProperty());
            importStatus.textProperty().bind(task.messageProperty());

            task.setOnSucceeded(ev -> {
                importProgress.progressProperty().unbind();
                importStatus.textProperty().unbind();
                int count = task.getValue() == null ? 0 : task.getValue();
                importProgress.setProgress(1.0);
                importStatus.setText("Готово. Імпортовано: " + count);
                importCsv.setDisable(false);
                refreshDefects();
            });

            task.setOnFailed(ev -> {
                importProgress.progressProperty().unbind();
                importStatus.textProperty().unbind();
                importCsv.setDisable(false);
                Throwable ex = task.getException();
                String msg = (ex == null || ex.getMessage() == null || ex.getMessage().isBlank())
                        ? "Помилка під час імпорту CSV"
                        : ex.getMessage();
                importStatus.setText("Помилка імпорту: " + msg);
                LOG.log(Level.WARNING, "Помилка фонового CSV-імпорту", ex);
                showError(ex);
            });

            task.setOnCancelled(ev -> {
                importProgress.progressProperty().unbind();
                importStatus.textProperty().unbind();
                importCsv.setDisable(false);
                importStatus.setText("Імпорт скасовано; частина записів могла бути збережена");
            });

            Thread worker = new Thread(task, "csv-import-defects");
            worker.setDaemon(true);
            worker.start();
        });

        importProgress.setMaxWidth(Double.MAX_VALUE);
        HBox statusBar = new HBox(10, importProgress, importStatus, defectsRefreshResult);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(importProgress, Priority.ALWAYS);

        VBox tableBox = new VBox(8, defects, statusBar);
        VBox.setVgrow(defects, Priority.ALWAYS);

        add.setOnAction(e -> safe(() -> {
            api.addDefect(readDefect(null, locationId, description, state, f1, f2, f3, integralIndex));
            refreshDefects();
        }));

        update.setOnAction(e -> safe(() -> {
            Defect d = selected(defects);
            api.updateDefect(readDefect(d.getId(), locationId, description, state, f1, f2, f3, integralIndex));
            refreshDefects();
        }));

        delete.setOnAction(e -> safe(() -> {
            api.deleteDefect(selected(defects).getId());
            refreshDefects();
        }));

        refresh.setOnAction(e -> refreshDefects());

        defects.getSelectionModel().selectedItemProperty().addListener((o, a, d) -> {
            if (d != null) {
                locationId.setText(String.valueOf(d.getLocationId()));
                description.setText(nullToEmpty(d.getDescription()));
                state.setText(nullToEmpty(d.getState()));
                f1.setText(String.valueOf(d.getF1()));
                f2.setText(String.valueOf(d.getF2()));
                f3.setText(String.valueOf(d.getF3()));
                integralIndex.setText(String.valueOf(d.getIntegralIndex()));
            }
        });

        VBox form = new VBox(6,
                new Label("ID ділянки"), locationId,
                new Label("Опис"), description,
                new Label("Стан"), state,
                new Label("F1"), f1,
                new Label("F2"), f2,
                new Label("F3"), f3,
                new Label("Інтегральний індекс"), integralIndex,
                buttonRow(add, update, delete, refresh, importCsv)
        );
        return layout(tableBox, form);
    }

    private Pane workOrderPane() {
        workOrders.getColumns().setAll(
                col("ID", "id"),
                col("Defect", "defectId"),
                col("Crew", "crewId"),
                col("Опис", "description"),
                col("Дата", "plannedDate")
        );

        TextField defectId = new TextField();
        TextField crewId = new TextField();
        TextField description = new TextField();
        TextField plannedDate = new TextField();
        plannedDate.setPromptText("2026-12-20");

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button refresh = new Button("Оновити");

        add.setOnAction(e -> safe(() -> {
            long dId = parseLongField(defectId, "ID дефекту");
            long cId = parseLongField(crewId, "ID бригади");
            String desc = requireNonBlank(description.getText(), "Опис");
            String date = requireDateIso(plannedDate.getText(), "Дата YYYY-MM-DD");
            api.addWorkOrder(new WorkOrder(null, dId, cId, desc, date));
            refreshWorkOrders();
        }));

        update.setOnAction(e -> safe(() -> {
            WorkOrder w = selected(workOrders);
            long dId = parseLongField(defectId, "ID дефекту");
            long cId = parseLongField(crewId, "ID бригади");
            String desc = requireNonBlank(description.getText(), "Опис");
            String date = requireDateIso(plannedDate.getText(), "Дата YYYY-MM-DD");
            api.updateWorkOrder(new WorkOrder(w.getId(), dId, cId, desc, date));
            refreshWorkOrders();
        }));

        delete.setOnAction(e -> safe(() -> {
            api.deleteWorkOrder(selected(workOrders).getId());
            refreshWorkOrders();
        }));

        refresh.setOnAction(e -> refreshWorkOrders());

        workOrders.getSelectionModel().selectedItemProperty().addListener((o, a, w) -> {
            if (w != null) {
                defectId.setText(String.valueOf(w.getDefectId()));
                crewId.setText(String.valueOf(w.getCrewId()));
                description.setText(nullToEmpty(w.getDescription()));
                plannedDate.setText(nullToEmpty(w.getPlannedDate()));
            }
        });

        VBox tableBox = new VBox(8, workOrders, workOrdersStatus);
        VBox.setVgrow(workOrders, Priority.ALWAYS);

        VBox form = new VBox(8,
                new Label("ID дефекту"), defectId,
                new Label("ID бригади"), crewId,
                new Label("Опис"), description,
                new Label("Дата YYYY-MM-DD"), plannedDate,
                buttonRow(add, update, delete, refresh)
        );

        return layout(tableBox, form);
    }

    private String requireDateIso(String text, String s) {
        return null;
    }

    private String requireNonBlank(String text, String опис) {
        return null;
    }

    private Pane crewPane() {
        crews.getColumns().setAll(
                col("ID", "id"),
                col("Код", "code"),
                col("Назва", "name"),
                col("Кількість осіб", "membersCount")
        );

        TextField code = new TextField();
        TextField name = new TextField();
        TextField membersCount = new TextField();

        Button add = new Button("Додати");
        Button update = new Button("Змінити");
        Button delete = new Button("Видалити");
        Button refresh = new Button("Оновити");

        add.setOnAction(e -> safe(() -> {
            String c = requireNonBlank(code.getText(), "Код");
            String n = requireNonBlank(name.getText(), "Назва");
            int count = parseIntField(membersCount, "Кількість осіб");
            if (count <= 0) {
                throw new IllegalArgumentException("Кількість осіб має бути більшою за 0");
            }
            api.addCrew(new Crew(null, c, n, count));
            refreshCrews();
        }));

        update.setOnAction(e -> safe(() -> {
            Crew selectedCrew = selected(crews);
            String c = requireNonBlank(code.getText(), "Код");
            String n = requireNonBlank(name.getText(), "Назва");
            int count = parseIntField(membersCount, "Кількість осіб");
            if (count <= 0) {
                throw new IllegalArgumentException("Кількість осіб має бути більшою за 0");
            }
            api.updateCrew(new Crew(selectedCrew.getId(), c, n, count));
            refreshCrews();
        }));

        delete.setOnAction(e -> safe(() -> {
            api.deleteCrew(selected(crews).getId());
            refreshCrews();
        }));

        refresh.setOnAction(e -> refreshCrews());

        crews.getSelectionModel().selectedItemProperty().addListener((o, a, c) -> {
            if (c != null) {
                code.setText(nullToEmpty(c.getCode()));
                name.setText(nullToEmpty(c.getName()));
                membersCount.setText(String.valueOf(c.getMembersCount()));
            }
        });

        VBox tableBox = new VBox(8, crews, crewsStatus);
        VBox.setVgrow(crews, Priority.ALWAYS);

        VBox form = new VBox(8,
                new Label("Код"), code,
                new Label("Назва"), name,
                new Label("Кількість осіб"), membersCount,
                buttonRow(add, update, delete, refresh)
        );

        return layout(tableBox, form);
    }

    private Defect readDefect(Long id, TextField locationId, TextField description, TextField state,
                              TextField f1, TextField f2, TextField f3, TextField integralIndex) {
        double idx = integralIndex.getText() == null || integralIndex.getText().trim().isEmpty()
                ? 0.0
                : parseDoubleField(integralIndex, "Інтегральний індекс");
        return new Defect(
                id,
                parseLongField(locationId, "ID ділянки"),
                description.getText().trim(),
                state.getText().trim(),
                parseDoubleField(f1, "F1"),
                parseDoubleField(f2, "F2"),
                parseDoubleField(f3, "F3"),
                idx
        );
    }

    private long parseLongField(TextField field, String label) {
        String raw = field.getText() == null ? "" : field.getText().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Заповніть поле: " + label);
        }
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Некоректне ціле число у полі «" + label + "»: " + raw);
        }
    }

    private int parseIntField(TextField field, String label) {
        String raw = field.getText() == null ? "" : field.getText().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Заповніть поле: " + label);
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Некоректне ціле число у полі «" + label + "»: " + raw);
        }
    }

    private double parseDoubleField(TextField field, String label) {
        String raw = field.getText() == null ? "" : field.getText().trim().replace(',', '.');
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Заповніть поле: " + label);
        }
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Некоректне число у полі «" + label + "»: " + raw);
        }
    }

    private void refreshAll() {
        refreshLocations();
        refreshDefects();
        refreshWorkOrders();
        refreshCrews();
    }

    private <T> void updateTableWithStatus(TableView<T> table, Label statusLabel, List<T> items) {
        int beforeCount = table.getItems() == null ? 0 : table.getItems().size();
        table.setItems(FXCollections.observableArrayList(items));
        int diff = items.size() - beforeCount;
        String diffText = diff > 0 ? ("+" + diff + " нових")
                : (diff < 0 ? (diff + " видалено") : "0 змін");
        String time = LocalTime.now().withNano(0).toString();
        statusLabel.setText("Оновлено [" + time + "]: всього " + items.size() + " (" + diffText + ")");
    }

    private void refreshLocations() {
        try {
            updateTableWithStatus(locations, locationsStatus, api.getLocations());
        } catch (Exception e) {
            LOG.warning(e.getMessage());
            locationsStatus.setText("Помилка оновлення [" + LocalTime.now().withNano(0) + "]");
            showError(e);
        }
    }

    private void refreshDefects() {
        try {
            updateTableWithStatus(defects, defectsRefreshResult, api.getDefects());
        } catch (Exception e) {
            LOG.warning(e.getMessage());
            defectsRefreshResult.setText("Помилка оновлення [" + LocalTime.now().withNano(0) + "]");
            showError(e);
        }
    }

    private void refreshWorkOrders() {
        try {
            updateTableWithStatus(workOrders, workOrdersStatus, api.getWorkOrders());
        } catch (Exception e) {
            LOG.warning(e.getMessage());
            workOrdersStatus.setText("Помилка оновлення [" + LocalTime.now().withNano(0) + "]");
            showError(e);
        }
    }

    private void refreshCrews() {
        try {
            updateTableWithStatus(crews, crewsStatus, api.getCrews());
        } catch (Exception e) {
            LOG.warning(e.getMessage());
            crewsStatus.setText("Помилка оновлення [" + LocalTime.now().withNano(0) + "]");
            showError(e);
        }
    }

    private <T> T selected(TableView<T> table) {
        T v = table.getSelectionModel().getSelectedItem();
        if (v == null) throw new IllegalArgumentException("Спочатку виберіть запис у таблиці");
        return v;
    }

    private void safe(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            LOG.warning(e.getMessage());
            showError(e);
        }
    }

    private void showError(Throwable e) {
        String msg = (e == null || e.getMessage() == null || e.getMessage().isBlank())
                ? "Невідома помилка"
                : e.getMessage();
        Alert d = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        d.showAndWait();
    }

    private FlowPane buttonRow(Button... buttons) {
        return new FlowPane(8, 8, buttons);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private Pane layout(Node tableArea, Pane form) {
        SplitPane p = new SplitPane(tableArea, form);
        p.setDividerPositions(0.68);
        BorderPane root = new BorderPane(p);
        root.setPadding(new Insets(10));
        return root;
    }

    private <S, T> TableColumn<S, T> col(String title, String property) {
        TableColumn<S, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(property));
        return c;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
