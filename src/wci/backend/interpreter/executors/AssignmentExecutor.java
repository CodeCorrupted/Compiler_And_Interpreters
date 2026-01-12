package wci.backend.interpreter.executors;

import wci.backend.interpreter.Cell;
import wci.backend.interpreter.Executor;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;
import wci.message.Message;

import java.util.ArrayList;

import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.LINE;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.DATA_VALUE;
import static wci.intermediate.typeimpl.TypeKeyImpl.ARRAY_ELEMENT_COUNT;
import static wci.message.MessageType.ASSIGN;

public class AssignmentExecutor extends StatementExecutor{
    public AssignmentExecutor(Executor parent) {
        super(parent);
    }

    /*
    Ejecuta una sentencia de asignacion
    @param node, el nodo root de la sentencia
    @return null
    */
    public Object execute(ICodeNode node) {
        // Los hijos del nodo ASSIGN son la variable objetivo
        // y la expresion
        ArrayList<ICodeNode> children = node.getChildren();
        ICodeNode variableNode = children.get(0);
        ICodeNode expressionNode = children.get(1);
        SymTabEntry variableId = (SymTabEntry) variableNode.getAttribute(ID);

        // Ejecuta la variable objetivo para obtener su referencia y
        // ejecutar la expresion para obtener su valor
        ExpressionExecutor expressionExecutor = new ExpressionExecutor(this);
        Cell targetCell = (Cell) expressionExecutor.executeVariable(variableNode);
        TypeSpec targetType = variableNode.getTypeSpec();
        TypeSpec valueType = expressionNode.getTypeSpec().baseType();
        Object value = expressionExecutor.execute(expressionNode);

        assignValue(node, variableId, targetCell, targetType, value, valueType);
        ++executionCount;

        return null;
    }

    /*
    Asigna un valor a una celda objetivo
    @param node, el nodo del arbol de parseo ancestro de la asignacion
    @param targetId, la entrada de tabla de simbolos del parametro o variable objetivo
    @param targetCell, la celda objetivo
    @param targetType, el tipo del objetivo
    @param value, el valor a asignar
    @param valueTyep, el tipo del valor
     */
    protected void assignValue(ICodeNode node, SymTabEntry targetId, Cell targetCell, TypeSpec targetType, Object value, TypeSpec valueType){
        // Revision de rango
        value = checkRange(node, targetType, value);

        // Establece el valor del objetivo
        // Convierte un valor entero a real, si es necesario
        if ((targetType == Predefined.realType) && (valueType == Predefined.integerType)) {
            targetCell.setValue(new Float(((Integer) value).intValue()));
        }

        // Asignacion de cadena de texto:
        // largo del objetivo < largo del valor: trunca el valor
        // largo del objetivo > largo del valor: rellena con espacios
        else if (targetType.isPascalString()) {
            int targetLength = (Integer) targetType.getAttribute(ARRAY_ELEMENT_COUNT);
            int valueLength = (Integer) valueType.getAttribute(ARRAY_ELEMENT_COUNT);
            String stringValue = (String) value;

            // Truca la cadena de texto de valor
            if (targetLength < valueLength) {
                stringValue = stringValue.substring(0, targetLength);
            }

            // Rellena el valor de cadena de texto con espacios en blanco en el lado derecho
            else if (targetLength > valueLength) {
                StringBuilder buffer = new StringBuilder(stringValue);

                for (int i = valueLength; i < targetLength; ++i) {
                    buffer.append(" ");
                }

                stringValue = buffer.toString();
            }

            targetCell.setValue(copyOf(toPascal(targetType, stringValue), node));
        }

        // Asignacion simple
        else {
            targetCell.setValue(copyOf(toPascal(targetType, value), node));
        }

        sendAssignMessage(node, targetId.getName(), value);
    }

    /*
    Envia un mensaje sobre la operacion de asignacion
    @param node, el nodo ASSIGN
    @param variableName, el nombre de la variable objetivo
    @param value, el valor de la expresion
     */
    private void sendMessage(ICodeNode node, String variableName, Object value) {
        Object lineNumber = node.getAttribute(LINE);

        // Envia un mensaje ASSIGN
        if (lineNumber != null) {
            sendMessage(new Message(ASSIGN, new Object[]{lineNumber, variableName, value}));
        }
    }
}
