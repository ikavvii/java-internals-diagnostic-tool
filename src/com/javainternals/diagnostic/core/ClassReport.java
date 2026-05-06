package com.javainternals.diagnostic.core;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Immutable data-transfer object that holds the results of a Reflection API
 * analysis performed on a single Java class.
 *
 * <p>A {@code ClassReport} stores the fully-qualified class name together with
 * string representations of every declared constructor, field, and method as
 * returned by the respective {@link java.lang.reflect.AccessibleObject#toString()}
 * implementations.
 *
 * <p>This class implements {@link Serializable} so that reports can be persisted
 * to disk and reloaded by {@link SerializationManager}.
 *
 * <p>Typical lifecycle:
 * <ol>
 *   <li>Created and populated by {@link ReflectionEngine#analyzeClass(String)}.</li>
 *   <li>Displayed in the GUI via {@link com.javainternals.diagnostic.gui.DiagnosticGUI}.</li>
 *   <li>Optionally saved to / loaded from a file using {@link SerializationManager}.</li>
 * </ol>
 *
 * @see ReflectionEngine
 * @see SerializationManager
 */
public class ClassReport implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Fully-qualified binary name of the analysed class (e.g. {@code "java.util.ArrayList"}). */
    private String className;

    /** String representations of all declared methods ({@link java.lang.reflect.Method#toString()}). */
    private ArrayList<String> methods;

    /** String representations of all declared fields ({@link java.lang.reflect.Field#toString()}). */
    private ArrayList<String> fields;

    /** String representations of all declared constructors ({@link java.lang.reflect.Constructor#toString()}). */
    private ArrayList<String> constructors;

    /**
     * Constructs an empty {@code ClassReport} with initialised, mutable lists for
     * methods, fields, and constructors.
     */
    public ClassReport() {
        methods = new ArrayList<>();
        fields = new ArrayList<>();
        constructors = new ArrayList<>();
    }

    /**
     * Returns the fully-qualified binary name of the analysed class.
     *
     * @return the class name, e.g. {@code "java.util.ArrayList"}
     */
    public String getClassName() { return className; }

    /**
     * Sets the fully-qualified binary name of the analysed class.
     *
     * @param className the class name; must not be {@code null}
     */
    public void setClassName(String className) { this.className = className; }

    /**
     * Returns the mutable list of declared-method signatures for the analysed class.
     *
     * <p>Each entry is the string produced by calling
     * {@link java.lang.reflect.Method#toString()} on the corresponding method.
     *
     * @return a non-{@code null}, possibly empty list of method signatures
     */
    public ArrayList<String> getMethods() { return methods; }

    /**
     * Returns the mutable list of declared-field signatures for the analysed class.
     *
     * <p>Each entry is the string produced by calling
     * {@link java.lang.reflect.Field#toString()} on the corresponding field.
     *
     * @return a non-{@code null}, possibly empty list of field signatures
     */
    public ArrayList<String> getFields() { return fields; }

    /**
     * Returns the mutable list of declared-constructor signatures for the analysed class.
     *
     * <p>Each entry is the string produced by calling
     * {@link java.lang.reflect.Constructor#toString()} on the corresponding constructor.
     *
     * @return a non-{@code null}, possibly empty list of constructor signatures
     */
    public ArrayList<String> getConstructors() { return constructors; }
}
