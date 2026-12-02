package ua.edu.nupp.kpp.client;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.nio.file.Path;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.logging.Logger;

import javafx.scene.Node;

public class MainApp extends Application {
    private static final Logger LOG = Logger.getLogger(MainApp.class.getName());
    private final HttpRoadDefectsClient api = new HttpRoadDefectsClient();
    private final TableView<Location> locations = new TableView<>();
    private final TableView<Defect> defects = new TableView<>();
    private final TableView<WorkOrder> workOrders = new TableView<>();
    private final TableView<Crew> crews = new TableView<>();

    @Override public void start(Stage stage) {
        TabPane tabs = new TabPane(
                new Tab("Локації", locationPane()),
                new Tab("Дефекти", defectPane()),
                new Tab("Наряди", workOrderPane()),
                new Tab("Бригади", crewPane())
        );
        tabs.getTabs().forEach(t -> t.setClosable(false));
        stage.setScene(new Scene(tabs, 1050, 650));
        stage.setTitle("Моніторинг дефектів дорожньої інфраструктури");
        stage.show();
        refreshAll();
    }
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
        TextField code = new TextField(), name = new TextField(), district = new TextField();
        Button add = new Button("Додати"), update = new Button("Змінити"), delete = new Button("Видалити"), refresh = new Button("Оновити"), importCsv = new Button("Імпорт CSV");

        add.setOnAction(e -> safe(() -> {
            api.addLocation(new Location(null, code.getText(), name.getText(), district.getText()));
            refreshLocations();
        }));

        update.setOnAction(e -> safe(() -> {
            Location l = selected(locations);
            l.setCode(code.getText());
            l.setName(name.getText());
            l.setDistrict(district.getText());
            api.updateLocation(l);
            refreshLocations();
        }));

        delete.setOnAction(e -> safe(() -> {
            api.deleteLocation(selected(locations).getId());
            refreshAll();
        }));

        refresh.setOnAction(e -> refreshLocations());

        locations.getSelectionModel().selectedItemProperty().addListener((o, a, l) -> {
            if (l != null) {
                code.setText(l.getCode());
                name.setText(l.getName());
                district.setText(l.getDistrict());
            }
        });

