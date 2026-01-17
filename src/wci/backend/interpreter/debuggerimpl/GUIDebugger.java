package wci.backend.interpreter.debuggerimpl;

import wci.backend.Backend;
import wci.backend.interpreter.Debugger;
import wci.backend.interpreter.RuntimeStack;
import wci.intermediate.Definition;
import wci.intermediate.SymTabEntry;
import wci.message.Message;

import java.util.ArrayList;

import static wci.ide.IDEControl.*;

/*
GUIDebugger
Version GUI del depurador a nivel de codigo fuente interactivo
 */

public class GUIDebugger extends Debugger {
    private CommandProcessor commandProcessor;

    /*
    Constructor
    @param backend, el back end
    @param runtimeStack, la pila de ejecucion
     */
    public GUIDebugger(Backend backend, RuntimeStack runtimeStack) {
        super(backend, runtimeStack);
        commandProcessor = new CommandProcessor(this);
    }

    /*
    Procesa un mensaje del back end
    @param message, el mensaje
     */
    @Override
    public void processMessage(Message message) {
        commandProcessor.processMessage(message);
    }

    /*
    Muestra una solicitud de comando de depuracion
     */
    @Override
    public void promptForCommand() {}

    /*
    Parsea un comando de depuracion
    @return verdadero para parsear otro comando inmediatamente, sino falso
     */
    @Override
    public boolean parseCommand() {
        return commandProcessor.parseCommand();
    }

    /*
    Procesa una sentencia fuente
    @param lineNumber, el numero de linea de la sentencia
     */
    @Override
    public void atStatement(Integer lineNumber) {
        System.out.println(DEBUGGER_AT_TAG + lineNumber);
    }

    /*
    Procesa un brakpoint en una sentencia
    @param lineNumber, el numero de linea de la sentencia
     */
    @Override
    public void atBreakpoint(Integer lineNumber) {
        System.out.println(DEBUGGER_BREAK_TAG + lineNumber);
    }

    /*
    Procesa el valor actual de una variable con watchpoint
    @param lineNumber, el numero de linea de la sentencia actual
    @param name, el nombre de la variable
    @param value, el valor de la variable
     */
    @Override
    public void atWatchpointValue(Integer lineNumber, String name, Object value) {}

    /*
    Procesa la asignacion de un nuevo valor a una variable con watchpoint
    @param lineNumber, el numero de linea de la sentencia actual
    @param name, el nombre de la variable
    @param value, el nuevo valor de la variable
     */
    @Override
    public void atWatchpointAssignment(Integer lineNumber, String name, Object value) {}

    /*
    Procesa la llamada a un proceso o funcion declarado
    @param lineNumber, el numero de linea actual de la sentencia
    @param routineName, el nombre de la rutina
     */
    @Override
    public void callRoutine(Integer lineNumber, String routineName) {}

    /*
    Procesa el retorno de un proceso o funcion declarado
    @param lineNumber, el numero de linea actual de la sentencia
    @param routineName, el nombre de la rutina
     */
    @Override
    public void returnRoutine(Integer lineNumber, String routineName) {}

    /*
    Muestra un valor
    @param valueString, la cadena de texto del valor
     */
    @Override
    public void displayValue(String valueString) {
        System.out.println(valueString);
    }

    /*
    Muestra la pila de llamadas
    @param stack, la lista de elementos de la pila de llamadas
     */
    @Override
    public void displayCallStack(ArrayList stack) {
        // Cabecero de la pila de llamadas
        System.out.println(DEBUGGER_ROUTINE_TAG + -1);

        for (Object item : stack) {

            // Nombre de un proceso o funcion
            if(item instanceof SymTabEntry) {
                SymTabEntry routineId = (SymTabEntry) item;
                String routineName = routineId.getName();
                int level = routineId.getSymTab().getNestingLevel();
                Definition definition = routineId.getDefinition();

                System.out.println(DEBUGGER_ROUTINE_TAG + level + ":" + definition.getText().toUpperCase() + " " + routineName);
            }

            // Par de nombre-valor de variable
            else if (item instanceof NameValuePair) {
                NameValuePair pair = (NameValuePair) item;
                System.out.print(DEBUGGER_VARIABLE_TAG + pair.getVariableName() + ":");
                displayValue(pair.getValueString());
            }
        }

        // Llama al footer de la pila
        System.out.println(DEBUGGER_ROUTINE_TAG + -2);
    }

    /*
    Termina la ejecucion del programa fuente
     */
    @Override
    public void quit() {
        System.out.println("!INTERPRETER:Program terminated.");
        System.exit(-1);
    }

    /*
    Maneja un error de comando de depuracion
    @param errorMessage, el mensaje de error
     */
    @Override
    public void commandError(String errorMessage) {
        runtimeError(errorMessage, 0);
    }

    /*
    Maneja un error en tiempo de ejecucion de un programa fuente
    @param errorMessage, el mensaje de error
    @param lineNumber, el numero de linea fuente donde ocurrio el error
     */
    @Override
    public void runtimeError(String errorMessage, Integer lineNumber) {
        System.out.print("*** RUNTIME ERROR");
        if (lineNumber != null) {
            System.out.print(" AT LINE " + String.format("%03d", lineNumber));
        }
        System.out.println(": " + errorMessage);
    }
}
