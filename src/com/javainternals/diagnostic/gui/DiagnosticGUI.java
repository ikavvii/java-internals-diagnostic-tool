package com.javainternals.diagnostic.gui;

import com.javainternals.diagnostic.core.*;
import com.javainternals.diagnostic.exceptions.*;
import com.javainternals.diagnostic.util.MemoryUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

public class DiagnosticGUI extends JFrame {
    private ReflectionEngine engine;
    private SerializationManager serManager;
    private ClassReport currentReport;
    private JVMMemoryStats jvmMemory;

    private JTextField classInput;
    private JTable methodTable, fieldTable, ctorTable;
    private DefaultTableModel methodModel, fieldModel, ctorModel;
    private JLabel memoryLabel;
    private JFileChooser fileChooser;

    public DiagnosticGUI() {
        // LookAndFeel already set in DiagnosticApp static block
        engine = new ReflectionEngine();
        serManager = new SerializationManager();
        jvmMemory = new JVMMemoryStats();
        initGUI();
    }

    private void initGUI() {
        setTitle("Java Internals Diagnostic Tool");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        classInput = new JTextField(30);
        JButton analyzeBtn = new JButton("Analyze Class");
        analyzeBtn.addActionListener(e -> analyzeClass());
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> clearAll());

        topPanel.add(new JLabel("Class Name:"));
        topPanel.add(classInput);
        topPanel.add(analyzeBtn);
        topPanel.add(clearBtn);

        // Tabbed pane with tables
        JTabbedPane tabs = new JTabbedPane();

        methodModel = new DefaultTableModel(new String[]{"Method Signature"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        methodTable = new JTable(methodModel);
        methodTable.setAutoCreateRowSorter(true);

        fieldModel = new DefaultTableModel(new String[]{"Field Signature"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        fieldTable = new JTable(fieldModel);
        fieldTable.setAutoCreateRowSorter(true);

        ctorModel = new DefaultTableModel(new String[]{"Constructor Signature"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        ctorTable = new JTable(ctorModel);
        ctorTable.setAutoCreateRowSorter(true);

        tabs.add("Methods", new JScrollPane(methodTable));
        tabs.add("Fields", new JScrollPane(fieldTable));
        tabs.add("Constructors", new JScrollPane(ctorTable));

        // Memory panel
        JPanel memPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        memoryLabel = new JLabel("JVM Memory: (click 'Refresh Memory' to load)");
        JButton memBtn = new JButton("Refresh Memory");
        memBtn.addActionListener(e -> refreshMemory());
        JButton nativeBtn = new JButton("Native Memory (JNI)");
        nativeBtn.addActionListener(e -> showNativeMemory());
        memPanel.add(memoryLabel);
        memPanel.add(memBtn);
        memPanel.add(nativeBtn);

        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton saveBtn = new JButton("Save Report...");
        saveBtn.addActionListener(e -> saveReport());
        JButton loadBtn = new JButton("Load Report...");
        loadBtn.addActionListener(e -> loadReport());
        JButton aboutBtn = new JButton("About");
        aboutBtn.addActionListener(e -> showAbout());
        bottomPanel.add(saveBtn);
        bottomPanel.add(loadBtn);
        bottomPanel.add(aboutBtn);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(memPanel, BorderLayout.NORTH);
        southPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void analyzeClass() {
        String className = classInput.getText().trim();
        if (className.isEmpty()) {
            showError("Please enter a class name");
            return;
        }
        try {
            currentReport = engine.analyzeClass(className);
            methodModel.setRowCount(0);
            fieldModel.setRowCount(0);
            ctorModel.setRowCount(0);
            for (String m : currentReport.getMethods()) methodModel.addRow(new String[]{m});
            for (String f : currentReport.getFields()) fieldModel.addRow(new String[]{f});
            for (String c : currentReport.getConstructors()) ctorModel.addRow(new String[]{c});
            refreshMemory();
        } catch (InvalidClassNameException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearAll() {
        classInput.setText("");
        methodModel.setRowCount(0);
        fieldModel.setRowCount(0);
        ctorModel.setRowCount(0);
        memoryLabel.setText("JVM Memory: (click 'Refresh Memory' to load)");
        currentReport = null;
    }

    private void refreshMemory() {
        jvmMemory = engine.getJVMMemoryStats();
        memoryLabel.setText(String.format(
            "JVM Memory - Used: %s | Free: %s | Total: %s | Max: %s",
            MemoryUtil.formatBytes(jvmMemory.getUsedMemory()),
            MemoryUtil.formatBytes(jvmMemory.getFreeMemory()),
            MemoryUtil.formatBytes(jvmMemory.getTotalMemory()),
            MemoryUtil.formatBytes(jvmMemory.getMaxMemory())
        ));
    }

    private void showNativeMemory() {
        try {
            String stats = engine.getNativeMemoryStats();
            JOptionPane.showMessageDialog(this, stats, "Native Memory (JNI)", JOptionPane.INFORMATION_MESSAGE);
        } catch (UnsatisfiedLinkError ex) {
            showError("Native library not available: " + ex.getMessage());
        }
    }

    private void saveReport() {
        if (currentReport == null) {
            showError("No report to save. Analyze a class first.");
            return;
        }
        fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("report.dat"));
        int r = fileChooser.showSaveDialog(this);
        if (r == JFileChooser.APPROVE_OPTION) {
            try {
                serManager.saveReport(currentReport, fileChooser.getSelectedFile().getAbsolutePath());
                showError("Report saved successfully!");
            } catch (SerializationFailedException ex) {
                showError("Save failed: " + ex.getMessage());
            }
        }
    }

    private void loadReport() {
        fileChooser = new JFileChooser();
        int r = fileChooser.showOpenDialog(this);
        if (r == JFileChooser.APPROVE_OPTION) {
            try {
                currentReport = serManager.loadReport(fileChooser.getSelectedFile().getAbsolutePath());
                methodModel.setRowCount(0);
                fieldModel.setRowCount(0);
                ctorModel.setRowCount(0);
                for (String m : currentReport.getMethods()) methodModel.addRow(new String[]{m});
                for (String f : currentReport.getFields()) fieldModel.addRow(new String[]{f});
                for (String c : currentReport.getConstructors()) ctorModel.addRow(new String[]{c});
                classInput.setText(currentReport.getClassName());
                showError("Report loaded successfully!");
            } catch (SerializationFailedException ex) {
                showError("Load failed: " + ex.getMessage());
            }
        }
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Java Internals Diagnostic Tool\n\n" +
            "A desktop application for exploring JVM internals.\n\n" +
            "Features:\n" +
            "• Reflection API for dynamic class inspection\n" +
            "• JNI for native memory statistics (cross-platform)\n" +
            "• JVM memory monitoring with human-readable units\n" +
            "• Save/Load reports using Object Serialization\n" +
            "• Works with any Java class (including user-defined)\n\n" +
            "Version 1.0 | MCA Project Demonstration",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
