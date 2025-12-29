package wci.backend.interpreter.executors;

import wci.backend.interpreter.Executor;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static wci.backend.interpreter.RuntimeErrorCode.DIVISION_BY_ZERO;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.VALUE;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.*;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.DATA_VALUE;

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
                // Obtiene la entrada de la tabla de simbolos de la variable y retorna su valor
                SymTabEntry entry = (SymTabEntry) node.getAttribute(ID);
                return entry.getAttribute(DATA_VALUE);
            }

            case INTEGER_CONSTANT: {
                // Retorna el valor entero
                return (Integer) node.getAttribute(VALUE);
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

            // Debe ser un operador binario
            default: return executeBinaryOperator(node, nodeType);
        }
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

        boolean integerMode = (operand1 instanceof Integer) && (operand2 instanceof Integer);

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
