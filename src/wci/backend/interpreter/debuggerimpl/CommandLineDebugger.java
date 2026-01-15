package wci.backend.interpreter.debuggerimpl;

import wci.backend.Backend;
import wci.backend.interpreter.Debugger;
import wci.backend.interpreter.RuntimeStack;
import wci.intermediate.Definition;
import wci.intermediate.SymTabEntry;
import wci.message.Message;

import java.util.ArrayList;

/*
CommandLineDebugger
La version de linea de comando del depurador a nivel de codigo fuente interactivo
 */

public class CommandLineDebugger extends Debugger {
    private CommandProcessor commandProcessor;

    /*
    Constructor
    @param backend, el back end
    @param runtimeStack, la pila de ejecucion
     */
    public CommandLineDebugger(Backend backend, RuntimeStack runtimeStack) {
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
    Muestra una solicitud por un comando para el depurador
     */
    @Override
    public void promptForCommand() {
        System.out.print(">>> Command? ");
    }

    /*
    Parsea un comando de depurador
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
        System.out.println("\n>>> At line " + lineNumber);
    }

    /*
    Procesa un breakpoint en una sentencia
    @param lineNumber, el numero de linea de la sentencia
     */
    @Override
    public void atBreakpoint(Integer lineNumber) {
        System.out.println("\n>>> Breakpoint at line " + lineNumber);
    }

    /*
    Procesa el valor actual de una variable con watchpoint
    @param lineNumber, el numero de linea de la sentencia actual
    @param name, el nombre de la varialbe
    @param value, el valor de la variable
     */
    @Override
    public void atWatchpointValue(Integer lineNumber, String name, Object value) {
        System.out.println("\n>>> At line " + lineNumber + ": " + name + ": " + value.toString());
    }

    /*
    Procesa la asignacion a un nuevo valor de una variable con watchpoint
    @param lineNumber, numero de linea de la sentencia actual
    @param name, el nombre de la variable
    @param value, el nuevo valor
     */
    @Override
    public void atWatchpointAssignment(Integer lineNumber, String name, Object value) {
        System.out.println("\n>>> At line " + lineNumber + ": " + name + " := " + value.toString());
    }

    /*
    Procesa la llamada a una funcion o proceso declarado
    @param lineNumber, el numero de linea de la sentencia actual
    @param routineName, el nombre de la rutina
     */
    @Override
    public void callRoutine(Integer lineNumber, String routineName) {}

    /*
    Procesa el retorno de un proceso o funcion declarado
    @param lineNumber, el numero de linea de la sentencia actual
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
    Muestra la pila de llamadas.
    @param stack, la lista de elementos de la pila de llamadas
     */
    @Override
    public void displayCallStack(ArrayList stack) {
        for (Object item : stack) {
            // Nombre de un proceso o funcion
            if (item instanceof SymTabEntry) {
                SymTabEntry routineId = (SymTabEntry) item;
                String routineName = routineId.getName();
                int level = routineId.getSymTab().getNestingLevel();
                Definition definition = routineId.getDefinition();

                System.out.println(level + ": " + definition.getText().toUpperCase() + " " + routineName);
            }

            // Variable de par nombre-valor
            else if (item instanceof NameValuePair) {
                NameValuePair pair = (NameValuePair) item;
                System.out.print(" " + pair.getVariableName() + ": ");
                displayValue(pair.getValueString());
            }
        }
    }

    /*
    Ejecucion terminada del programa fuente
     */
    @Override
    public void quit() {
        System.out.println("Program terminated.");
        System.exit(-1);
    }

    /*
    Manea un error de comando de depuracion
    @param errorMessage, el mensaje de error
     */
    @Override
    public void commandError(String errorMessage) {
        System.out.println("!!! ERROR: " + errorMessage);
    }

    /*
    Maneja un error de ejecucion del programa fuente
    @param errorMessage, el mensaje de error
    @param lineNumber, el numero de linea fuente donde el error ocurrio
     */
    @Override
    public void runtimeError(String errorMessage, Integer lineNumber) {
        System.out.print("!!! RUNTIME ERROR");
        if (lineNumber != null) {
            System.out.print(" at line " + String.format("%03d", lineNumber));
        }
        System.out.println(": " + errorMessage);
    }
}
