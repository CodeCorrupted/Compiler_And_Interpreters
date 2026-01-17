package wci.ide;

import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import static wci.ide.IDEControl.*;

/*
DebuggerProcess
El proceso de depurador para el IDE Pascal
 */

public class DebuggerProcess extends Thread{
    private IDEControl control; // la interfaz de control de IDE
    private Process process; // el proceso de depurador
    private String sourceName; // el nombre del archivo fuente
    private PrintWriter toDebuggerStream; // Flujo I/O del depurador para IDE
    private DebuggerOutput debuggerOutput; // Salida del proceso de depurador
    private boolean haveSyntaxErrors = false; // verdadero si hay errores de sintaxis
    private boolean debugging = false; // verdadero si I/O del proceso de depurador

    /*
    Constructor
    @param control, el control IDE
    @param sourceName, el nombre del archivo fuente
     */
    public DebuggerProcess(IDEControl control, String sourceName) {
        this.control = control;
        this.sourceName = sourceName;
    }

    // El comando que inicia el proceso de depurador
    private static final String COMMAND = "java -cp out/production/Compiler_Interpreter_Pascal Pascal execute %s %s";

    /*
    Ejecuta el proceso
     */
    public void run() {
        try {
            // Comienza el proceso de depurador de Pascal
            String command = String.format(COMMAND, control.getSourcePath(), control.getInputPath());
            process = Runtime.getRuntime().exec(command);

            // Captura el flujo de entrada del proceso
            toDebuggerStream = new PrintWriter(process.getOutputStream());

            // Lee y despacha el texto de salida del
            // proceso de depurador para procesar
            debuggerOutput = new DebuggerOutput(process);
            dispatchDebuggerOutput();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /*
    Mata el proceso de depurador
     */
    public void kill() {
        if (process != null) {
            process.destroy();
            process = null;
        }
    }

    /*
    Escribe un comando o entrada de texto
    a la entrada estandar del proceso de depurador
    @param text, el comando o entrada de texto
     */
    public void writeToDebuggerStandardInput(String text) {
        synchronized (DebuggerProcess.class) {
            toDebuggerStream.println(text);
            toDebuggerStream.flush();

            if (debugging) {
                System.err.println("Sent: '" + text + "'");
            }
        }
    }

    /*
    Lee y despacha texto de salida del proceso de depurador para procesar
    @throws Exception si ocurrio un error
     */
    private void dispatchDebuggerOutput() throws Exception {
        String text;

        // Cicla para procesar el texto de salida del depurador
        // que puede contener etiquetas de salida embebidas
        do {
            text = debuggerOutput.next();
            if (debugging) {
                System.out.println("Read: '" + text + "'");
            }

            int index;
            do {
                Thread.sleep(1);
                index = text.indexOf('!');

                // El texto de salida de depurador contiene el caracter !
                // Puede que inicie con una etiqueta de salida
                if (index >= 0) {
                    // Agrega cualquier texto precedente a la ventana de consola
                    if (index > 0) {
                        String precedingText = text.substring(0, index);
                        control.addToConsoleWindowOutput(precedingText);
                        text = text.substring(index);
                    }

                    // Si, era una etiqueta de salida. No cicla otra vez
                    if (processTag(text)) {
                        index = -1;
                    }

                    // No, no lo era
                    // Cicla otra vez para procesar el resto del texto de salida
                    else {
                        control.addToConsoleWindowOutput("!");
                        text = text.substring(1);
                    }
                }

                // Envia el texto de salida a la ventana de consola
                else {
                    control.addToConsoleWindowOutput(text);
                }
            } while (index >= 0);
        } while (!text.startsWith(INTERPRETER_TAG));
    }

    /*
    Procesa una etiqueta en el texto de salida
    @param text, el texto de salida
    @return verdadero si proceso una etiqueta, sino falso
     */
    private boolean processTag(String text) {
        // Linea de listado
        if (text.startsWith(LISTING_TAG)) {
            control.addToDebugWindowListing(text.substring(LISTING_TAG.length()));
            return true;
        }

        // Mensaje de error de sintaxis
        else if (text.startsWith(SYNTAX_TAG)) {
            String errorMessage = text.substring(SYNTAX_TAG.length());
            control.addToEditWindowErrors(errorMessage);
            haveSyntaxErrors = true;
            return true;
        }

        // Parsea el mensaje
        else if (text.startsWith(PARSER_TAG)) {
            control.setEditWindowMessage(text.substring(PARSER_TAG.length()), haveSyntaxErrors ? Color.RED : Color.BLUE);

            if (!haveSyntaxErrors) {
                control.clearEditWindowErrors();
                control.setDebugWindowMessage("", Color.BLUE);
                control.showDebugWindow(sourceName);
                control.showCallStackWindow(sourceName);
                control.showConsoleWindow(sourceName);
            } else {
                control.setDebugWindowMessage("Fix syntax errors.", Color.RED);
                control.stopDebuggerProcess();
                control.disableConsoleWindowInput();
            }

            return true;
        }

        // Depurador en la sentencia fuente
        else if (text.startsWith(DEBUGGER_AT_TAG)) {
            String lineNumber = text.substring(DEBUGGER_AT_TAG.length());
            control.setDebugWindowAtListingLine(Integer.parseInt(lineNumber.trim()));
            control.setDebugWindowMessage(" ", Color.BLUE);
            return true;
        }

        // Break de depurador en la sentencia fuente
        else if (text.startsWith(DEBUGGER_BREAK_TAG)) {
            String lineNumber = text.substring(DEBUGGER_BREAK_TAG.length());
            control.breakDebugWindowAtListingLine(Integer.parseInt(lineNumber.trim()));
            control.setDebugWindowMessage("Break at text " + lineNumber, Color.BLUE);
            return true;
        }

        // El depurador agrega una rutina a la pila de llamadas
        else if (text.startsWith(DEBUGGER_ROUTINE_TAG)) {
            String components[] = text.split(":");
            String level = components[1].trim();

            // Cabecero
            if (level.equals("-1")) {
                control.initializeCallStackWindow();
            }

            // Footer
            else if (level.equals("-2")) {
                control.completeCallStackWindow();
            }

            // Nombre de la rutina
            else {
                String header = components[2].trim();
                control.addRoutineToCallStackWindow(level, header);
            }

            return true;
        }

        // El depurador agrega una variable local a la pila de llamadas
        else if (text.startsWith(DEBUGGER_VARIABLE_TAG)) {
            text = text.substring(DEBUGGER_VARIABLE_TAG.length());
            int index = text.indexOf(":");
            String name = text.substring(0, index);
            String value = text.substring(index + 1);

            control.addVariableToCallStackWindow(name, value);
            return true;
        }

        // Mensaje del interprete
        else if (text.startsWith(INTERPRETER_TAG)) {
            control.setDebugWindowMessage(text.substring(INTERPRETER_TAG.length()), Color.BLUE);
            control.stopDebugWindow();
            control.disableConsoleWindowInput();
            return true;
        } else {
            return false; // no era una etiqueta de salida
        }
    }

    /*
    Salida del depurador
     */
    private class DebuggerOutput {
        private static final int BUFFER_SIZE = 1024;

        private BufferedReader fromDebuggerStream; // depurador al flujo I/O de IDE
        private char buffer[]; // buffer de salida
        private int start; // inicio de la linea de salida
        private int index; // indice de \n o fin de linea
        private int prevIndex; // indice previo
        private int length; // largo del texto de salida

        /*
        Constructor
        @param process, el proceso del interprete
         */
        private DebuggerOutput(Process process) {
            fromDebuggerStream = new BufferedReader(new InputStreamReader(process.getInputStream()));
            buffer = new char[BUFFER_SIZE];
            start = 0;
            length = 0;
        }

        /*
        Obtiene la proxima linea de salida parcial o completa
        @return la linea de salida
        @throws Exception si ocurrio un error
         */
        private String next() throws Exception {
            String output = "";

            // Cicla para procesar la salida del interprete
            for (;;) {
                Thread.sleep(1);
                index = findEol(prevIndex);

                // Se encontro el fin de linea: retorna la linea
                if (index < length) {
                    output += new String(buffer, start, index - start + 1);
                    start = index + 1;
                    prevIndex = start;

                    if (debugging) {
                        System.err.println("Output: '" + output + "'");
                    }

                    return output;
                }

                // Sin fin de linea: agrega a la salida actual
                if (index > start) {
                    output += new String(buffer, start, index - start);
                }

                // Prepara para leer otra vez en el buffer
                start = 0;
                length = 0;
                prevIndex = 0;

                // Lee mas salida, si hay disponible
                if (fromDebuggerStream.ready()) {
                    length = readFromDebuggerStandardOutput();
                }

                // No hay mas salida: retorna la salida actual
                else {
                    if (debugging) {
                        System.err.println("Output: '" + output + "'");
                    }

                    return output;
                }
            }
        }

        /*
        Lee el estado del depurador o salida de ejecucion
        de la salida estandar del depurador
        @return el numero de caracteres de lo leido
        @throws Exception, si ocurrio un error
         */
        private int readFromDebuggerStandardOutput() throws Exception {
            return fromDebuggerStream.read(buffer);
        }

        /*
        Busca el \n en la salida
        @param index, el indice para iniciar a buscar
        @return el indice de \n o el final de la entrada
         */
        private int findEol(int index) {
            while ((index < length) && (buffer[index] != '\n')) {
                ++index;
            }

            return index;
        }
    }
}
