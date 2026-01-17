package wci.ide.ideimpl;

import wci.ide.IDEControl;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/*
ConsoleFrame
La ventana de consola del IDE Pascal
 */

public class ConsoleFrame extends JInternalFrame implements ActionListener {
    private BorderLayout contentBorderLayout;
    private GridBagLayout inputGridBagLayout;
    private JScrollPane scrollPane;
    private JTextArea outputArea;
    private JPanel inputPanel;
    private JLabel inputLabel;
    private JTextField inputText;
    private JButton enterButton;

    private IDEControl control;

    /*
    Constructor
     */
    public ConsoleFrame() {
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
    public ConsoleFrame(IDEControl control) {
        this();
        this.control = control;

        enterButton.addActionListener(this);
    }

    /*
    Inicializa los componentes GUI
    @throws Exception si ocurrio un error
     */
    private void initGuiComponents() throws Exception {
        this.contentBorderLayout = new BorderLayout();
        this.inputGridBagLayout = new GridBagLayout();
        this.scrollPane = new JScrollPane();
        this.outputArea = new JTextArea();
        this.inputPanel = new JPanel();
        this.inputLabel = new JLabel();
        this.inputText = new JTextField();
        this.enterButton = new JButton();

        this.setIconifiable(true);
        this.setMaximizable(true);
        this.setResizable(true);
        this.getContentPane().setLayout(contentBorderLayout);
        this.getContentPane().add(scrollPane, BorderLayout.CENTER);
        this.getContentPane().add(inputPanel, BorderLayout.SOUTH);

        inputPanel.setLayout(inputGridBagLayout);
        inputLabel.setText("Texto de entrada en tiempo de ejecución:");
        enterButton.setText("Ingresar");
        scrollPane.getViewport().add(outputArea, null);

        outputArea.setFont(new Font("Courier", Font.PLAIN, 14));
        outputArea.setDoubleBuffered(true);
        outputArea.setEditable(false);

        inputPanel.add(inputLabel, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0, GridBagConstraints.WEST, GridBagConstraints.NONE, new Insets(5, 5, 5, 0), 0, 0));
        inputPanel.add(inputText, new GridBagConstraints(1, 0, 1, 1, 1.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 5, 0), 0, 0));
        inputPanel.add(enterButton, new GridBagConstraints(2, 0, 1, 1, 0.0, 0.0, GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(5, 5, 5, 5), 0, 0));
    }

    /*
    Inicializa la ventana de consola
     */
    public void initialize() {
        inputText.setEnabled(true);
        enterButton.setEnabled(true);
    }

    /*
    Limpia la salida
     */
    public void clearOutput() {
        outputArea.setText("");
    }

    /*
    Agrega texto de salida
    @param text, el texto de salida
     */
    public void addToOutput(String text) {
        outputArea.append(text);
        outputArea.setEnabled(true);
        outputArea.setCaretPosition(outputArea.getText().length());
    }

    /*
    Habilita la entrada en tiempo de ejecucion
     */
    public void enableInput() {
        inputText.setEnabled(true);
        enterButton.setEnabled(true);
    }

    /*
    Deshabilita la entrada en tiempo de ejecucion
     */
    public void disableInput() {
        inputText.setEnabled(false);
        enterButton.setEnabled(false);
    }

    /*
    Despachador del evento del boton
    @param event, el evento del boton
     */
    @Override
    public void actionPerformed(ActionEvent event) {
        Object button = event.getSource();

        if (button == enterButton) {
            enterAction();
        }
    }

    /*
    Manejador de evento del boton "Ingresar"
     */
    private void enterAction() {
        String text = inputText.getText() + "\n";

        addToOutput(text);
        inputText.setText("");
        control.sendToDebuggerProcess(text);
    }
}
