package wci.ide.ideimpl;

import wci.ide.IDEControl;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Vector;

/*
DebugFrame
La ventana de depuracion del IDE Pascal
 */

public class DebugFrame extends JInternalFrame implements ActionListener {
    private BorderLayout contentBorderLayout;
    private BorderLayout messageBorderLayout;
    private TitledBorder messageTitledBorder;
    private GridBagLayout controlGridBagLayout;
    private GridLayout buttonGridLayout;
    private JScrollPane listingScrollPane;
    private JList listing;
    private JPanel controlPanel;
    private JPanel messagePanel;
    private JTextArea messageArea;
    private JPanel buttonPanel;
    private JPanel fillerPanel;
    private JButton goButton;
    private JButton quitButton;
    private JButton singleStepButton;
    private JButton autoStepButton;
    private JButton slowerButton;
    private JButton fasterButton;

    private static int INIT_AUTO_STEP_WAIT_TIME = 200;

    private IDEControl control;
    private Thread autoStepper;

    private int currentLineNumber;
    private int autoStepWaitTime;

    private boolean programRunning;
    private boolean settingBreakpoint;
    private boolean autoStepping;
    private boolean atCommandPrompt;
    private boolean breakpointFlippable;

    private boolean savedSingleStepState;

    private Vector lineBuffer = new Vector();

