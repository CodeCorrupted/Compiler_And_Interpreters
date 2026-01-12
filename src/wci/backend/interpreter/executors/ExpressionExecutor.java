package wci.backend.interpreter.executors;

import wci.backend.BackendFactory;
import wci.backend.interpreter.ActivationRecord;
import wci.backend.interpreter.Cell;
import wci.backend.interpreter.Executor;
import wci.intermediate.*;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;
import wci.intermediate.symtabimpl.Predefined;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;

import static wci.backend.interpreter.RuntimeErrorCode.DIVISION_BY_ZERO;
import static wci.backend.interpreter.RuntimeErrorCode.UNINITIALIZED_VALUE;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.VALUE;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.*;
import static wci.intermediate.symtabimpl.RoutineCodeImpl.DECLARED;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.DATA_VALUE;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_CODE;
import static wci.intermediate.typeimpl.TypeFormImpl.SUBRANGE;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

public class ExpressionExecutor extends StatementExecutor{
    public ExpressionExecutor(Executor parent) {
        super(parent);
    }

    /*
    Ejecuta una expresion
    @param node, el nodo root del codigo intermedio de la sentencia compuesta
    @return el valor calculado de la expresion
     */
    public Object execute(ICodeNode node) {
        ICodeNodeTypeImpl nodeType = (ICodeNodeTypeImpl) node.getType();

        switch (nodeType) {

            case VARIABLE : {
                // Retorna el valor de la variable
                return executeValue(node);
            }

            case INTEGER_CONSTANT: {
                TypeSpec type = node.getTypeSpec();
                Integer value = (Integer) node.getAttribute(VALUE);

                // Si es booleano, retorna verdadero o falso
                // sino, retorna un valor entero
                return type == Predefined.booleanType ? value == 1 : value;
            }

            case REAL_CONSTANT: {
                // Retorna el valor float
                return (Float) node.getAttribute(VALUE);
            }

            case STRING_CONSTANT: {
                // Retorna el valor de cadena de texto
                return (String) node.getAttribute(VALUE);
            }

            case NEGATE: {
                // Obtiene el nodo de expresion hija del nodo NEGATE
                ArrayList<ICodeNode> children = node.getChildren();
                ICodeNode expressionNode = children.get(0);

                // Ejecuta la expresion y retorna el opuesto de su valor
                Object value = execute(expressionNode);
                if (value instanceof Integer) {
                    return - ((Integer) value);
                } else {
                    return - ((Float) value);
                }
            }

            case NOT: {
                // Obtiene el nodo de expresion hijo del nodo NOT
                ArrayList<ICodeNode> children = node.getChildren();
                ICodeNode expressionNode = children.get(0);

                // Ejecuta la expresion y retorna el "not" de su valor
                boolean value = (Boolean) execute(expressionNode);
                return !value;
            }

            case CALL: {
                // Ejecuta una llamada a una funcion
                SymTabEntry functionId = (SymTabEntry) node.getAttribute(ID);
                RoutineCode routineCode = (RoutineCode) functionId.getAttribute(ROUTINE_CODE);
                CallExecutor callExecutor = new CallExecutor(this);
                Object value = callExecutor.execute(node);

                // Si era una funcion declarada, obtiene el valor de la funcion
                // de su nombre
                if (routineCode == DECLARED) {
                    String functionName = functionId.getName();
                    int nestingLevel = functionId.getSymTab().getNestingLevel();
                    ActivationRecord ar = runtimeStack.getTopMost(nestingLevel);
                    Cell functionValueCell = ar.getCell(functionName);
                    value = functionValueCell.getValue();

                    sendFetchMessage(node, functionId.getName(), value);
                }

                // Retorna el valor de la funcion
                return value;
            }

            // Debe ser un operador binario
            default: return executeBinaryOperator(node, nodeType);
        }
    }

