package com.javainternals.diagnostic.core;

import com.javainternals.diagnostic.exceptions.SerializationFailedException;
import java.io.*;

public class SerializationManager {
    public void saveReport(ClassReport report, String filename) throws SerializationFailedException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(report);
        } catch (IOException e) {
            throw new SerializationFailedException("Failed to save report: " + e.getMessage(), e);
        }
    }

    public ClassReport loadReport(String filename) throws SerializationFailedException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (ClassReport) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new SerializationFailedException("Failed to load report: " + e.getMessage(), e);
        }
    }
}