    /*
    Constructor
     */
    public DebugFrame() {
        try {
            initGuiComponents();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /*
    Constructor
    @parm control, el control del IDE
     */
    public DebugFrame(IDEControl control) {
        this();
        this.control = control;

        goButton.addActionListener(this);
        quitButton.addActionListener(this);
        singleStepButton.addActionListener(this);
        autoStepButton.addActionListener(this);
        slowerButton.addActionListener(this);
        fasterButton.addActionListener(this);
        listing.setCellRenderer(new ListingLineRenderer());

        // Listener del clic del mouse para el listado
        listing.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (programRunning) {
                    settingBreakpoint = true;
                    toggleBreakpoint(listing.locationToIndex(event.getPoint()));
                    settingBreakpoint = false;
                }

                listing.clearSelection();
                selectListingLine(currentLineNumber);
            }
        });
    }

    /*
    Inicializa los componentes GUI
    @throws Exception si ocurrio un error
     */
    public void initGuiComponents() throws Exception {
        this.contentBorderLayout = new BorderLayout();
        this.messageBorderLayout = new BorderLayout();
        this.controlGridBagLayout = new GridBagLayout();
        this.buttonGridLayout = new GridLayout();
        this.listingScrollPane = new JScrollPane();
        this.listing = new JList();
        this.controlPanel = new JPanel();
        this.messagePanel = new JPanel();
        this.messageArea = new JTextArea();
        this.buttonPanel = new JPanel();
        this.fillerPanel = new JPanel();
        this.goButton = new JButton();
        this.quitButton = new JButton();
        this.singleStepButton = new JButton();
        this.autoStepButton = new JButton();
        this.slowerButton = new JButton();
        this.fasterButton = new JButton();
        messageTitledBorder = new TitledBorder(BorderFactory.createLineBorder(new Color(153, 153, 153), 2), "Mensajes del intérprete");
        this.getContentPane().setLayout(contentBorderLayout);
        this.setIconifiable(true);
        this.setMaximizable(true);
        this.setResizable(true);
        this.getContentPane().add(listingScrollPane, BorderLayout.CENTER);
        this.getContentPane().add(controlPanel, BorderLayout.SOUTH);

        listing.setFont(new Font("Courier", 0, 12));
        listing.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        controlPanel.setLayout(controlGridBagLayout);

        messagePanel.setLayout(messageBorderLayout);
        messagePanel.setBorder(messageTitledBorder);
        messagePanel.setMinimumSize(new Dimension(12, 50));
        messagePanel.setPreferredSize(new Dimension(12, 50));

        buttonGridLayout.setRows(2);
        buttonGridLayout.setColumns(3);
        buttonGridLayout.setHgap(5);
        buttonGridLayout.setVgap(5);

        messagePanel.add(messageArea, BorderLayout.CENTER);
        messageArea.setFont(new Font("Dialog", 1, 12));
        messageArea.setForeground(Color.BLUE);
        messageArea.setEditable(false);
        messageArea.setText("");

        buttonPanel.setLayout(buttonGridLayout);
        buttonPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        fillerPanel.setLayout(null);

        goButton.setEnabled(false);
        goButton.setText("Go");
        quitButton.setEnabled(false);
        quitButton.setText("Quit");
        singleStepButton.setEnabled(false);
        singleStepButton.setText("Single Step");
        autoStepButton.setEnabled(false);
        autoStepButton.setText("Auto step");
        fasterButton.setEnabled(false);
        fasterButton.setText("Faster stepping");
        slowerButton.setEnabled(false);
        slowerButton.setText("Slower stepping");

        listingScrollPane.getViewport().add(listing, null);
        controlPanel.add(messagePanel, new GridBagConstraints(0, 0, 4, 1, 1.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 0, 5), 0, 0));
        controlPanel.add(buttonPanel, new GridBagConstraints(0, 1, 1, 1, 1.0, 0.0, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(5, 5, 5, 5), 0, 0));

        buttonPanel.add(goButton, null);
        buttonPanel.add(singleStepButton, null);
        buttonPanel.add(slowerButton, null);
        buttonPanel.add(quitButton, null);
        buttonPanel.add(autoStepButton, null);
        buttonPanel.add(fasterButton, null);
    }

    /*
    Inicializa los botones del panel de control
     */
    private void initializeButtons() {
        goButton.setEnabled(true);
        quitButton.setEnabled(true);
        singleStepButton.setEnabled(true);
        autoStepButton.setEnabled(true);
        slowerButton.setEnabled(true);
        fasterButton.setEnabled(true);
    }

    /*
    Deshabilita los botones del panel de control
     */
    private void disableButtons() {
        savedSingleStepState = singleStepButton.isEnabled();

        goButton.setEnabled(false);
        singleStepButton.setEnabled(false);
    }

    /*
    Restaura los botones del panel de control
     */
    public void restoreButtons() {
        goButton.setEnabled(true);
        singleStepButton.setEnabled(savedSingleStepState);
    }

    /*
    Inicializa la ventana de depuracion
     */
    public void initialize() {
        programRunning = true;
        atCommandPrompt = false;
        autoStepping = false;
        autoStepWaitTime = INIT_AUTO_STEP_WAIT_TIME;

        initializeButtons();
    }

    /*
    Limpia las lineas del listado
     */
    public void clearListing() {
        lineBuffer.clear();
        loadListing();
    }

    /*
    Agrega una linea al listado
    @param line, la linea
     */
    public void addListingLine(String line) {
        lineBuffer.addElement(new ListingLine(line, true));
        loadListing();
    }

    /*
    Selecciona una linea del listado
    @param lineNumber, el numero de linea
     */
    public void selectListingLine(int lineNumber) {
        synchronized (DebugFrame.class) {
            currentLineNumber = lineNumber;
            int index = lineNumber - 1;

            listing.setSelectedIndex(index);
            listing.ensureIndexIsVisible(index);
        }
    }

    /*
    Configura el depurador a una linea del listado
    @param lineNumber, el numero de linea
     */
    public void atListingLine(int lineNumber) {
        atCommandPrompt = true;
        breakpointFlippable = true;
        selectListingLine(lineNumber);
        restoreButtons();

        if(autoStepping) {
            goButton.setEnabled(false);
            autoStepButton.setEnabled(true);
            slowerButton.setEnabled(true);
            fasterButton.setEnabled(autoStepWaitTime > 0);
        }
    }

    /*
    Configura el depurador a un break de una linea del listado
    @param lineNumber, el numero de linea
     */
    public void breakAtListingLine(int lineNumber) {
        autoStepping = false;
        breakpointFlippable = true;
        selectListingLine(lineNumber);
        initializeButtons();
    }

    /*
    Configura el mensaje
    @param message, el mensaje
    @param color, el color del mensaje
     */
    public void setMessage(String message, Color color) {
        messageArea.setForeground(color);
        messageArea.setText(message);
    }

    /*
    Detiene el depurador
     */
    public void stop() {
        programRunning = false;
        autoStepping = false;

        goButton.setEnabled(false);
        singleStepButton.setEnabled(false);
        autoStepButton.setEnabled(false);
        slowerButton.setEnabled(false);
        fasterButton.setEnabled(false);
        quitButton.setEnabled(false);

        listing.repaint();
    }

    /*
    Carga las lineas del listado
     */
    private void loadListing() {
        synchronized (DebugFrame.class) {
            listing.clearSelection();
            listing.setListData(lineBuffer);
        }
    }

    /*
    Limpia todos los breakpoints
     */
    private void clearAllBreakpoints() {
        ListModel model = listing.getModel();
        int size = model.getSize();

        for (int i = 0; i < size; i++) {
            ListingLine line = (ListingLine) model.getElementAt(i);

            if (line.breakpoint) {
                line.breakpoint = false;

                int lineNumber = i + 1;
                control.sendToDebuggerProcess("unbreak " + lineNumber + ";");
            }
        }

        listing.repaint();
    }

    /*
    Alterna el breakpoint en la linea del listado en la que el mouse hizo clic
    @param index, el indice de la linea fuente
     */
    private void toggleBreakpoint(int index) {
        ListingLine line = (ListingLine) listing.getModel().getElementAt(index);

        if (breakpointFlippable && line.isBreakable()) {
            line.toggleBreakpoint();

            String command = line.isBreakpoint() ? "break " : "unbreak ";
            int lineNumber = index + 1;

            // Ejecuta el comando break o unbreak
            control.sendToDebuggerProcess(command + lineNumber + ";");
        }
    }

    /*
    Despachador de evento de boton
    @param event, el evento del boton
     */
    @Override
    public void actionPerformed(ActionEvent event) {
        Object button = event.getSource();

        if (button == goButton) {
            goAction();
        } else if (button == quitButton) {
            quitAction();
        } else if (button == singleStepButton) {
            singleStepAction();
        } else if (button == autoStepButton) {
            autoStepAction();
        } else if (button == slowerButton) {
            slowerAction();
        } else if (button == fasterButton) {
            fasterAction();
        }
    }

    /*
    Manejador de evento del boton Go
     */
    private void goAction() {
        programRunning = true;
        disableButtons();
        breakpointFlippable = false;

        control.sendToDebuggerProcess("go;");
        control.enableConsoleWindowInput();
    }

    /*
    Manejador de evento del boton quit
     */
    private void quitAction() {
        programRunning = false;
        clearAllBreakpoints();

        goButton.setEnabled(false);
        quitButton.setEnabled(false);
        singleStepButton.setEnabled(false);
        autoStepButton.setEnabled(false);
        slowerButton.setEnabled(false);
        fasterButton.setEnabled(false);

        control.sendToDebuggerProcess("quit;");
        control.stopDebuggerProcess();
    }

    /*
    Manejador de eventos del boton Single step
     */
    private void singleStepAction() {
        disableButtons();
        breakpointFlippable = false;

        control.sendToDebuggerProcess("step;");
        control.sendToDebuggerProcess("stack;");
        control.enableConsoleWindowInput();
    }

    /*
    Manejador de eventods del boton Auto step
     */
    public void autoStepAction() {
        // Detener el auto step
        if (autoStepping) {
            autoStepping = false;
        }

        // Comenzar el auto step
        else {
            autoStepper = new AutoStepper();

            goButton.setEnabled(false);
            singleStepButton.setEnabled(savedSingleStepState = false);
            autoStepButton.setText("Stop stepping");
            autoStepButton.setEnabled(true);
            slowerButton.setEnabled(true);
            fasterButton.setEnabled(autoStepWaitTime > 0);

            autoStepping = true;
            autoStepper.start();
        }
    }

    /*
    Manejador de evento del boton Slower stepping
     */
    private void slowerAction() {
        autoStepWaitTime += 50;
        fasterButton.setEnabled(true);
    }

    /*
    Manejador de evento del boton Faster stepping
     */
    private void fasterAction() {
        if ((autoStepWaitTime -= 50) <= 0) {
            autoStepWaitTime = 0;
        }

        fasterButton.setEnabled(autoStepWaitTime > 0);
    }

    /*
    Hilo autostepper
     */
    private class AutoStepper extends Thread {
        public void run() {
            // Cicla para realizar una accion single-step por cada solicitud de comando
            // hasta que autoStepping sea falso. Duerme entre cada paso
            do {
                try {
                    if (atCommandPrompt) {
                        atCommandPrompt = false;

                        singleStepAction();
                        Thread.sleep(autoStepWaitTime);
                    } else {
                        Thread.yield();
                    }
                } catch (Exception ignore) {}
            } while (autoStepping);

            goButton.setEnabled(programRunning);
            quitButton.setEnabled(programRunning);
            singleStepButton.setEnabled(savedSingleStepState = programRunning);
            autoStepButton.setText("Auto step");
            autoStepButton.setEnabled(programRunning);
            slowerButton.setEnabled(false);
            fasterButton.setEnabled(false);
        }
    }

    /*
    Las lineas del listado
     */
    private class ListingLine {
        private String text;
        private boolean breakable = true;
        private boolean breakpoint = false;

        /*
        Constructor
        @param text, el texto de linea
        @param breakable, verdadero si se puede poner un breakpoint aqui, sino falso
         */
        ListingLine(String text, boolean breakable) {
            this.breakable = breakable;
            this.text = text;
        }

        /*
        Getter
        @return el texto de la linea
         */
        String getText() {
            return text;
        }

        /*
        @return verdadero si es breakable, sino falso
         */
        boolean isBreakable() {
            return breakable;
        }

        /*
        @return verdadero si se configuro un breakpoint, sino falso
         */
        boolean isBreakpoint() {
            return breakpoint;
        }

        /*
        Alterna el breakpoint
         */
        void toggleBreakpoint() {
            this.breakpoint = !this.breakpoint;
        }
    }

    private Font listingFont = new Font("Courier", Font.PLAIN, 12);
    private ImageIcon nobreakIcon = new ImageIcon("nobreak.gif");
    private ImageIcon breakableIcon = new ImageIcon("breakable.gif");
    private ImageIcon breakPointIcon = new ImageIcon("breakpoint.gif");

    /*
    Renderizador de lineas de listado
     */
    private class ListingLineRenderer extends JLabel implements ListCellRenderer {
        /*
        Constructor
         */
        ListingLineRenderer() {
            setOpaque(true);
        }

        /*
        Retorna el componente renderizado
        @param list, el objeto JList
        @param value, el objeto de linea de listado
        @param index, el indice de la lista
        @param isSelected, verdadero si esta seleccionado, sino falso
        @param cellHasFocus, verdadero si tiene focus, sino falso
        @return el componente renderizado
         */
        public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            ListingLine line = (ListingLine) value;
            ImageIcon icon = !line.isBreakable() ? nobreakIcon
                    : !programRunning ? nobreakIcon
                    : line.isBreakpoint() ? breakPointIcon : breakableIcon;
            setIcon(icon);
            setFont(listingFont);
            setText(line.getText());

            setForeground(line.isBreakpoint() ? Color.RED : Color.BLACK);
            setBackground(isSelected && !settingBreakpoint ? Color.LIGHT_GRAY : Color.WHITE);

            return this;
        }
    }
}
