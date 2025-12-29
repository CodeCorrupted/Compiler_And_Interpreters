package wci.backend.interpreter.executors;

import wci.backend.interpreter.Executor;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;
import wci.message.Message;

import java.util.ArrayList;

import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.LINE;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.DATA_VALUE;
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

        // Ejecuta la expresion y obtiene su valor
        ExpressionExecutor expressionExecutor = new ExpressionExecutor(this);
        Object value = expressionExecutor.execute(expressionNode);

        // Establece el valor como un atributo de la entrada de la tabla de simbolos de la variable
        SymTabEntry variableId = (SymTabEntry) variableNode.getAttribute(ID);
        variableId.setAttribute(DATA_VALUE, value);

        sendMessage(node, variableId.getName(), value);

        ++executionCount;
        return null;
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
