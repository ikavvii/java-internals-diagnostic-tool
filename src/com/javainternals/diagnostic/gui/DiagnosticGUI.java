package com.javainternals.diagnostic.gui;

import com.javainternals.diagnostic.core.*;
import com.javainternals.diagnostic.exceptions.*;
import com.javainternals.diagnostic.util.MemoryUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

/**
 * Main Swing window for the Java Internals Diagnostic Tool.
 *
 * <p>The GUI is divided into three functional areas:
 * <ol>
 *   <li><strong>Class-analysis panel (top):</strong> a text field for entering a
 *       fully-qualified class name and buttons to trigger analysis or clear the
 *       current results.</li>
 *   <li><strong>Tabbed results pane (centre):</strong> three read-only, sortable
 *       {@link JTable} tabs displaying the declared methods, fields, and
 *       constructors discovered by the {@link ReflectionEngine}.</li>
 *   <li><strong>Memory &amp; actions panel (bottom):</strong> a label showing live
 *       JVM heap statistics, a button to refresh those statistics, a button to
 *       invoke the JNI native-memory query, and buttons to save/load reports via
 *       Java Object Serialization.</li>
 * </ol>
 *
 * <p>All user interactions that involve I/O or computation are triggered from
 * event-listener lambdas and execute on the Swing Event Dispatch Thread (EDT),
 * which is appropriate given the lightweight nature of the operations involved.
 *
 * @see ReflectionEngine
 * @see SerializationManager
 * @see JVMMemoryStats
 */
public class DiagnosticGUI extends JFrame {

    /** Reflection and JNI engine used to inspect classes and obtain memory stats. */
    private ReflectionEngine engine;

    /** Handles serialization of {@link ClassReport} objects to/from disk. */
    private SerializationManager serManager;

    /** The most recently analysed class report; {@code null} if no analysis has been run. */
    private ClassReport currentReport;

    /** Latest snapshot of JVM heap statistics, refreshed after each analysis. */
    private JVMMemoryStats jvmMemory;

    /** Text field where the user enters the fully-qualified class name to analyse. */
    private JTextField classInput;

    /** Table displaying the declared methods of the analysed class. */
    private JTable methodTable;

    /** Table displaying the declared fields of the analysed class. */
    private JTable fieldTable;

    /** Table displaying the declared constructors of the analysed class. */
    private JTable ctorTable;

    /** Table model backing {@link #methodTable}. */
    private DefaultTableModel methodModel;

    /** Table model backing {@link #fieldTable}. */
    private DefaultTableModel fieldModel;

    /** Table model backing {@link #ctorTable}. */
    private DefaultTableModel ctorModel;

    /** Label in the memory panel that displays the current JVM heap stats. */
    private JLabel memoryLabel;

    /** Reusable file-chooser dialog for save/load operations. */
    private JFileChooser fileChooser;

    /**
     * Constructs and displays the main application window.
     *
     * <p>Initialises the {@link ReflectionEngine}, {@link SerializationManager}, and an
     * empty {@link JVMMemoryStats} instance, then delegates to {@link #initGUI()} to
     * build and show the Swing component hierarchy.
     *
     * <p>This constructor must be called on the Swing EDT.
     */
    public DiagnosticGUI() {
        // LookAndFeel already set in DiagnosticApp static block
        engine = new ReflectionEngine();
        serManager = new SerializationManager();
        jvmMemory = new JVMMemoryStats();
        initGUI();
    }

    /**
     * Builds the complete Swing component hierarchy and makes the window visible.
     *
     * <p>Layout overview:
     * <ul>
     *   <li>{@link BorderLayout#NORTH} – class-name input + action buttons.</li>
     *   <li>{@link BorderLayout#CENTER} – {@link JTabbedPane} with Methods / Fields /
     *       Constructors tabs.</li>
     *   <li>{@link BorderLayout#SOUTH} – memory statistics panel + save/load/about
     *       buttons.</li>
     * </ul>
     */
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

    /**
     * Reads the class name from {@link #classInput}, calls
     * {@link ReflectionEngine#analyzeClass(String)}, and populates the three result
     * tables with the discovered methods, fields, and constructors.
     *
     * <p>A {@link #refreshMemory()} call is made automatically after a successful
     * analysis so the memory label always reflects the heap state at the end of the
     * operation.
     *
     * <p>If the class name field is empty, or if the class cannot be found on the
     * classpath, a modal error dialog is shown via {@link #showError(String)}.
     */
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

    /**
     * Resets the UI to its initial state by clearing the class-name input field,
     * emptying all three result tables, resetting the memory label, and discarding
     * the current report reference.
     */
    private void clearAll() {
        classInput.setText("");
        methodModel.setRowCount(0);
        fieldModel.setRowCount(0);
        ctorModel.setRowCount(0);
        memoryLabel.setText("JVM Memory: (click 'Refresh Memory' to load)");
        currentReport = null;
    }

    /**
     * Fetches a fresh {@link JVMMemoryStats} snapshot from the engine and updates
     * {@link #memoryLabel} with human-readable heap figures using
     * {@link MemoryUtil#formatBytes(long)}.
     */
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

    /**
     * Queries the JNI native layer for OS-level memory statistics and displays the
     * result in a modal information dialog.
     *
     * <p>If the native library is not available an error dialog is shown instead.
     */
    private void showNativeMemory() {
        try {
            String stats = engine.getNativeMemoryStats();
            JOptionPane.showMessageDialog(this, stats, "Native Memory (JNI)", JOptionPane.INFORMATION_MESSAGE);
        } catch (UnsatisfiedLinkError ex) {
            showError("Native library not available: " + ex.getMessage());
        }
    }

    /**
     * Opens a {@link JFileChooser} save dialog and serializes {@link #currentReport}
     * to the chosen file path via {@link SerializationManager#saveReport}.
     *
     * <p>If no analysis has been run yet (i.e. {@link #currentReport} is {@code null})
     * an informational dialog is shown prompting the user to analyse a class first.
     */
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

    /**
     * Opens a {@link JFileChooser} open dialog, deserializes a {@link ClassReport}
     * from the chosen file via {@link SerializationManager#loadReport}, and populates
     * all three result tables with the loaded data.
     *
     * <p>The class-name input field is also updated to match the loaded report's class
     * name, giving the user a clear indication of which class was previously analysed.
     */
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

    /**
     * Displays an "About" dialog that summarises the application's features and version.
     */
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

    /**
     * Displays a modal information/error dialog with the given message.
     *
     * <p>Despite the method name this is used for both error notifications and
     * success confirmations; the {@link JOptionPane#INFORMATION_MESSAGE} icon is
     * used in all cases.
     *
     * @param msg the message text to display; must not be {@code null}
     */
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
