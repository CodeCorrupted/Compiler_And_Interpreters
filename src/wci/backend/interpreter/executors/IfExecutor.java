package wci.backend.interpreter.executors;

import wci.backend.interpreter.Executor;
import wci.intermediate.ICodeNode;

import java.util.List;

public class IfExecutor extends StatementExecutor{
    public IfExecutor(Executor parent) {
        super(parent);
    }

    /*
    Ejecuta una sentencia If
    @param node, el nodo root de la sentencia
    @return null
     */
    public Object execute(ICodeNode node) {
        // Obtiene los hijos del nodo IF
        List<ICodeNode> children = node.getChildren();
        ICodeNode exprNode = children.get(0);
        ICodeNode thenStmtNode = children.get(1);
        ICodeNode elseStmtNode = children.size() > 2 ? children.get(2)  :  null;

        ExpressionExecutor expressionExecutor = new ExpressionExecutor(this);
        StatementExecutor statementExecutor = new StatementExecutor(this);

        // Evalua la expresion para determinar que sentencia ejecutar
        boolean b = (Boolean) expressionExecutor.execute(exprNode);
        if (b) {
            statementExecutor.execute(thenStmtNode);
        } else if (elseStmtNode != null) {
            statementExecutor.execute(elseStmtNode);
        }

        ++executionCount; // cuenta la sentencia IF en si
        return null;
    }
}
