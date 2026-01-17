package wci.ide;

import wci.ide.ideimpl.CallStackFrame;
import wci.ide.ideimpl.ConsoleFrame;
import wci.ide.ideimpl.DebugFrame;
import wci.ide.ideimpl.EditFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowEvent;

/*
IDEFrame
La ventana principal del IDE Pascal
 */

public class IDEFrame extends JFrame implements IDEControl {
    private static final String TITLE = "Pascal IDE";

    private static final int WINDOW_SPACING = 10;
    private static final int HEADER_HEIGHT = 32;
    private static final int BORDER_SIZE = 5;

    private static final int EDITOR_WIDTH = 600;
    private static final int EDITOR_HEIGHT = 600;

    private static final int STACK_WIDTH = 400;
    private static final int STACK_HEIGHT = 600;

    private static final int CONSOLE_WIDTH = EDITOR_WIDTH + WINDOW_SPACING + STACK_WIDTH;
    private static final int CONSOLE_HEIGHT = 350;

    private static final int DEBUGGER_WIDTH = 600;
    private static final int DEBUGGER_HEIGHT = EDITOR_HEIGHT + WINDOW_SPACING + CONSOLE_HEIGHT;

    private static final int IDE_WIDTH = EDITOR_WIDTH + WINDOW_SPACING + STACK_WIDTH + WINDOW_SPACING + DEBUGGER_WIDTH + 2*BORDER_SIZE;
    private static final int IDE_HEIGHT = HEADER_HEIGHT + DEBUGGER_HEIGHT + 2*BORDER_SIZE;

    private JDesktopPane desktop;
    private EditFrame editFrame;
    private DebugFrame debugFrame;
    private ConsoleFrame consoleFrame;
    private CallStackFrame stackFrame;

    private DebuggerProcess debuggerProcess;

    private String sourcePath;
    private String inputPath;

    public IDEFrame() {
        this.desktop = new JDesktopPane();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension frameSize = new Dimension(IDE_WIDTH, IDE_HEIGHT);

        setSize(frameSize);
        setLocation((screenSize.width - frameSize.width)/2, 10);
        setTitle(TITLE);
        setVisible(true);
        validate();

        JPanel contentPanel = (JPanel) this.getContentPane();
        contentPanel.add(desktop);
        desktop.setBackground(new Color(215, 215, 255));

        // Ventana de edicion
        editFrame = new EditFrame(this);
        editFrame.setSize(EDITOR_WIDTH, EDITOR_HEIGHT);
        editFrame.setLocation(0, 0);
        desktop.add(editFrame);
        editFrame.setVisible(true);

        // Ventana de depuracion
        debugFrame = new DebugFrame(this);
        debugFrame.setSize(DEBUGGER_WIDTH, DEBUGGER_HEIGHT);
        debugFrame.setLocation(IDE_WIDTH - BORDER_SIZE - DEBUGGER_WIDTH, 0);
        desktop.add(debugFrame);
        debugFrame.setVisible(false);

        // Ventana de consola
        consoleFrame = new ConsoleFrame(this);
        consoleFrame.setSize(CONSOLE_WIDTH, CONSOLE_HEIGHT);
        consoleFrame.setLocation(0, EDITOR_HEIGHT + WINDOW_SPACING);
        desktop.add(consoleFrame);
        consoleFrame.setVisible(false);

        // Ventana de pila de llamadas
        stackFrame = new CallStackFrame(this);
        stackFrame.setSize(STACK_WIDTH, STACK_HEIGHT);
        stackFrame.setLocation(EDITOR_WIDTH + WINDOW_SPACING, 0);
        desktop.add(stackFrame);
        stackFrame.setVisible(false);
    }

    /*
    Procesa un evento de ventana
    @param event, el evento
     */
    protected void processWindowEvent(WindowEvent event) {
        super.processWindowEvent(event);

        if (event.getID() == WindowEvent.WINDOW_CLOSING) {
            if (debuggerProcess != null) {
                debuggerProcess.kill();
            }

            debugFrame.stop();
            System.exit(0);
        }
    }

    /*
    Configura la ruta del archivo fuente
     */
    @Override
    public void setSourcePath(String sourcePath) {
        this.sourcePath = sourcePath;
    }

    /*
    @return la ruta del archivo fuente
     */
    @Override
    public String getSourcePath() {
        return sourcePath != null ? sourcePath : "";
    }

    /*
    Establece la ruta del archivo de datos de entrada en tiempo de ejecucion
    @param inputPath, la ruta
     */
    @Override
    public void setInputPath(String inputPath) {
        this.inputPath = inputPath;
    }

    /*
    @return la ruta del archivo de entrada de datos en tiempo de ejecucion
     */
    @Override
    public String getInputPath() {
        return inputPath != null ? inputPath : "";
    }

    /*
    Inicia el proceso de depurador
    @param sourceName, el nombre del archivo fuente
     */
    @Override
    public void startDebuggerProcess(String sourceName) {
        debuggerProcess = new DebuggerProcess(this, sourceName);
        debuggerProcess.start();
    }

    /*
    Detiene el proceso de depurador
     */
    @Override
    public void stopDebuggerProcess() {
        if (debuggerProcess != null) {
            debuggerProcess.kill();
            debuggerProcess = null;
        }
    }

