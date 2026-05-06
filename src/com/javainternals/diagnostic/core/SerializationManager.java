package com.javainternals.diagnostic.core;

import com.javainternals.diagnostic.exceptions.SerializationFailedException;
import java.io.*;

/**
 * Handles the persistence of {@link ClassReport} objects using Java Object
 * Serialization.
 *
 * <p>Reports are written to, and read from, binary files via
 * {@link ObjectOutputStream} and {@link ObjectInputStream}.  The file format is
 * the standard Java serialization stream format; files are not human-readable.
 *
 * <p>Typical usage:
 * <pre>{@code
 * SerializationManager manager = new SerializationManager();
 *
 * // Save a report
 * manager.saveReport(report, "/tmp/my-report.dat");
 *
 * // Load it back later
 * ClassReport loaded = manager.loadReport("/tmp/my-report.dat");
 * }</pre>
 *
 * @see ClassReport
 * @see com.javainternals.diagnostic.exceptions.SerializationFailedException
 */
public class SerializationManager {

    /**
     * Serializes and writes a {@link ClassReport} to the specified file.
     *
     * <p>If the file already exists it will be overwritten.  The parent
     * directory must exist prior to calling this method.
     *
     * @param report   the {@link ClassReport} to persist; must not be {@code null}
     * @param filename the path of the destination file (absolute or relative)
     * @throws SerializationFailedException if an {@link IOException} occurs while
     *                                      opening or writing the file
     */
    public void saveReport(ClassReport report, String filename) throws SerializationFailedException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(report);
        } catch (IOException e) {
            throw new SerializationFailedException("Failed to save report: " + e.getMessage(), e);
        }
    }

    /**
     * Deserializes and returns a {@link ClassReport} from the specified file.
     *
     * <p>The file must have been created by {@link #saveReport(ClassReport, String)}
     * or otherwise contain a valid serialized {@link ClassReport}.
     *
     * @param filename the path of the source file (absolute or relative)
     * @return the deserialized {@link ClassReport}
     * @throws SerializationFailedException if an {@link IOException} occurs while
     *                                      reading the file, or if the file does not
     *                                      contain a recognizable {@link ClassReport}
     *                                      (i.e. {@link ClassNotFoundException} is caught
     *                                      internally)
     */
    public ClassReport loadReport(String filename) throws SerializationFailedException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (ClassReport) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new SerializationFailedException("Failed to load report: " + e.getMessage(), e);
        }
    }
}
