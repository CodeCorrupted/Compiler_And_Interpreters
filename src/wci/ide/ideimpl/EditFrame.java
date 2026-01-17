package wci.ide.ideimpl;

import wci.ide.IDEControl;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.util.Vector;

/*
EditFrame
La ventana de edicion del IDE Pascal
 */

public class EditFrame extends JInternalFrame implements ActionListener, CaretListener {
    private TitledBorder parserMessagesBorder;
    private TitledBorder syntaxMessagesBorder;
    private BorderLayout contentBorderLayout;
    private BorderLayout parserMessagesBorderLayout;
    private GridBagLayout controlGridBagLayout;
    private GridBagLayout positionGridBagLayout;
    private JPanel positionPanel;
    private JPanel parserPanel;
    private JPanel controlPanel;
    private JSplitPane splitPane;
    private JScrollPane syntaxScrollPane;
    private JScrollPane sourceScrollPane;
    private JTextArea sourceArea;
    private JTextArea parserTextArea;
    private JLabel sourceFileLabel;
    private JTextField sourcePathText;
    private JButton browseSourceButton;
    private JButton saveSourceButton;
    private JLabel inputFileLabel;
    private JTextField inputPathText;
    private JButton browseInputButton;
    private JButton clearInputButton;
    private JLabel lineLabel;
    private JTextField lineText;
    private JLabel columnLabel;
    private JTextField columnText;
    private JButton runProgramButton;
    private JList syntaxList;

    private IDEControl control;

    private String sourceName;
    private Vector syntaxErrors;

