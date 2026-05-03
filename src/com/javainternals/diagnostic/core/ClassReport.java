package com.javainternals.diagnostic.core;

import java.io.Serializable;
import java.util.ArrayList;

public class ClassReport implements Serializable {
    private static final long serialVersionUID = 1L;
    private String className;
    private ArrayList<String> methods;
    private ArrayList<String> fields;
    private ArrayList<String> constructors;

    public ClassReport() {
        methods = new ArrayList<>();
        fields = new ArrayList<>();
        constructors = new ArrayList<>();
    }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public ArrayList<String> getMethods() { return methods; }
    public ArrayList<String> getFields() { return fields; }
    public ArrayList<String> getConstructors() { return constructors; }
}
