package wci.backend.interpreter;

/*
Debugger
Interfaz para el depurador a nivel de codigo fuente interactivo
 */

import wci.backend.Backend;
import wci.frontend.Scanner;
import wci.frontend.Source;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalScanner;
import wci.frontend.pascal.PascalTokenType;
import wci.message.Message;
import wci.message.MessageListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;

import static wci.frontend.pascal.PascalTokenType.*;

public abstract class Debugger {
    private RuntimeStack runtimeStack; // pila de ejecucion
    private HashSet<Integer> breakpoints; // conjunto de breakpoints
    private HashSet<String> watchpoints; // conjunto de watchpoints

    private Scanner commandInput; // fuente de entrada para los comandos

    /*
    Constructor
    @param backend, el back end
    @param runtimeStack, la pila de ejecucion
     */
    public Debugger(Backend backend, RuntimeStack runtimeStack) {
        this.runtimeStack = runtimeStack;
        backend.addMessageListener(new BackendMessageListener());

        breakpoints = new HashSet<Integer>();
        watchpoints = new HashSet<String>();

        // Crea la entrada de comandos de la entrada estandar
        try {
            commandInput = new PascalScanner(new Source(new BufferedReader(new InputStreamReader(System.in))));
        } catch (IOException ignored) {}
    }

    /*
    Listeners para los mensajes back end
     */
    private class BackendMessageListener implements MessageListener {
        /*
        LLamado por el back end cuando sea que produce un mensaje
        @param message, el mensaje
         */
        @Override
        public void messageReceived(Message message) {
            processMessage(message);
        }
    }

    /*
    Lee los comandos de depuracion
     */
    public void readCommands() {
        do {
            promptForCommand();
        } while (parseCommand());
    }

    /*
    Retorna el token actual de la entrada de comandos
    @return el token
    @throws Exception si ocurrio un error
     */
    public Token currentToken() throws Exception {
        return commandInput.currentToken();
    }

    /*
    Retorna el siguiente token de la entrada de comandos
    @return el token
    @throws Exception, si ocurrio un error
     */
    public Token nextToken() throws Exception {
        return commandInput.nextToken();
    }

    /*
    Obtiene el siguiente token de palabra de la entrada de comandos
    @param errorMessage, el mensaje de error si una excepcion es lanzada
    @return el texto del token de palabra
    @throws Exception, si ocurrio un error
     */
    public String getWord(String errorMessage) throws Exception {
        Token token = currentToken();
        TokenType type = token.getType();

        if (type == IDENTIFIER) {
            String word = token.getText().toLowerCase();
            nextToken();
            return word;
        } else {
            throw new Exception(errorMessage);
        }
    }

    /*
    Obtiene el siguiente token de constante entera de la entrada de comandos
    @param errorMessage, el mensaje de error si una excepcion es lanzada
    @return el valor entero de la constante
    @throws Exception, si ocurrio un error
     */
    public Integer getInteger(String errorMessage) throws Exception {
        Token token = currentToken();
        TokenType type = token.getType();

        if (type == INTEGER) {
            Integer value = (Integer) token.getValue();
            nextToken();
            return value;
        } else {
            throw new Exception(errorMessage);
        }
    }

    /*
    Obtiene el valor del siguiente token de constante de la entrada de comandos
    @param errorMessage, el mensaje de error si una excepcion es lanzada
    @return el valor de  la constante
    @throws Exception, si ocurrio un error
     */
    public Object getValue(String errorMessage) throws Exception {
        Token token = currentToken();
        TokenType tokenType = token.getType();
        boolean sign = false;
        boolean minus = false;

        // Signo unario mas o menos
        if ((tokenType == MINUS) | (tokenType == PLUS)) {
            sign = true;
            minus = tokenType == MINUS;
            token = nextToken();
            tokenType = token.getType();
        }

        switch ((PascalTokenType) tokenType) {

            case INTEGER: {
                Integer value = (Integer) token.getValue();
                nextToken();
                return minus ? -value : value;
            }

            case REAL: {
                Float value = (Float) token.getValue();
                nextToken();
                return minus ? -value : value;
            }

            case STRING: {
                if (sign) {
                    throw new Exception(errorMessage);
                } else {
                    String value = (String) token.getValue();
                    nextToken();
                    return value.charAt(0);
                }
            }

            case IDENTIFIER: {
                if (sign) {
                    throw new Exception(errorMessage);
                } else {
                    String name = token.getText();
                    nextToken();

                    if (name.equalsIgnoreCase("true")) {
                        return (Boolean) true;
                    } else if (name.equalsIgnoreCase("false")) {
                        return (Boolean) false;
                    } else {
                        throw new Exception(errorMessage);
                    }
                }
            }

            default: {
                throw new Exception(errorMessage);
            }
        }
    }

