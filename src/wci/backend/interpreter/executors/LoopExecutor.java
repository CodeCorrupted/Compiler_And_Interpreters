package wci.backend.interpreter.executors;

import wci.backend.interpreter.Executor;
import wci.intermediate.ICodeNode;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;

import java.util.List;

import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.TEST;

public class LoopExecutor extends StatementExecutor{
    public LoopExecutor(Executor parent) {
        super(parent);
    }

    /*
    Ejecuta una sentencia de ciclo
    @param node, el nodo root de la sentencia
    @return null
     */
    public Object execute(ICodeNode node) {
        boolean exitLoop = false;
        ICodeNode exprNode = null;
        List<ICodeNode> loopChildren = node.getChildren();

        ExpressionExecutor expressionExecutor = new ExpressionExecutor(this);
        StatementExecutor statementExecutor = new StatementExecutor(this);

        // Cicla hasta que el valo de la expresion TEST es verdadera
        while (!exitLoop) {
            ++executionCount; // cuenta la sentencia de ciclo en si

            // Ejecuta los hijos del nodo LOOP
            for (ICodeNode child : loopChildren) {
                ICodeNodeTypeImpl childType = (ICodeNodeTypeImpl) child.getType();

                // Nodo TEST?
                if (childType == TEST) {
                    if (exprNode == null) {
                        exprNode = child.getChildren().get(0);
                    }
                    exitLoop = (Boolean) expressionExecutor.execute(exprNode);
                } else { // Nodo de sentencia
                    statementExecutor.execute(child);
                }

                // Sale si el valor de la expresion TEST es verdadera
                if (exitLoop) {
                    break;
                }
            }
        }

        return null;
    }
}
