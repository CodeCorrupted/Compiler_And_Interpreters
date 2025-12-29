package wci.backend.interpreter.executors;

import wci.backend.interpreter.Executor;
import wci.intermediate.ICodeNode;

import java.util.ArrayList;

public class CompoundExecutor extends StatementExecutor{
    public CompoundExecutor(Executor parent) {
        super(parent);
    }

    /*
        Ejecuta una sentencia compuesta
        @param node, el nodo root de la sentencia compuesta
        @return null
         */
    public Object execute(ICodeNode node) {
        // Cicla sobre los hijos del nodo COMPOUND y ejecuta cada hijo
        StatementExecutor statementExecutor = new StatementExecutor(this);
        ArrayList<ICodeNode> children = node.getChildren();
        for (ICodeNode child : children) {
            statementExecutor.execute(child);
        }
        return null;
    }
}