    /*
    Retorna el valor de una variable
    @param node ICodeNode
    @return Object
     */
    private Object executeValue(ICodeNode node) {
        SymTabEntry variableId = (SymTabEntry) node.getAttribute(ID);
        String variableName = variableId.getName();
        TypeSpec variableType = variableId.getTypeSpec();

        // Obtiene el valor de la variable
        Cell variableCell = executeVariable(node);
        Object value = variableCell.getValue();

        if (value != null) {
            value = toJava(variableType, value);
        }

        // Error de valor no inicializado: usa un valor por defecto
        else {
            errorHandler.flag(node, UNINITIALIZED_VALUE, this);

            value = BackendFactory.defaultValue(variableType);
            variableCell.setValue(value);
        }

        sendFetchMessage(node, variableName, value);
        return value;
    }

    /*
    Ejecuta una variable y retorna la referencia a su celda
    @param node, el nodo de la variable
    @return la referencia a la celda de la variable
     */
    public Cell executeVariable(ICodeNode node) {
        SymTabEntry variableId = (SymTabEntry) node.getAttribute(ID);
        String variableName = variableId.getName();
        TypeSpec variableType = variableId.getTypeSpec();
        int nestingLevel = variableId.getSymTab().getNestingLevel();

        // Obtiene la referencia de la variable del registro de activacion apropiado
        ActivationRecord ar = runtimeStack.getTopMost(nestingLevel);
        Cell variableCell = ar.getCell(variableName);

        ArrayList<ICodeNode> modifiers = node.getChildren();

        // Referencia a una referencia: usa la referencia original
        if (variableCell.getValue() instanceof Cell) {
            variableCell = (Cell) variableCell.getValue();
        }

        // Ejecuta cualquier subscripts de arreglo o campos de record
        for (ICodeNode modifier : modifiers) {
            ICodeNodeType nodeType = modifier.getType();

            // Subscripts
            if (nodeType == SUBSCRIPTS) {
                ArrayList<ICodeNode> subscripts = modifier.getChildren();

                // Calcula una nueva referencia por cada subscript
                for (ICodeNode subscript : subscripts) {
                    TypeSpec indexType = (TypeSpec) variableType.getAttribute(ARRAY_INDEX_TYPE);
                    int minIndex = indexType.getForm() == SUBRANGE ? (Integer) indexType.getAttribute(SUBRANGE_MIN_VALUE) : 0;

                    int value = (Integer) execute(subscript);
                    value = (Integer) checkRange(node, indexType, value);

                    int index = value - minIndex;
                    variableCell = ((Cell[]) variableCell.getValue())[index];
                    variableType = (TypeSpec) variableType.getAttribute(ARRAY_ELEMENT_TYPE);
                }
            }

            // Campo
            else if (nodeType == FIELD) {
                SymTabEntry fieldId = (SymTabEntry) modifier.getAttribute(ID);
                String fieldName = fieldId.getName();

                // Calcula una nueva referencia para el campo
                HashMap<String, Cell> map = (HashMap<String, Cell>) variableCell.getValue();
                variableCell = map.get(fieldName);
                variableType = fieldId.getTypeSpec();
            }
        }

        return variableCell;
    }

    // Conjunto de tipos de nodos de operadores aritmeticos
    private static final EnumSet<ICodeNodeTypeImpl> ARITH_OPS = EnumSet.of(ADD, SUBSTRACT, MULTIPLY, FLOAT_DIVIDE, INTEGER_DIVIDE);

