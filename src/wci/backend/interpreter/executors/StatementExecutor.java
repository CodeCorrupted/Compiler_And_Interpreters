package wci.backend.interpreter.executors;

import wci.backend.interpreter.Cell;
import wci.backend.interpreter.Executor;
import wci.backend.interpreter.memoryimpl.MemoryFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.TypeSpec;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;
import wci.intermediate.symtabimpl.Predefined;
import wci.message.Message;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static wci.backend.interpreter.RuntimeErrorCode.*;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.LINE;
import static wci.intermediate.typeimpl.TypeFormImpl.SUBRANGE;
import static wci.intermediate.typeimpl.TypeKeyImpl.SUBRANGE_MAX_VALUE;
import static wci.intermediate.typeimpl.TypeKeyImpl.SUBRANGE_MIN_VALUE;
import static wci.message.MessageType.*;

public class StatementExecutor extends Executor {
    /*
    Constructor
    @param parent, el executor padre
     */
    public StatementExecutor(Executor parent) {
        super(parent);
    }

    /*
    Ejecuta una sentencia
    sera sobrescrito por las subclases ejecutoras especializadas
    @param node, el nodo root de la sentencia
    @return null
     */
    public Object execute(ICodeNode node) {
        ICodeNodeTypeImpl nodeType = (ICodeNodeTypeImpl) node.getType();

        // Envia un mensaje sobre la linea fuente actual
        sendSourceLineMessage(node);

        switch (nodeType) {

            case COMPOUND : {
                CompoundExecutor compoundExecutor = new CompoundExecutor(this);
                return compoundExecutor.execute(node);
            }

            case ASSIGN: {
                AssignmentExecutor assignmentExecutor = new AssignmentExecutor(this);
                return assignmentExecutor.execute(node);
            }

            case LOOP: {
                LoopExecutor loopExecutor = new LoopExecutor(this);
                return loopExecutor.execute(node);
            }

            case IF: {
                IfExecutor ifExecutor = new IfExecutor(this);
                return ifExecutor.execute(node);
            }

            case SELECT: {
                SelectExecutor selectExecutor = new SelectExecutor(this);
                return selectExecutor.execute(node);
            }

            case CALL: {
                CallExecutor callExecutor = new CallExecutor(this);
                return callExecutor.execute(node);
            }

            case NO_OP: return null;

            default: {
                errorHandler.flag(node, UNIMPLEMENTED_FEATURE, this);
                return null;
            }
        }
    }

    /*
    Envia un mensaje sobre la linea fuente actual
    @param node, el nodo de sentencia
     */
    private void sendSourceLineMessage(ICodeNode node) {
        Object lineNumber = node.getAttribute(LINE);

        // Envia el mensaje SOURCE_LINE
        if (lineNumber != null) {
            sendMessage(new Message(SOURCE_LINE, lineNumber));
        }
    }

    /*
    Convierte una cadena de texto de Java a un caracter o cadena de texto de Pascal
    @param targetType, la especificacion de tipo del objetivo
    @param javaValue, la cadena de texto de java
    @return el caracter o cadena de texto de Pascal
     */
    protected Object toPascal(TypeSpec targetType, Object javaValue) {
        if (javaValue instanceof String) {
            String string = (String) javaValue;

            if (targetType == Predefined.charType) {
                return string.charAt(0); // caracter Pascal
            } else if (targetType.isPascalString()) {
                Cell charCells[] = new Cell[string.length()];

                // Construye un arreglo de caracteres
                for (int i = 0; i < string.length(); ++i) {
                    charCells[i] = MemoryFactory.createCell(string.charAt(i));
                }

                return charCells; // cadena de texto de Pascal (arreglo de caracteres)
            } else {
                return javaValue;
            }
        } else {
            return javaValue;
        }
    }

    /*
    Convierte una cadena de texto de Pascal a cadena de texto de Java
    @param targetType, la especificacion de tipo del objetivo
    @param pascalValue, la cadena de texto de Pascal
    @return la cadena de texto de Java
     */
    protected Object toJava(TypeSpec targetType, Object pascalValue) {
        if ((pascalValue instanceof Cell[]) && (((Cell[]) pascalValue)[0].getValue() instanceof Character)) {
            Cell charCells[] = (Cell[]) pascalValue;
            StringBuilder string = new StringBuilder(charCells.length);

            // Construye una cadena de texto de Java
            for (Cell ref : charCells) {
                string.append((Character) ref.getValue());
            }

            return string.toString(); // cadena de texto de Java
        } else {
            return pascalValue;
        }
    }

    /*
    Retorna una copia de un valor de Pascal
    @param value, el valor
    @param node, el nodo de sentencia
    @return la copia
     */
    protected Object copyOf(Object value, ICodeNode node) {
        Object copy = null;

        if (value instanceof Integer) {
            copy = new Integer((Integer) value);
        } else if (value instanceof Float) {
            copy = new Float((Float) value);
        } else if (value instanceof Character) {
            copy = new Character((Character) value);
        } else if (value instanceof Boolean) {
            copy = new Boolean((Boolean) value);
        } else if (value instanceof String) {
            copy = new String((String) value);
        } else if (value instanceof HashMap<?,?>) {
            copy = copyRecord((HashMap<String, Object>) value, node);
        } else {
            copy = copyArray((Cell[]) value, node);
        }

        return copy;
    }

