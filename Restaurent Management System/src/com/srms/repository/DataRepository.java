package com.srms.repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DataRepository {
    private String dataDir;

    public DataRepository(String dataDir) {
        this.dataDir = dataDir;
        try {
            Files.createDirectories(Paths.get(dataDir));
        } catch (IOException e) {
            System.err.println("Could not create data directory: " + e.getMessage());
        }
    }

    public void saveData(String fileName, Object object) {
        File file = new File(dataDir, fileName);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(object);
        } catch (IOException e) {
            System.err.println("Error saving data file " + fileName + ": " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T loadData(String fileName, Class<T> clazz) {
        File file = new File(dataDir, fileName);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            return clazz.cast(obj);
        } catch (Exception e) {
            System.err.println("Error loading data file " + fileName + ": " + e.getMessage());
            return null;
        }
    }
}