    /*
    Salta el resto de esta linea de entrada de comandos
    @throws Exception si ocurrio un error
     */
    public void skipToNextCommand() throws Exception {
        commandInput.skipToNextLine();
    }

    /*
    Establece un breakpoint en la linea fuente
    @param lineNumber, el numero de linea de la fuente
     */
    public void setBreakpoint(Integer lineNumber) {
        breakpoints.add(lineNumber);
    }

    /*
    Elimina un breakpoint en la linea fuente
    @param lineNumber, el numero de linea de la fuente
     */
    public void unsetBreakpoint(Integer lineNumber) {
        breakpoints.remove(lineNumber);
    }

    /*
    Revisa si una linea fuente tiene un breakpoint
    @param lineNumber, el numero de linea de la fuente
    @return verdadero si tiene un breakpoint, sino falso
     */
    public boolean isBreakpoint(Integer lineNumber) {
        return breakpoints.contains(lineNumber);
    }

    /*
    Establece un watchpoint en una variable
    @param name, el nombre de la variable
     */
    public void setWatchpoint(String name) {
        watchpoints.add(name);
    }

    /*
    Elimina un watchpoint en una variable
    @param name, el nombre de la variable
     */
    public void unsetWatchpoint(String name) {
        watchpoints.remove(name);
    }

    /*
    Revisa si una variable tiene un watchpoint
    @param name, el nombre de la variable
    @return verdadero si tiene un watchpoint, sino falso
     */
    public boolean isWatchpoint(String name) {
        return watchpoints.contains(name);
    }

    /*
    Procesa un mensaje del back end
    @param message, el mensaje
     */
    public abstract void processMessage(Message message);

    /*
    Muestra una peticion para un comando de depuracion
     */
    public abstract void promptForCommand();

    /*
    Parsea un comando de depuracion
    @return verdadero para parsear otro comando inmediatamente, sino falso
     */
    public abstract boolean parseCommand();

    /*
    Procesa una sentencia fuente
    @param lineNumber, el numero de linea de la fuente
     */
    public abstract void atStatement(Integer lineNumber);

    /*
    Procesa un breakpoint en una sentencia
    @param lineNumber, el numero de linea de la fuente
     */
    public abstract void atBreakpoint(Integer lineNumber);

    /*
    Procesa el valor actual de una variable con watchpoint
    @param lienNumber, el numero de linea de la fuente
    @param name, el nombre de la variable
    @param value, el valor de la variable
     */
    public abstract void atWatchpointValue(Integer lineNumber, String name, Object value);

    /*
    Procesa la asignacion a un nuevo valor de una variable con watchpoint
    @param lineNumber, el numero de linea de la fuente
    @param name, el nombre de la variable
    @param value, el nuevo valor
     */
    public abstract void atWatchpointAssignment(Integer lineNumber, String name, Object value);

    /*
    Procesa llamadas a un proceso o funcion declarado
    @param lineNumber, el numero de linea de la sentencia actual
    @param routineName, el nombre de la rutina
     */
    public abstract void callRoutine(Integer lineNumber, String routineName);

    /*
    Procesa el retorno de una funcion o proceso declarado
    @param lineNumber, el numero de linea de la sentencia actual
    @param routineName, el nombre de la rutina
     */
    public abstract void returnRoutine(Integer lineNumber, String routineName);

    /*
    Muestra un valor
    @param valueString, la cadena de texto del valor
     */
    public abstract void displayValue(String valueString);

    /*
    Muestra la pila de llamadas
    @param stack, la lista de elementos de la pila de llamadas
     */
    public abstract void displayCallStack(ArrayList stack);

    /*
    Ejecucion terminada del programa fuente
     */
    public abstract void quit();

    /*
    Manejar un error de comando de depuracion
    @param errorMessage, el mensaje de error
     */
    public abstract void commandError(String errorMessage);

    /*
    Maneja un error de ejecucion del programa fuente
    @param errorMessage, el mensaje de error
    @param lineNumber, el numero de linea de la fuente donde ocurrio el error
     */
    public abstract void runtimeError(String errorMessage, Integer lineNumber);

    public RuntimeStack getRuntimeStack() {
        return runtimeStack;
    }

    public HashSet<Integer> getBreakpoints() {
        return breakpoints;
    }

    public HashSet<String> getWatchpoints() {
        return watchpoints;
    }

    public Scanner getCommandInput() {
        return commandInput;
    }
}