    /*
    Retorna una copia de un record de Pascal
    @param value, el valor hashmap del record
    @param node, el nodo de sentencia
    @return la copia del hashmap
     */
    private Object copyRecord(HashMap<String, Object> value, ICodeNode node) {
        HashMap<String, Object> copy = new HashMap<String, Object>();

        if (value != null) {
            Set<Map.Entry<String, Object>> entries = value.entrySet();
            Iterator<Map.Entry<String, Object>> it = entries.iterator();

            while (it.hasNext()) {
                Map.Entry<String, Object> entry = it.next();
                String newKey = new String(entry.getKey());
                Cell valueCell = (Cell) entry.getValue();
                Object newValue = copyOf(valueCell.getValue(), node);

                copy.put(newKey, MemoryFactory.createCell(newValue));
            }
        } else {
            errorHandler.flag(node, UNINITIALIZED_VALUE, this);
        }

        return copy;
    }

    /*
    Retorna una copia de un arreglo de Pascal
    @param valueCells, las celdas del arreglo
    @param node, el nodo de sentencia
    @return la copia de celdas del arreglo
     */
    private Cell[] copyArray(Cell valueCells[], ICodeNode node) {
        int length;
        Cell copy[];

        if (valueCells != null) {
            length = valueCells.length;
            copy = new Cell[length];

            for (int i = 0; i < length; ++i) {
                Cell valueCell = (Cell) valueCells[i];
                Object newValue = copyOf(valueCell.getValue(), node);
                copy[i] = MemoryFactory.createCell(newValue);
            }
        } else {
            errorHandler.flag(node, UNINITIALIZED_VALUE, this);
            copy = new Cell[1];
        }

        return copy;
    }

    /*
    Revision de rango en ejecucion
    @param node, el nodo root del subarbol de expresion a revisar
    @param type, la especificacion de tipo del objetivo
    @param value, el valor
    @return el valor a usar
     */
    protected Object checkRange(ICodeNode node, TypeSpec type, Object value) {
        if (type.getForm() == SUBRANGE) {
            int minValue = (Integer) type.getAttribute(SUBRANGE_MIN_VALUE);
            int maxValue = (Integer) type.getAttribute(SUBRANGE_MAX_VALUE);

            if (((Integer) value) < minValue) {
                errorHandler.flag(node, VALUE_RANGE, this);
                return minValue;
            } else if (((Integer) value) > maxValue) {
                errorHandler.flag(node, VALUE_RANGE, this);
                return maxValue;
            } else {
                return value;
            }
        } else {
            return value;
        }
    }

    /*
    Envia un mensaje sobre una operacion de asignacion
    @param node, el node del arbol de parseo
    @param variableName, el nombre de la variable objetivo
    @param value, el valor de la expresion
     */
    protected void sendAssignMessage(ICodeNode node, String variableName, Object value) {
        Object lineNumber = getLineNumber(node);

        // Envia un mensaje ASSIGN
        if (lineNumber != null) {
            sendMessage(new Message(ASSIGN, new Object[] { lineNumber, variableName, value }));
        }
    }

    /*
    Envia un mensaje sobre una operacion de busqueda de valor
    @param node, el nodo de arbol de parseo
    @param variableName, el nombre de la variable
    @param value, el valor de la expresion
     */
    protected void sendFetchMessage(ICodeNode node, String variableName, Object value) {
        Object lineNumber = getLineNumber(node);

        // Envia un mensaje FETCH
        sendMessage(new Message(FETCH, new Object[] {lineNumber, variableName, value}));
    }

    /*
    Envia un mensaje sobre una llamada a una funcion o proceso declarado
    @param node, el nodo de arbol de parseo
    @param routineName, el nombre de la rutina
     */
    protected void sendCallMessage(ICodeNode node, String routineName) {
        Object lineNumber = getLineNumber(node);

        // Envia un mensaje CALL
        if(lineNumber != null) {
            sendMessage(new Message(CALL, new Object[] {lineNumber, routineName}));
        }
    }

    /*
    Envia un mensaje sobre un retorno de una funcion o proceso declarado
    @param node, el nodo del arbol de parseo
    @param routineName, el nombre de la rutina
     */
    protected void sendReturnMessage(ICodeNode node, String routineName) {
        Object lineNumber = getLineNumber(node);

        // Envia un mensaje RETURN
        if (lineNumber != null) {
            sendMessage(new Message(RETURN, new Object[] {lineNumber, routineName}));
        }
    }

    /*
    Obtiene el numero de linea fuente de un nodo de arbol de parseo
    @param node, el nodo del arbol de parseo
    @return el numero de linea
     */
    private Object getLineNumber(ICodeNode node) {
        Object lineNumber = null;

        // Sube a los enlaces padre para buscar un numero de linea
        while ((node != null) && ((lineNumber = node.getAttribute(LINE)) == null))  {
            node = node.getParent();
        }

        return lineNumber;
    }
}
