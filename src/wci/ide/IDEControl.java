package wci.ide;

import java.awt.*;

public interface IDEControl {
    // Etiquetas de linea de salida del depurador
    public static final String LISTING_TAG = "!LISTING:";
    public static final String PARSER_TAG = "!PARSER:";
    public static final String SYNTAX_TAG = "!SYNTAX:";
    public static final String INTERPRETER_TAG = "!INTERPRETER:";

    public static final String DEBUGGER_AT_TAG = "!DEBUGGER.AT:";
    public static final String DEBUGGER_BREAK_TAG = "!DEBUGGER.BREAK:";
    public static final String DEBUGGER_ROUTINE_TAG = "!DEBUGGER.ROUTINE:";
    public static final String DEBUGGER_VARIABLE_TAG = "!DEBUGGER.VARIABLE:";

    /*
    Establece la ruta del archivo fuente
    @param sourcePath, la ruta
     */
    public void setSourcePath(String sourcePath);

    /*
    @return la ruta del archivo fuente
     */
    public String getSourcePath();

    /*
    Establece la ruta del archivo de datos de entrada en tiempo de ejecucion
    @param inputPath, la ruta
     */
    public void setInputPath(String inputPath);

    /*
    @return la ruta del archivo de entrada de datos en tiempo de ejecucion
     */
    public String getInputPath();

    /*
    Inicia el proceso de depurador
    @param sourceName, el nombre del archivo fuente
     */
    public void startDebuggerProcess(String sourceName);

    /*
    Detiene el proceso de depurador
     */
    public void stopDebuggerProcess();

    /*
    Envia un comando o texto de entrada en tiempo de ejecucion al proceso de depurador
    @param text, la cadena de texto del comando o texto de entrada
     */
    public void sendToDebuggerProcess(String text);

    /*
    Establece el mensaje de la ventana de edicion
    @param message, el mensaje
    @param color, el color del mensaje
     */
    public void setEditWindowMessage(String message, Color color);

    /*
    Limpia los errores de sintaxis de la venta de edicion
     */
    public void clearEditWindowErrors();

    /*
    Agrega un mensaje de error de sintaxis a los errores de sintaxis de la ventana de edicion
    @param linea del mensaje de error
     */
    public void addToEditWindowErrors(String line);

    /*
    Muestra la ventana de depuracion
    @param sourceName, el nombre del archivo fuente
     */
    public void showDebugWindow(String sourceName);

    /*
    Limpia el listado de la ventana de depuracion
     */
    public void clearDebugWindowListing();

    /*
    Agrega una linea al listado de la ventana de depuracion
    @param line, la linea del listado
     */
    public void addToDebugWindowListing(String line);

    /*
    Selecciona una linea del listado en la ventana de depuracion
    @param lineNumber, el numero de la linea
     */
    public void selectDebugWindowListingLine(int lineNumber);

    /*
    Configura el depurador a una linea del listado
    @param lineNumber, el numero de linea
     */
    public void setDebugWindowAtListingLine(int lineNumber);

    /*
    Configura el depurador para romper a una linea del listado
    @param lineNumber, el numero de linea
     */
    public void breakDebugWindowAtListingLine(int lineNumber);

    /*
    Configura el mensaje de la ventana de depuracion
    @param message, el mensaje
    @param color, el color del mensaje
     */
    public void setDebugWindowMessage(String message, Color color);

    /*
    Detiene el depurador
     */
    public void stopDebugWindow();

    /*
    Muestra la ventana de pila de llamadas
    @param sourceName, el nombre del archivo fuente
     */
    public void showCallStackWindow(String sourceName);

    /*
    Inicializa la pantalla de pila de llamadas
     */
    public void initializeCallStackWindow();

    /*
    Agrega una rutina invocada a la pantalla de la pila de llamadas
    @param level, el nivel de anidacion de la rutina
    @parma header, el cabecero de la rutina
     */
    public void addRoutineToCallStackWindow(String level, String header);

    /*
    Agrega una variable local a la pantalla de pila de llamadas
    @param name, el nombre de la variable
    @param value, el valor de la variable
     */
    public void addVariableToCallStackWindow(String name, String value);

    /*
    Completa la pantalla de pila de llamadas
     */
    public void completeCallStackWindow();

    /*
    Muestra la ventana de consola
    @param sourceName, el nombre del archivo fuente
     */
    public void showConsoleWindow(String sourceName);

    /*
    Limpia la salida de la ventana de consola
     */
    public void clearConsoleWindowOutput();

    /*
    Agrega texto de salida a la ventana de consola
    @param text, el texto de salida
     */
    public void addToConsoleWindowOutput(String text);

    /*
    Habilita entrada en tiempo de ejecucion de la ventana de consola
     */
    public void enableConsoleWindowInput();

    /*
    Deshabilita la entrada en tiempo de ejecucion de la ventana de consola
     */
    public void disableConsoleWindowInput();
}
