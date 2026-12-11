package ua.edu.nupp.kpp.client;

import javafx.concurrent.Task;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ImportDefectsTask extends Task<Integer> {
    private static final Logger LOG = Logger.getLogger(ImportDefectsTask.class.getName());
    private final Path file;
    private final HttpRoadDefectsClient api;

    public ImportDefectsTask(Path file, HttpRoadDefectsClient api) {
        this.file = file;
        this.api = api;
    }

    @Override
    protected Integer call() throws Exception {
        updateMessage("Читання CSV-файлу...");
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        String header = "location_id;description;state;f1;f2;f3";
        if (lines.isEmpty() || !header.equals(lines.get(0).strip())) {
            throw new IllegalArgumentException("Некоректний заголовок CSV");
        }

        updateMessage("Перевірка наявних записів на сервері...");
        List<Defect> existing = api.getDefects();

        int total = (int) lines.stream().skip(1).filter(s -> !s.isBlank()).count();
        int processed = 0;
        int imported = 0;
        updateProgress(0, Math.max(1, total));

        for (int i = 1; i < lines.size(); i++) {
            if (isCancelled()) break;
            if (lines.get(i).isBlank()) continue;

            String[] p = lines.get(i).split(";", -1);
            if (p.length != 6) {
                LOG.warning("Пропущено рядок " + (i + 1));
            } else {
                try {
                    long locationId = Long.parseLong(p[0].strip());
                    String description = p[1].strip();
                    String state = DefectState.valueOf(p[2].strip()).name();
                    double f1 = Double.parseDouble(p[3].strip());
                    double f2 = Double.parseDouble(p[4].strip());
                    double f3 = Double.parseDouble(p[5].strip());

                    if (!Double.isFinite(f1)
                            || !Double.isFinite(f2)
                            || !Double.isFinite(f3)) {
                        LOG.warning("NaN або Infinity у рядку " + (i + 1));
                        throw new IllegalArgumentException(
                                "Некоректне числове значення у рядку " + (i + 1));
                    }

                    boolean isDuplicate = existing.stream().anyMatch(ex ->
                            ex.getLocationId() == locationId
                                    && ex.getDescription() != null
                                    && ex.getDescription().equalsIgnoreCase(description)
                                    && Double.compare(ex.getF1(), f1) == 0
                                    && Double.compare(ex.getF2(), f2) == 0
                                    && Double.compare(ex.getF3(), f3) == 0
                    );

                    if (isDuplicate) {
                        LOG.info("Пропущено дублікат у рядку " + (i + 1) + ": " + description);
                    } else {
                        Defect d = new Defect(null, locationId, description, state, f1, f2, f3, 0.0);
                        try {
                            api.addDefect(d);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, "Помилка HTTP під час імпорту рядка " + (i + 1), e);
                            throw e;
                        }
                        existing.add(d);
                        imported++;
                    }
                } catch (NumberFormatException e) {
                    LOG.warning("Некоректне число у рядку " + (i + 1));
                    throw e;
                }
            }

            updateProgress(++processed, Math.max(1, total));
            updateMessage("Опрацьовано " + processed + " із " + total
                    + "; імпортовано " + imported);
        }

        if (total == 0) updateProgress(1, 1);
        LOG.info("Імпортовано: " + imported);
        return imported;
    }
}