package wci.backend.interpreter.debuggerimpl;

/*
CommandProcessor
Procesador de comandos para el depurador a nivel de codigo fuente interactivo
 */

import wci.backend.interpreter.ActivationRecord;
import wci.backend.interpreter.Cell;
import wci.backend.interpreter.Debugger;
import wci.backend.interpreter.RuntimeStack;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabEntry;
import wci.message.Message;
import wci.message.MessageType;

import java.util.ArrayList;

import static wci.frontend.pascal.PascalTokenType.SEMICOLON;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_SYMTAB;

public class CommandProcessor {
    private Debugger debugger; // el depurador
    private boolean stepping; // verdadero cuando se ejecuta paso a paso

    public CommandProcessor(CommandLineDebugger commandLineDebugger) {
        this.debugger = commandLineDebugger;
        this.stepping = true;
    }

    /*
    Procesa un mensaje del back end
    @param message, el mensaje
     */
    protected void processMessage(Message message) {
        MessageType type = message.getType();

        switch (type) {

            case SOURCE_LINE: {
                int lineNumber = (Integer) message.getBody();

                if (stepping) {
                    debugger.atStatement(lineNumber);
                    debugger.readCommands();
                } else if (debugger.isBreakpoint(lineNumber)) {
                    debugger.atBreakpoint(lineNumber);
                    debugger.readCommands();
                }

                break;
            }

            case FETCH: {
                Object body[] = (Object[]) message.getBody();
                String variableName = ((String) body[1]).toLowerCase();

                if (debugger.isWatchpoint(variableName)) {
                    int lineNumber = (Integer) body[0];
                    Object value = body[2];

                    debugger.atWatchpointValue(lineNumber, variableName, value);
                }

                break;
            }

            case ASSIGN: {
                Object body[] = (Object[]) message.getBody();
                String variableName = ((String) body[1]).toLowerCase();

                if (debugger.isWatchpoint(variableName)) {
                    int lineNumber = (Integer) body[0];
                    Object value = body[2];

                    debugger.atWatchpointAssignment(lineNumber, variableName, value);
                }

                break;
            }

            case CALL: {
                Object body[] = (Object[]) message.getBody();
                int lineNumber = (Integer) body[0];
                String routineName = (String) body[1];

                debugger.callRoutine(lineNumber, routineName);
                break;
            }

            case RETURN: {
                Object body[] = (Object[]) message.getBody();
                int lineNumber = (Integer) body[0];
                String routineName = (String) body[1];

                debugger.returnRoutine(lineNumber, routineName);
                break;
            }

            case RUNTIME_ERROR: {
                Object body[] = (Object[]) message.getBody();
                String errorMessage = (String) body[0];
                Integer lineNumber = (Integer) body[1];

                debugger.runtimeError(errorMessage, lineNumber);
                break;
            }
        }
    }

    /*
    Parsea un comando de depuracion
    @return verdadero para parsear otro comando inmediatamente, sino falso
     */
    protected boolean parseCommand() {
        boolean anotherCommand = true;

        // Parsea un comando
        try {
            debugger.nextToken();
            String command = debugger.getWord("Command expected.");
            anotherCommand = executeCommand(command);
        } catch (Exception ex) {
            debugger.commandError(ex.getMessage());
        }

        // Salta al siguiente comando
        try {
            debugger.skipToNextCommand();
        } catch (Exception ex) {
            debugger.commandError(ex.getMessage());
        }

        return anotherCommand;
    }