    /*
    Constructor
     */
    public EditFrame() {
        try {
            initGuiComponents();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /*
    Constructor
    @param control, el control de IDE
     */
    public EditFrame(IDEControl control) {
        this();
        this.control = control;

        sourceArea.addCaretListener(this);
        browseSourceButton.addActionListener(this);
        saveSourceButton.addActionListener(this);
        browseInputButton.addActionListener(this);
        clearInputButton.addActionListener(this);
        runProgramButton.addActionListener(this);

        // Listener de clics de mouse para los errores de sintaxis
        syntaxList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int index = syntaxList.locationToIndex(event.getPoint());
                if (index >= 0) {
                    highlightError(index);
                }
            }
        });
    }

    /*
    Inicializa los componentes GUI
    @throws Exception si ocurrio un error
     */
    private void initGuiComponents() throws Exception {
        this.contentBorderLayout = new BorderLayout();
        this.parserMessagesBorderLayout = new BorderLayout();
        this.controlGridBagLayout = new GridBagLayout();
        this.positionGridBagLayout = new GridBagLayout();
        this.positionPanel = new JPanel();
        this.parserPanel = new JPanel();
        this.controlPanel = new JPanel();
        this.splitPane = new JSplitPane();
        this.sourceScrollPane = new JScrollPane();
        this.syntaxScrollPane = new JScrollPane();
        this.sourceArea = new JTextArea();
        this.parserTextArea = new JTextArea();
        this.sourceFileLabel = new JLabel();
        this.sourcePathText = new JTextField();
        this.browseSourceButton = new JButton();
        this.browseInputButton = new JButton();
        this.saveSourceButton = new JButton();
        this.clearInputButton = new JButton();
        this.inputFileLabel = new JLabel();
        this.inputPathText = new JTextField();
        this.lineLabel = new JLabel();
        this.lineText = new JTextField();
        this.columnLabel = new JLabel();
        this.columnText = new JTextField();
        this.runProgramButton = new JButton();
        this.syntaxList = new JList();
        parserMessagesBorder = new TitledBorder(BorderFactory.createLineBorder(new Color(153, 153, 153), 2), "Mensajes del Parser");
        syntaxMessagesBorder = new TitledBorder(BorderFactory.createLineBorder(new Color(153, 153, 153), 2), "Mensajes de errores de sintaxis (clic en el mensaje para seleccionar la linea fuente");
        this.setIconifiable(true);
        this.setMaximizable(true);
        this.setResizable(true);

        this.getContentPane().setLayout(contentBorderLayout);
        this.getContentPane().add(splitPane, BorderLayout.CENTER);

        splitPane.setOrientation(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.add(sourceScrollPane, JSplitPane.TOP);
        splitPane.add(controlPanel, JSplitPane.BOTTOM);

        sourceScrollPane.getViewport().add(sourceArea, null);
        sourceArea.setFont(new Font("Courier", Font.PLAIN, 12));

        controlPanel.setLayout(controlGridBagLayout);
        controlPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        sourceFileLabel.setText("Archivo fuente:");
        sourcePathText.setEditable(false);
        browseSourceButton.setSelected(false);
        browseSourceButton.setText("Buscar ...");
        saveSourceButton.setEnabled(false);
        saveSourceButton.setText("Guardar archivo");
        inputFileLabel.setText("Archivo de entrada:");
        inputPathText.setEditable(false);
        browseInputButton.setText("Buscar...");
        clearInputButton.setEnabled(false);
        clearInputButton.setText("Limpiar");

        positionPanel.setLayout(positionGridBagLayout);
        lineLabel.setText("Linea:");
        lineText.setMinimumSize(new Dimension(35, 20));
        lineText.setPreferredSize(new Dimension(35, 20));
        lineText.setEditable(false);
        columnLabel.setText("Columna:");
        columnText.setMinimumSize(new Dimension(20, 20));
        columnText.setPreferredSize(new Dimension(20, 20));
        columnText.setEditable(false);
        columnText.setText("");

        runProgramButton.setEnabled(false);
        runProgramButton.setText("Ejecutar el programa");

        parserPanel.setLayout(parserMessagesBorderLayout);
        parserPanel.setBorder(parserMessagesBorder);
        parserPanel.setMinimumSize(new Dimension(12, 50));
        parserPanel.setPreferredSize(new Dimension(12, 50));
        parserPanel.add(parserTextArea, BorderLayout.CENTER);
        parserTextArea.setFont(new Font("Dialog", Font.BOLD, 12));
        parserTextArea.setForeground(Color.BLUE);
        parserTextArea.setEditable(false);
        parserTextArea.setText(" ");

        syntaxScrollPane.setBorder(syntaxMessagesBorder);
        syntaxScrollPane.setMinimumSize(new Dimension(33, 90));
        syntaxScrollPane.setPreferredSize(new Dimension(60, 90));
        syntaxScrollPane.getViewport().add(syntaxList, null);

        syntaxList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        controlPanel.add(sourceFileLabel, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0, GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(sourcePathText, new GridBagConstraints(1, 0, 2, 1, 1.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(browseSourceButton, new GridBagConstraints(3, 0, 1, 1, 0.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(saveSourceButton, new GridBagConstraints(4, 0, 1, 1, 0.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 5), 0, 0));
        controlPanel.add(inputFileLabel, new GridBagConstraints(0, 1, 1, 1, 0.0, 0.0, GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(inputPathText, new GridBagConstraints(1, 1, 2, 1, 0.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(browseInputButton, new GridBagConstraints(3, 1, 1, 1, 0.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(clearInputButton, new GridBagConstraints(4, 1, 1, 1, 0.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 5), 0, 0));
        controlPanel.add(positionPanel, new GridBagConstraints(0, 2, 2, 1, 0.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.NONE, new Insets(5, 5, 0, 0), 0, 0));
        controlPanel.add(runProgramButton, new GridBagConstraints(3, 2, 2, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(5, 5, 0, 5), 0, 0));
        controlPanel.add(parserPanel, new GridBagConstraints(0, 3, 5, 1, 1.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 5), 0, 0));
        controlPanel.add(syntaxScrollPane, new GridBagConstraints(0, 4, 5, 1, 1.0, 1.0, GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(0, 5, 5, 5), 0, 0));

        positionPanel.add(lineLabel, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(0, 0, 0, 0), 0, 0));
        positionPanel.add(lineText, new GridBagConstraints(1, 0, 1, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(0, 5, 0, 0), 0, 0));

        positionPanel.add(columnLabel, new GridBagConstraints(2, 0, 1, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(0, 15, 0, 0), 0, 0));
        positionPanel.add(columnText, new GridBagConstraints(3, 0, 1, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(0, 5, 0, 0), 0, 0));
    }

    /*
    Posicion del caret en el area de la fuente
    @param event, el evento del caret
     */
    @Override
    public void caretUpdate(CaretEvent event) {
        int dot = event.getDot();

        try {
            int line = sourceArea.getLineOfOffset(dot);
            lineText.setText(Integer.toString(line + 1));
            int column = dot - sourceArea.getLineOfOffset(line);
            columnText.setText(Integer.toString(column + 1));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /*
    Despachador de eventod de boton
    @param event, el evento del boton
     */
    @Override
    public void actionPerformed(ActionEvent event) {
        Object button = event.getSource();

        if (button == browseSourceButton) {
            browseSourceAction();
        } else if (button == saveSourceButton) {
            saveSourceAction();
        } else if (button == browseInputButton) {
            browseInputAction();
        } else if (button == clearInputButton) {
            clearInputAction();
        } else if (button == runProgramButton) {
            runProgramAction();
        }
    }

    /*
    Manejador del evento del boton de busqueda de fuente
     */
    private void browseSourceAction() {
        IDEFileChooser chooser = new IDEFileChooser(System.getProperty("user.dir"), null, new IdeFileFilter(new String[]{".pas"}, "Archivos Pascal (*.pas)"));
        File file = chooser.choose(sourcePathText, this);

        if (file != null) {
            sourceName = file.getName();
            control.setSourcePath(file.getPath());

            setTitle("EDIT: " + sourceName);
            sourceArea.setText(null);

            BufferedReader sourceFile = null;

            try {
                sourceFile = new BufferedReader(new FileReader(file));
                String line;

                while ((line = sourceFile.readLine()) != null) {
                    sourceArea.append(line + "\n");
                }

                sourceArea.setCaretPosition(0);
                runProgramButton.setEnabled(true);
                saveSourceButton.setEnabled(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                try {
                    sourceFile.close();
                } catch (Exception ignore) {
                }
            }
        }
    }

    /*
    Manejador de evento del boton de guardar fuente
     */
    private void saveSourceAction() {
        BufferedWriter sourceFile = null;

        try {
            sourceFile = new BufferedWriter(new FileWriter(control.getSourcePath(), false));
            sourceFile.write(sourceArea.getText());
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            if (sourceFile != null) {
                try {
                    sourceFile.close();
                } catch (Exception ignore) {
                }
            }
        }
    }

    /*
    Manejador del evento del boton de buscar entrada
     */
    private void browseInputAction() {
        IDEFileChooser chooser = new IDEFileChooser(System.getProperty("user.dir"), null, new IdeFileFilter(new String[]{"*.in", "*.txt", "*.dat"}, "Archivos de entrada (*.in, *.txt, *.dat"));
        File file = chooser.choose(inputPathText, this);

        if (file != null) {
            control.setInputPath(file.getPath());
            clearInputButton.setEnabled(true);
        }
    }

    /*
    Manejador del evento del boton de limpiar entrada
     */
    private void clearInputAction() {
        inputPathText.setText("");
        clearInputButton.setEnabled(false);
        control.setInputPath(null);
    }

    /*
    Manejador del evento del boton de ejecutar programa
     */
    private void runProgramAction() {
        syntaxErrors = new Vector();

        saveSourceAction();
        setMessage("", Color.BLUE);

        control.clearEditWindowErrors();
        control.clearDebugWindowListing();
        control.clearConsoleWindowOutput();

        control.stopDebuggerProcess();
        control.startDebuggerProcess(sourceName);
    }

    /*
    Configura el mensaje del editor
    @param message, el mensaje
    @param color, el colo del mensaje
     */
    public void setMessage(String message, Color color) {
        parserTextArea.setForeground(color);
        parserTextArea.setText(message);
    }

    /*
    Limpia los errores de sintaxis
     */
    public void clearEditWindowErrors() {
        syntaxErrors.clear();
        syntaxList.setListData(syntaxErrors);
    }

    /*
    Agrega un mensaje de error de sintaxis
    @param line, el mensaje de error
     */
    public void addError(String line) {
        syntaxErrors.addElement(line);
        syntaxList.setListData(syntaxErrors);
    }

    /*
    Resalta una linea fuente que contiene un error de sintaxis
    @param index, el indice del mensaje de error de sintaxis
     */
    private void highlightError(int index) {
        String message = (String) syntaxErrors.elementAt(index);
        int i = message.indexOf(":");

        // Extrae el numero de linea fuente del mesaje de error de sintaxis
        if ((i != -1) && (i < 10)) {
            int lineNumber = Integer.parseInt(message.substring(0, i).trim()) - 1;

            // Resalta la linea fuente
            try {
                int start = sourceArea.getLineStartOffset(lineNumber);
                int end = sourceArea.getLineEndOffset(lineNumber);

                sourceArea.requestFocus();
                sourceArea.setSelectionStart(start);
                sourceArea.setSelectionEnd(end - 1);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