    /*
    Envia un comando o texto de entrada en tiempo de ejecucion al proceso de depurador
    @param text, la cadena de texto del comando o texto de entrada
    */
    public void sendToDebuggerProcess(String text){
        debuggerProcess.writeToDebuggerStandardInput(text);
    }

    /*
    Configura el mensaje de la ventana de edicion
    @param message, el mensaje
    @param color, el color del mensaje
     */
    @Override
    public void setEditWindowMessage(String message, Color color) {
        editFrame.setMessage(message, color);
    }

    /*
    Limpia los errores de sintaxis de la ventana de edicion
     */
    @Override
    public void clearEditWindowErrors() {
        editFrame.clearEditWindowErrors();
    }

    /*
    Agrega un mensaje de error de sintaxis a los errores de sintaxis de la ventana de edicion
    @param line, el mensaje de error
     */
    @Override
    public void addToEditWindowErrors(String line) {
        editFrame.addError(line);
    }

    /*
    Muestra la ventana de depuracion
    @param sourceName, el nombre del archivo fuente
     */
    @Override
    public void showDebugWindow(String sourceName) {
        desktop.getDesktopManager().deiconifyFrame(debugFrame);
        debugFrame.setTitle("DEPURACION: " + sourceName);
        debugFrame.setVisible(true);
        debugFrame.initialize();
    }

    /*
    Limpia el listado de la ventana de depuracion
     */
    @Override
    public void clearDebugWindowListing() {
        debugFrame.clearListing();
    }

    /*
    Agrega una linea al listado de la ventana de depuracion
    @param line, la linea del listado
     */
    @Override
    public void addToDebugWindowListing(String line) {
        debugFrame.addListingLine(line);
    }

    /*
    Selecciona una linea del listado en la ventana de depuracion
    @param lineNumber, el numero de linea
     */
    @Override
    public void selectDebugWindowListingLine(int lineNumber) {
        debugFrame.selectListingLine(lineNumber);
    }

    /*
    Configura el depurador a una linea del listado
    @param lineNumber, el numero de linea
     */
    @Override
    public void setDebugWindowAtListingLine(int lineNumber) {
        debugFrame.atListingLine(lineNumber);
    }

    /*
    Configura el depurado para romper a una linea del listado
    @param lineNumber, el numero de linea
     */
    @Override
    public void breakDebugWindowAtListingLine(int lineNumber) {
        debugFrame.breakAtListingLine(lineNumber);
    }

    /*
    Configura el mensaje de la ventana del depurador
    @param message, el mensaje
    @param color, el color del mensaje
     */
    @Override
    public void setDebugWindowMessage(String message, Color color) {
        debugFrame.setMessage(message, color);
    }

    /*
    Detiene el depurador
     */
    @Override
    public void stopDebugWindow() {
        debugFrame.stop();
    }

    /*
    Muestra la ventana de pila de llamadas
    @param sourceName, el nombre del archivo fuente
     */
    @Override
    public void showCallStackWindow(String sourceName) {
        desktop.getDesktopManager().deiconifyFrame(stackFrame);
        stackFrame.setTitle("PILA DE LLAMADAS: " + sourceName);
        stackFrame.setVisible(true);
        stackFrame.initialize();
        stackFrame.toBack();

        try {
            debugFrame.setSelected(true);
        } catch (Exception ignore) {}
    }

    /*
    Inicializa la pantalla de pila de llamadas
     */
    @Override
    public void initializeCallStackWindow() {
        stackFrame.initialize();
    }

    /*
    Agrega una rutina invocada a la pantalla de la pila de llamadas
    @param level, el nivel de anidacion de la rutina
    @param header, el cabecero de la rutina
     */
    @Override
    public void addRoutineToCallStackWindow(String level, String header) {
        stackFrame.addRoutine(level, header);
    }

    /*
    Agrega una variable local a la pantalla de la pila de llamadas
    @param name, el nombre de la variable
    @param value, el valor de la variable
     */
    @Override
    public void addVariableToCallStackWindow(String name, String value) {
        stackFrame.addVariable(name, value);
    }

    /*
    Completa la pantalla de la pila de llamadas
     */
    @Override
    public void completeCallStackWindow() {
        stackFrame.complete();
    }

    /*
    Muestra la ventana de consola
     */
    @Override
    public void showConsoleWindow(String sourceName) {
        desktop.getDesktopManager().deiconifyFrame(consoleFrame);
        consoleFrame.setTitle("CONSOLA: " + sourceName);
        consoleFrame.setVisible(true);
        consoleFrame.initialize();
        consoleFrame.toBack();

        try {
            debugFrame.setSelected(true);
        } catch (Exception ignore) {}
    }

    /*
    Limpia la salida de la ventana de consola
     */
    @Override
    public void clearConsoleWindowOutput() {
        consoleFrame.clearOutput();
    }

    /*
    Agrega texto de salida a la ventana de consola
    @param text, el texto
     */
    @Override
    public void addToConsoleWindowOutput(String text) {
        consoleFrame.addToOutput(text);
    }

    /*
    Habilita la entrada en tiempo de ejecucion de la ventana de consola
     */
    public void enableConsoleWindowInput() {
        consoleFrame.enableInput();
    }

    /*
    Deshabilita la entrada en tiempo de ejecucion de la ventana de consola
     */
    @Override
    public void disableConsoleWindowInput() {
        consoleFrame.disableInput();
    }
}