    /*
    Ejecuta un operador binario
    @param node, el nodo root de la expresion
    @param nodeType, el tipo de nodo
    @return el valor calculado de la expresion
     */
    private Object executeBinaryOperator(ICodeNode node, ICodeNodeTypeImpl nodeType) {
        // Obtiene los dos operandos hijos del nodo operador
        List<ICodeNode> children = node.getChildren();
        ICodeNode operandNode1 = children.get(0);
        ICodeNode operandNode2 = children.get(1);

        // Operandos
        Object operand1 = execute(operandNode1);
        Object operand2 = execute(operandNode2);

        boolean integerMode = false;
        boolean characterMode = false;
        boolean stringMode = false;

        if ((operand1 instanceof Integer) && (operand2 instanceof Integer)) {
            integerMode = true;
        } else if (((operand1 instanceof Character) || ((operand1 instanceof String) && (((String) operand1).length() == 1))) && ((operand2 instanceof Character) || ((operand2 instanceof String) && (((String) operand2).length() == 1)))) {
            characterMode = true;
        } else if ((operand1 instanceof String) && (operand2 instanceof String)) {
            stringMode = true;
        }

        // ======================
        // Operadores aritmeticos
        // ======================

        if (ARITH_OPS.contains(nodeType)) {
            if (integerMode) {
                int value1 = (Integer) operand1;
                int value2 = (Integer) operand2;

                // Operaciones de enteros
                switch (nodeType) {
                    case ADD: return value1 + value2;
                    case SUBSTRACT: return value1 - value2;
                    case MULTIPLY: return value1 * value2;

                    case FLOAT_DIVIDE: {
                        // Revisa si es division por cero
                        if (value2 != 0) {
                            return ((float) value1 / (float) value2);
                        } else {
                            errorHandler.flag(node, DIVISION_BY_ZERO, this);
                            return 0;
                        }
                    }

                    case INTEGER_DIVIDE: {
                        // Revisa si es division por cero
                        if (value2 != 0) {
                            return value1 / value2;
                        } else {
                            errorHandler.flag(node, DIVISION_BY_ZERO, this);
                            return 0;
                        }
                    }

                    case MOD: {
                        // Revisa si es division por cero
                        if (value2 != 0) {
                            return value1 % value2;
                        } else {
                            errorHandler.flag(node, DIVISION_BY_ZERO, this);
                            return 0;
                        }
                    }
                }
            } else {
                float value1 = operand1 instanceof Integer ? (Integer)operand1 : (Float) operand1;
                float value2 = operand2 instanceof Integer ? (Integer) operand2 : (Float) operand2;

                // Operaciones float
                switch (nodeType) {
                    case ADD: return value1 + value2;
                    case SUBSTRACT: return value1 - value2;
                    case MULTIPLY: return value1 * value2;

                    case FLOAT_DIVIDE: {
                        // Revisa si es una division por cero
                        if (value2 != 0.0f) {
                            return value1 / value2;
                        } else {
                            errorHandler.flag(node, DIVISION_BY_ZERO, this);
                            return 0.0f;
                        }
                    }
                }
            }
        }

        // ========
        // AND o OR
        // ========

        else if ((nodeType == AND) || (nodeType == OR)) {
            boolean value1 = (Boolean) operand1;
            boolean value2 = (Boolean) operand2;

            switch (nodeType) {
                case AND : return value1 && value2;
                case OR: return value1 || value2;
            }
        }

        // =======================
        // Operadores relacionales
        // =======================
        else if (integerMode) {
            int value1 = (Integer) operand1;
            int value2 = (Integer) operand2;

            // operandos enteros
            switch (nodeType) {
                case EQ: return value1 == value2;
                case NE: return value1 != value2;
                case LT: return value1 < value2;
                case LE: return value1 <= value2;
                case GE: return value1 >= value2;
                case GT: return value1 > value2;
            }
        } else if (characterMode) {
            int value1 = operand1 instanceof Character ? (Character) operand1 : ((String) operand1).charAt(0);
            int value2 = operand2 instanceof Character ? (Character) operand2 : ((String) operand2).charAt(0);

            // Operandos de caracter
            switch (nodeType) {
                case EQ: return value1 == value2;
                case NE: return value1 != value2;
                case LT: return value1 < value2;
                case LE: return value1 <= value2;
                case GE: return value1 >= value2;
                case GT: return value1 > value2;
            }
        } else if (stringMode) {
            String value1 = (String) operand1;
            String value2 = (String) operand2;

            // Operandos de cadena de texto
            int comp = value1.compareTo(value2);
            switch (nodeType) {
                case EQ: return comp == 0;
                case NE: return comp != 0;
                case LT: return comp < 0;
                case LE: return comp <= 0;
                case GT: return comp > 0;
                case GE: return comp >= 0;
            }
        } else {
            float value1 = operand1 instanceof Integer ? (Integer) operand1 : (Float) operand1;
            float value2 = operand2 instanceof Integer ? (Integer) operand2 : (Float) operand2;

            // operandos float
            switch (nodeType) {
                case EQ: return value1 == value2;
                case NE: return value1 != value2;
                case LT: return value1 < value2;
                case LE: return value1 <= value2;
                case GE: return value1 >= value2;
                case GT: return value1 > value2;
            }
        }
        return 0; // no deberia llegar nunca aqui
    }
}
