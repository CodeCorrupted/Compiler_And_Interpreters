package wci.backend.interpreter.executors;

import wci.backend.interpreter.ActivationRecord;
import wci.backend.interpreter.Cell;
import wci.backend.interpreter.Executor;
import wci.backend.interpreter.memoryimpl.MemoryFactory;
import wci.intermediate.*;

import java.util.ArrayList;

import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.symtabimpl.DefinitionImpl.VALUE_PARM;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_ICODE;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_PARMS;

public class CallDeclaredExecutor extends CallExecutor{
    public CallDeclaredExecutor(Executor parent) {
        super(parent);
    }

    /*
    Ejecuta una llamada a un proceso o funcion declarado
    @param node, el nodo CALL
    @return null
     */

    @Override
    public Object execute(ICodeNode node) {
        SymTabEntry routineId = (SymTabEntry) node.getAttribute(ID);
        ActivationRecord newAr = MemoryFactory.createActivationRecord(routineId);

        // Ejecuta cualquier parametro actual e inicializa los
        // parametros formales en el nuevo registro de activacion
        if (node.getChildren().size() > 0) {
            ICodeNode parmsNode = node.getChildren().get(0);
            ArrayList<ICodeNode> actualNodes = parmsNode.getChildren();
            ArrayList<SymTabEntry> formalIds = (ArrayList<SymTabEntry>) routineId.getAttribute(ROUTINE_PARMS);
            executeActualParms(actualNodes, formalIds, newAr);
        }

        // Empuja el nuevo registro de activacion
        runtimeStack.push(newAr);

        sendCallMessage(node, routineId.getName());

        // Obtiene el nodo root del codigo intermedio de la rutina
        ICode iCode = (ICode) routineId.getAttribute(ROUTINE_ICODE);
        ICodeNode rootNode = iCode.getRoot();

        // Ejecuta la rutina
        StatementExecutor statementExecutor = new StatementExecutor(this);
        Object value = statementExecutor.execute(rootNode);

        // Saca el registro de activacion
        runtimeStack.pop();

        sendReturnMessage(node, routineId.getName());
        return value;
    }

    /*
    Ejecuta los parametros actuales de una llamada
    @param actualNodes, la lista de nodos de los parametros actuales
    @param formalIds, la lista de entradas de tabla de simbolos de los parametros formales
    @param newAr, el nuevo registro de activacion
     */
    private void executeActualParms(ArrayList<ICodeNode> actualNodes, ArrayList<SymTabEntry> formalIds, ActivationRecord newAr) {
        ExpressionExecutor expressionExecutor = new ExpressionExecutor(this);
        AssignmentExecutor assignmentExecutor = new AssignmentExecutor(this);

        for (int i = 0; i < formalIds.size(); ++i) {
            SymTabEntry formalId = formalIds.get(i);
            Definition formalDefn = formalId.getDefinition();
            Cell formalCell = newAr.getCell(formalId.getName());
            ICodeNode actualNode = actualNodes.get(i);

            // Parametro de valor
            if (formalDefn == VALUE_PARM) {
                TypeSpec formalType = formalId.getTypeSpec();
                TypeSpec valueType = actualNode.getTypeSpec().baseType();
                Object value = expressionExecutor.execute(actualNode);

                assignmentExecutor.assignValue(actualNode, formalId, formalCell, formalType, value, valueType);
            }

            // Parametro VAR
            else {
                Cell actualCell = (Cell) expressionExecutor.executeVariable(actualNode);
                formalCell.setValue(actualCell);
            }
        }
    }
}