        return layout(locations, new VBox(8,
                new Label("Код"), code,
                new Label("Назва"), name,
                new Label("Район"), district,
                new HBox(8, add, update, delete, refresh)
        ));
    }
    private final ProgressBar importProgress = new ProgressBar(0);
    private final Label importStatus = new Label("");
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
        TextField locationId = new TextField(), description = new TextField(), state = new TextField(),
                f1 = new TextField(), f2 = new TextField(), f3 = new TextField(), integralIndex = new TextField();
        Button add = new Button("Додати"), update = new Button("Змінити"), delete = new Button("Видалити"), refresh = new Button("Оновити"), importCsv = new Button("Імпорт CSV");;

        importCsv.setOnAction(e -> safe(() -> {
            try {
                importProgress.setProgress(0.2);
                importStatus.setText("Імпорт...");
                int count = importDefects();
                importProgress.setProgress(1.0);
                importStatus.setText("Готово. Імпортовано: " + count);
                refreshDefects();
            } catch (IOException ex) {
                throw new RuntimeException("Помилка читання CSV: " + ex.getMessage(), ex);
            }
        }));

        importProgress.setMaxWidth(Double.MAX_VALUE);
        HBox statusBar = new HBox(10, importProgress, importStatus);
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
            refreshAll();
        }));
        refresh.setOnAction(e -> refreshDefects());

        defects.getSelectionModel().selectedItemProperty().addListener((o, a, d) -> {
            if (d != null) {
                locationId.setText("" + d.getLocationId());
                description.setText(d.getDescription());
                state.setText(d.getState());
                f1.setText("" + d.getF1());
                f2.setText("" + d.getF2());
                f3.setText("" + d.getF3());
                integralIndex.setText("" + d.getIntegralIndex());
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
                new HBox(8, add, update, delete, refresh, importCsv)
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
        TextField defectId = new TextField(), crewId = new TextField(), description = new TextField(), plannedDate = new TextField();
        Button add = new Button("Додати"), update = new Button("Змінити"), delete = new Button("Видалити"), refresh = new Button("Оновити");

        add.setOnAction(e -> safe(() -> {
            api.addWorkOrder(new WorkOrder(null, Long.parseLong(defectId.getText()), Long.parseLong(crewId.getText()), description.getText(), plannedDate.getText()));
            refreshWorkOrders();
        }));
        update.setOnAction(e -> safe(() -> {
            WorkOrder w = selected(workOrders);
            api.updateWorkOrder(new WorkOrder(w.getId(), Long.parseLong(defectId.getText()), Long.parseLong(crewId.getText()), description.getText(), plannedDate.getText()));
            refreshWorkOrders();
        }));
        delete.setOnAction(e -> safe(() -> {
            api.deleteWorkOrder(selected(workOrders).getId());
            refreshAll();
        }));
        refresh.setOnAction(e -> refreshWorkOrders());

        workOrders.getSelectionModel().selectedItemProperty().addListener((o, a, w) -> {
            if (w != null) {
                defectId.setText("" + w.getDefectId());
                crewId.setText("" + w.getCrewId());
                description.setText(w.getDescription());
                plannedDate.setText(w.getPlannedDate());
            }
        });

        return layout(workOrders, new VBox(8,
                new Label("ID дефекту"), defectId,
                new Label("ID бригади"), crewId,
                new Label("Опис"), description,
                new Label("Дата YYYY-MM-DD"), plannedDate,
                new HBox(8, add, update, delete, refresh)
        ));
    }

    private Pane crewPane() {
        crews.getColumns().setAll(
                col("ID", "id"),
                col("Код", "code"),
                col("Назва", "name"),
                col("Кількість осіб", "membersCount")
        );
        TextField code = new TextField(), name = new TextField(), membersCount = new TextField();
        Button add = new Button("Додати"), update = new Button("Змінити"), delete = new Button("Видалити"), refresh = new Button("Оновити");

        add.setOnAction(e -> safe(() -> {
            api.addCrew(new Crew(null, code.getText(), name.getText(), Integer.parseInt(membersCount.getText())));
            refreshCrews();
        }));
        update.setOnAction(e -> safe(() -> {
            Crew c = selected(crews);
            api.updateCrew(new Crew(c.getId(), code.getText(), name.getText(), Integer.parseInt(membersCount.getText())));
            refreshCrews();
        }));
        delete.setOnAction(e -> safe(() -> {
            api.deleteCrew(selected(crews).getId());
            refreshAll();
        }));
        refresh.setOnAction(e -> refreshCrews());

        crews.getSelectionModel().selectedItemProperty().addListener((o, a, c) -> {
            if (c != null) {
                code.setText(c.getCode());
                name.setText(c.getName());
                membersCount.setText("" + c.getMembersCount());
            }
        });

        return layout(crews, new VBox(8,
                new Label("Код"), code,
                new Label("Назва"), name,
                new Label("Кількість осіб"), membersCount,
                new HBox(8, add, update, delete, refresh)
        ));
    }

    private Defect readDefect(Long id, TextField locationId, TextField description, TextField state,
                              TextField f1, TextField f2, TextField f3, TextField integralIndex) {
        return new Defect(
                id,
                Long.parseLong(locationId.getText()),
                description.getText(),
                state.getText(),
                Double.parseDouble(f1.getText()),
                Double.parseDouble(f2.getText()),
                Double.parseDouble(f3.getText()),
                Double.parseDouble(integralIndex.getText())
        );
    }

    private void refreshAll() {
        refreshLocations();
        refreshDefects();
        refreshWorkOrders();
        refreshCrews();
    }

    private void refreshLocations() {
        safe(() -> locations.setItems(FXCollections.observableArrayList(api.getLocations())));
    }

    private void refreshDefects() {
        safe(() -> defects.setItems(FXCollections.observableArrayList(api.getDefects())));
    }

    private void refreshWorkOrders() {
        safe(() -> workOrders.setItems(FXCollections.observableArrayList(api.getWorkOrders())));
    }

    private void refreshCrews() {
        safe(() -> crews.setItems(FXCollections.observableArrayList(api.getCrews())));
    }

    private <T> T selected(TableView<T> table) {
        T v = table.getSelectionModel().getSelectedItem();
        if (v == null) throw new IllegalArgumentException("Виберіть запис");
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
        Alert d = new Alert(Alert.AlertType.ERROR, e == null ? "Помилка" : e.getMessage(), ButtonType.OK);
        d.showAndWait();
    }

    private Pane layout(Node tableArea, Pane form) {
        SplitPane p = new SplitPane(tableArea, form);
        p.setDividerPositions(0.68);
        BorderPane root = new BorderPane(p);
        root.setPadding(new Insets(10));
        return root;
    }
    private <S,T> TableColumn<S,T> col(String title,String property) { TableColumn<S,T> c=new
            TableColumn<>(title); c.setCellValueFactory(new
            javafx.scene.control.cell.PropertyValueFactory<>(property)); return c; }

    public static void main(String[] args) {
        launch(args);
    }
}