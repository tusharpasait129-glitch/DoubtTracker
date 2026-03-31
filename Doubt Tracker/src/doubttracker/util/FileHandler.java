package doubttracker.util;

import doubttracker.model.Doubt;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private static final String DATA_DIR  = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "doubts.dat";

    public FileHandler() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Doubt> loadDoubts() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Doubt>) ois.readObject();
        } catch (Exception e) {
            System.err.println("[Warning] Could not load existing data. Starting fresh.");
            return new ArrayList<>();
        }
    }

    public void saveDoubts(List<Doubt> doubts) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(doubts);
        } catch (IOException e) {
            System.err.println("[Error] Could not save data: " + e.getMessage());
        }
    }
}
