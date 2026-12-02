package ua.edu.nupp.kpp.client;

import javafx.concurrent.Task;
import java.nio.file.*;
import java.util.List;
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
        List<String> lines=Files.readAllLines(file);
        int total=Math.max(1,lines.size()-1), imported=0;
        for(int i=1;i<lines.size();i++) {
            String[] p=lines.get(i).split(";");
            if(p.length!=6) { LOG.warning("Пропущено рядок "+(i+1)); continue; }
            Defect d=new Defect(null,Long.parseLong(p[0]),p[1],Double.parseDouble(p[2]),
                    Double.parseDouble(p[3]),Double.parseDouble(p[4]),Double.parseDouble(p[5]));
            api.addDefect(d); imported++;
            updateProgress(i,total); updateMessage("Імпортовано: "+imported+" із "+total);

        }
        return imported;
    }
}