    /*
    Ejecuta un comando de depuracion
    @param command, la cadena de texto del comando
    @return verdadero para parsear otro comando inmediatamente, sino falso
    @throws Exception, si ocurrio un error
     */
    private boolean executeCommand(String command) throws Exception {
        stepping = false;

        if (command.equals("step")) {
            stepping = true;
            checkForSemicolon();
            return false;
        }

        if (command.equals("break")) {
            Integer lineNumber = debugger.getInteger("Line number expected.");
            checkForSemicolon();
            debugger.setBreakpoint((Integer) lineNumber);
            return true;
        }

        if (command.equals("unbreak")) {
            Integer lineNumber = debugger.getInteger("Line number expected");
            checkForSemicolon();
            debugger.unsetBreakpoint((Integer) lineNumber);
            return true;
        }

        if (command.equals("watch")) {
            String name = debugger.getWord("Variable name expected.");
            checkForSemicolon();
            debugger.setWatchpoint(name);
            return true;
        }

        if (command.equals("unwatch")) {
            String name = debugger.getWord("Variable name expected");
            checkForSemicolon();
            debugger.unsetWatchpoint(name);
            return true;
        }

        if (command.equals("stack")) {
            checkForSemicolon();
            stack();
            return true;
        }

        if (command.equals("show")) {
            show();
            return true;
        }

        if (command.equals("assign")) {
            assign();
            return true;
        }

        if (command.equals("go")) {
            checkForSemicolon();
            return false;
        }

        if (command.equals("quit")) {
            checkForSemicolon();
            debugger.quit();
        }

        throw new Exception("Invalid command: '" + command + "'.");
    }

    /*
    Crea la pila de llamadas para mostrar
     */
    private void stack() {
        ArrayList callStack = new ArrayList<>();

        // Cicla sobre los registros de activacion en la pila de ejecucion
        // comenzando por la cima de la pila
        RuntimeStack runtimeStack = debugger.getRuntimeStack();
        ArrayList<ActivationRecord> arList = runtimeStack.records();
        for (int i = arList.size() - 1; i >= 0 ; --i) {
            ActivationRecord ar = arList.get(i);
            SymTabEntry routineId = ar.getRoutineId();

            // Agrega la entrada de tabla de simbolos del proceso o funcion
            callStack.add(routineId);

            // Crea y agrega un par nombre-valor por cada variable local
            for (String name : ar.getAllNames()) {
                Object value = ar.getCell(name).getValue();
                callStack.add(new NameValuePair(name, value));
            }
        }

        // Muestra la pila de llamadas
        debugger.displayCallStack(callStack);
    }

    /*
    Muestra el valor actual de una variable
    @throws Exception si ocurrio un error
     */
    private void show() throws Exception {
        CellTypePair pair = createCellTypePair();
        Cell cell = pair.getCell();

        checkForSemicolon();
        debugger.displayValue(NameValuePair.valueString(cell.getValue()));
    }

    /*
    Asigna un nuevo valor a una variable
    @throws Exception si ocurrio un error
     */
    private void assign() throws Exception {
        CellTypePair pair = createCellTypePair();
        Object newValue = debugger.getValue("Invalid value.");

        checkForSemicolon();
        pair.setValue(newValue);
    }

    /*
    Crea un par de tipo de dato-celda
    @return el objeto CellTypePair
    @throws Exception si ocurre un error
     */
    private CellTypePair createCellTypePair() throws Exception {
        RuntimeStack runtimeStack = debugger.getRuntimeStack();
        int currentLevel = runtimeStack.currentNestingLevel();
        ActivationRecord ar = null;
        Cell cell = null;

        // Parsea el nombre de la variable
        String variableName = debugger.getWord("Variable name expected");

        // Encuentra la celda de la variable en la pila de llamadas
        for (int level = currentLevel; (cell == null) && (level > 0) ; --level) {
            ar = runtimeStack.getTopMost(level);
            cell = ar.getCell(variableName);
        }

        if (cell == null) {
            throw new Exception("Undeclared variable name: '" + variableName + "'.");
        }

        // Parametro VAR
        if (cell.getValue() instanceof Cell) {
            cell = (Cell) cell.getValue();
        }

        // Encuentra la entrada de tabla de símbolos de la variable
        SymTab symTab = (SymTab) ar.getRoutineId().getAttribute(ROUTINE_SYMTAB);
        SymTabEntry id = symTab.lookup(variableName);

        return new CellTypePair(id.getTypeSpec(), cell, debugger);
    }

    /*
    Verifica que el comando termine con un punto y coma
    @throws Exception, si ocurrio un error
     */
    private void checkForSemicolon() throws Exception {
        if (debugger.currentToken().getType() != SEMICOLON) {
            throw new Exception("Invalid command syntax.");
        }
    }
}
