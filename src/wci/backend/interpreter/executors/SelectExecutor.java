package wci.backend.interpreter.executors;

import wci.backend.interpreter.Executor;
import wci.intermediate.ICodeNode;

import java.util.ArrayList;
import java.util.HashMap;

import static wci.intermediate.icodeimpl.ICodeKeyImpl.VALUE;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.STRING_CONSTANT;

public class SelectExecutor extends StatementExecutor{
    public SelectExecutor(Executor parent) {
        super(parent);
    }

    // Cache de la tabla de salto: la key de entrada es un nodo SELECT,
    //                             el valor de entrada es la tabla de salto
    // Tabla de salto: la key de entrada es un valor de seleccion,
    //                 el valor de entrada es la sentencia de la rama
    private static HashMap<ICodeNode, HashMap<Object, ICodeNode>> jumpCache = new HashMap<ICodeNode, HashMap<Object, ICodeNode>>();

    /*
    Ejecuta la sentencia SELECT
    @param node, el nodo root de la sentencia
    @return null
     */
    public Object execute(ICodeNode node) {
        // Ya hay una entrada para este nodo SELECT en la
        // cache de tabla de salto? Si no, crea una entrada de tabla de salto
        HashMap<Object,ICodeNode> jumpTable = jumpCache.get(node);
        if (jumpTable == null) {
            jumpTable = createJumpTable(node);
            jumpCache.put(node, jumpTable);
        }

        // Obtiene los hijos del nodo SELECT
        ArrayList<ICodeNode> selectChildren = node.getChildren();
        ICodeNode exprNode = selectChildren.get(0);

        // Evalua la expresion SELECT
        ExpressionExecutor expressionExecutor = new ExpressionExecutor(this);
        Object selectValue = expressionExecutor.execute(exprNode);

        // Si hay una seleccion, ejecuta la sentencia de la SELECT_BRANCH
        ICodeNode statementNode = jumpTable.get(selectValue);
        if (statementNode != null) {
            StatementExecutor statementExecutor = new StatementExecutor(this);
            statementExecutor.execute(statementNode);
        }

        ++executionCount; // cuenta la sentencia SELECT en si
        return null;
    }

    /*
    Crea una tabla de salto para un nodo SELECT
    @param node, el nodo SELECT
    @return la tabla de salto
     */
    private HashMap<Object, ICodeNode> createJumpTable(ICodeNode node) {
        HashMap<Object, ICodeNode> jumpTable = new HashMap<Object, ICodeNode>();

        // Cicla sobre los hijos que estan en los nodos SELECT_BRANCH
        ArrayList<ICodeNode> selectChildren = node.getChildren();
        for (int i = 1; i < selectChildren.size(); ++i) {
            ICodeNode branchNode = selectChildren.get(i);
            ICodeNode constantsNode = branchNode.getChildren().get(0);
            ICodeNode statementNode = branchNode.getChildren().get(1);

            // Cicla sobre las constantes hijas de los CONSTANT_NODE de la rama
            ArrayList<ICodeNode> constantsList = constantsNode.getChildren();
            for (ICodeNode constantNode: constantsList) {
                // Crea una entrada de la tabla de salto
                // convierte la constante de una cadena de un solo caracter a un caracter
                Object value = constantNode.getAttribute(VALUE);
                if (constantNode.getType() == STRING_CONSTANT) {
                    value = ((String) value).charAt(0);
                }
                jumpTable.put(value, statementNode);
            }
        }

        return jumpTable;
    }
}
