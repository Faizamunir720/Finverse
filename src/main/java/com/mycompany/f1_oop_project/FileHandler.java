package com.mycompany.f1_oop_project;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic file persistence using object serialization.
 * @param <T> serializable domain type
 */
public class FileHandler<T> {
    private final String fileName;
    private final List<String> existingIDs = new ArrayList<>();

    public FileHandler(String fileName) {
        this.fileName = fileName;
        ensureParentDirectory();
        loadExistingIDs();
    }

    private void ensureParentDirectory() {
        try {
            Path parent = Paths.get(fileName).getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException ex) {
            System.err.println("Could not create data directory: " + ex.getMessage());
        }
    }

    public void saveData(T data) {
        List<T> dataList = loadAllData();
        dataList.add(data);
        writeDataToFile(dataList);
        registerId(data);
        System.out.println("Data saved successfully.");
    }

    @SuppressWarnings("unchecked")
    public List<T> loadAllData() {
        List<T> dataList = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists() || file.length() == 0) {
            return dataList;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            while (true) {
                T data = (T) in.readObject();
                dataList.add(data);
            }
        } catch (EOFException ex) {
            // End of file reached — normal
        } catch (ClassNotFoundException | IOException ex) {
            System.err.println("Error reading from file: " + fileName + " — " + ex.getMessage());
        }
        return dataList;
    }

    public void updateData(T updatedData, String identifier) {
        List<T> dataList = loadAllData();
        boolean found = false;
        for (int i = 0; i < dataList.size(); i++) {
            T data = dataList.get(i);
            if (data instanceof UserAccountInfo
                    && identifier.equalsIgnoreCase(((UserAccountInfo) data).getAccountNumber())) {
                dataList.set(i, updatedData);
                found = true;
                break;
            } else if (data instanceof Admin
                    && identifier.equalsIgnoreCase(((Admin) data).getAdminID())) {
                dataList.set(i, updatedData);
                found = true;
                break;
            } else if (data instanceof Stock
                    && identifier.equalsIgnoreCase(((Stock) data).getStockID())) {
                dataList.set(i, updatedData);
                found = true;
                break;
            }
        }
        if (found) {
            writeDataToFile(dataList);
            System.out.println("Data updated successfully.");
        } else {
            System.out.println("No matching data found to update.");
        }
    }

    private void writeDataToFile(List<T> dataList) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName, false))) {
            for (T item : dataList) {
                out.writeObject(item);
            }
        } catch (IOException ex) {
            System.err.println("Error writing to file: " + fileName);
            ex.printStackTrace();
        }
    }

    private void loadExistingIDs() {
        existingIDs.clear();
        for (T data : loadAllData()) {
            registerId(data);
        }
    }

    private void registerId(T data) {
        if (data instanceof UserAccountInfo) {
            String id = ((UserAccountInfo) data).getAccountNumber();
            if (id != null && !existingIDs.contains(id)) {
                existingIDs.add(id);
            }
        } else if (data instanceof Admin) {
            String id = ((Admin) data).getAdminID();
            if (id != null && !existingIDs.contains(id)) {
                existingIDs.add(id);
            }
        } else if (data instanceof Stock) {
            String id = ((Stock) data).getStockID();
            if (id != null && !existingIDs.contains(id)) {
                existingIDs.add(id);
            }
        }
    }

    public List<String> getExistingIDs() {
        return existingIDs;
    }

    public String getFileName() {
        return fileName;
    }
}
