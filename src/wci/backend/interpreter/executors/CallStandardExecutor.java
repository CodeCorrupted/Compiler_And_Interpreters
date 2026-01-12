package wci.backend.interpreter.executors;

import wci.backend.interpreter.Cell;
import wci.backend.interpreter.Executor;
import wci.frontend.Source;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.intermediate.ICodeNode;
import wci.intermediate.RoutineCode;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.symtabimpl.RoutineCodeImpl;

import java.util.ArrayList;

import static wci.backend.interpreter.RuntimeErrorCode.INVALID_INPUT;
import static wci.backend.interpreter.RuntimeErrorCode.INVALID_STANDARD_FUNCTION_ARGUMENT;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.VALUE;
import static wci.intermediate.symtabimpl.RoutineCodeImpl.*;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_CODE;

public class CallStandardExecutor extends CallExecutor{
    private ExpressionExecutor expressionExecutor;

    public CallStandardExecutor(Executor parent) {
        super(parent);
    }

    /*
    Ejecuta una llamada a un proceso o funcion estandar
    @param node, el nodo CALL
    @return el valor de la funcion, o null para la llamada a un proceso
     */

    @Override
    public Object execute(ICodeNode node) {
        SymTabEntry routineId = (SymTabEntry) node.getAttribute(ID);
        RoutineCode routineCode = (RoutineCode) routineId.getAttribute(ROUTINE_CODE);
        TypeSpec type = node.getTypeSpec();
        expressionExecutor = new ExpressionExecutor(this);
        ICodeNode actualNode = null;

        // Obtiene los parametros actuales de la llamada
        if (node.getChildren().size() > 0) {
            ICodeNode parmsNode = node.getChildren().get(0);
            actualNode = parmsNode.getChildren().get(0);
        }

        switch ((RoutineCodeImpl) routineCode) {
            case READ:
            case READLN: return executeReadReadln(node, routineCode);

            case WRITE:
            case WRITELN: return executeWriteWriteln(node, routineCode);

            case EOF:
            case EOLN: return executeEofEoln(node, routineCode);

            case ABS:
            case SQR: return executeAbsSqr(node, routineCode, actualNode);

            case ARCTAN:
            case COS:
            case EXP:
            case LN:
            case SIN:
            case SQRT: return executeArctanCosExpLnSinSqrt(node, routineCode, actualNode);

            case PRED:
            case SUCC: return executePredSucc(node, routineCode, actualNode, type);

            case CHR: return executeChr(node, routineCode, actualNode);
            case ODD: return executeOdd(node, routineCode, actualNode);
            case ORD: return executeOrd(node, routineCode, actualNode);

            case ROUND:
            case TRUNC: return executeRoundTrunc(node, routineCode, actualNode);

            default: return null; // nunca deberia llegar aqui
        }
    }

    /*
    Ejecuta una llamada a read o readln
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @return null
     */
    private Object executeReadReadln(ICodeNode callNode, RoutineCode routineCode) {
        ICodeNode parmsNode = callNode.getChildren().size() > 0 ? callNode.getChildren().get(0) : null;

        if (parmsNode != null) {
            ArrayList<ICodeNode> actuals = parmsNode.getChildren();

            // Cicla para procesar cada parametro actual
            for (ICodeNode actualNode : actuals) {
                TypeSpec type = actualNode.getTypeSpec();
                TypeSpec baseType = type.baseType();
                Cell variableCell = (Cell) expressionExecutor.executeVariable(actualNode);
                Object value;

                // Lee un valor del tipo apropiado de la entrada entándar
                try {
                    if (baseType == Predefined.integerType) {
                        Token token = standardIn.nextToken();
                        value = (Integer) parseNumber(token, baseType);
                    } else if (baseType == Predefined.realType) {
                        Token token = standardIn.nextToken();
                        value = (Float) parseNumber(token, baseType);
                    } else if (baseType == Predefined.booleanType) {
                        Token token = standardIn.nextToken();
                        value = parseBoolean(token);
                    } else if (baseType == Predefined.charType) {
                        char ch = standardIn.nextChar();
                        if ((ch == Source.EOL) || (ch == Source.EOF)) {
                            ch = ' ';
                        }
                        value = ch;
                    } else {
                        throw new Exception();
                    }
                } catch (Exception ex) {
                    errorHandler.flag(callNode, INVALID_INPUT, CallStandardExecutor.this);

                    if (type == Predefined.realType) {
                        value = 0.0f;
                    } else if (type == Predefined.charType) {
                        value = ' ';
                    } else if (type == Predefined.booleanType) {
                        value = false;
                    } else {
                        value = 0;
                    }
                }

                // Revisa el rango y establece el valor
                value = checkRange(callNode, type, value);
                variableCell.setValue(value);

                SymTabEntry actualId = (SymTabEntry) actualNode.getAttribute(ID);
                sendAssignMessage(callNode, actualId.getName(), value);
            }
        }

        // Salta el resto de las lineas de entrada de readln
        if (routineCode == READLN) {
            try {
                standardIn.skipToNextLine();
            } catch (Exception ex) {
                errorHandler.flag(callNode, INVALID_INPUT, CallStandardExecutor.this);
            }
        }

        return null;
    }

    /*
    Parsea un valor entero o real de la entrada estandar
    @param token, el token de entrada actual
    @param type, el tipo del valor de entrada
    @return el valor entero o real
    @throws Exception, si ocurrio un error
     */
    private Number parseNumber(Token token, TypeSpec type) throws Exception{
        TokenType tokenType = token.getType();
        TokenType sign = null;

        // Signo?
        if ((tokenType == PLUS) || (tokenType == MINUS)) {
            sign = tokenType;
            token = standardIn.nextToken();
            tokenType = token.getType();
        }

        // Valor entero
        if (tokenType == INTEGER) {
            Number value = sign == MINUS ? -((Integer) token.getValue()) : (Integer) token.getValue();
            return  type == Predefined.integerType ? value : new Float(((Integer) value).intValue());
        }
        
        // Valor real
        else if (tokenType == REAL) {
            Number value = sign == MINUS ? -((Float) token.getValue()) : (Float) token.getValue();
            return type == Predefined.realType ? value : new Integer(((Float) value).intValue());
        }

        // Entrada erronea
        else {
            throw new Exception();
        }
    }

    /*
    Parsea un valor booleano de la entrada estandar
    @param token, el token actual de entrada
    @param type, el tipo del valor de entrada
    @return el valor booleano
    @throws Exception si ocurrio un error
     */
    private Boolean parseBoolean(Token token) throws Exception {
        if (token.getType() == IDENTIFIER) {
            String text = token.getText();

            if (text.equalsIgnoreCase("true")) {
                return new Boolean(true);
            } else if (text.equalsIgnoreCase("false")) {
                return new Boolean(false);
            } else {
                throw new Exception();
            }
        } else {
            throw new Exception();
        }
    }

    /*
    Ejecuta una llamada a write o writeln
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @return null
     */
    private Object executeWriteWriteln(ICodeNode callNode, RoutineCode routineCode) {
        ICodeNode parmsNode = callNode.getChildren().size() > 0 ? callNode.getChildren().get(0) : null;

        if (parmsNode != null) {
            ArrayList<ICodeNode> actuals = parmsNode.getChildren();

            // Cicla para procesar cada nodo de parametro actual WRITE_PARM
            for (ICodeNode writeParmNode : actuals) {
                ArrayList<ICodeNode> children = writeParmNode.getChildren();
                ICodeNode exprNode = children.get(0);
                TypeSpec dataType = exprNode.getTypeSpec().baseType();
                String typeCode = dataType.isPascalString() ? "s"
                                : dataType == Predefined.integerType ? "d"
                                : dataType == Predefined.realType ? "f"
                                : dataType == Predefined.booleanType ? "s"
                                : dataType == Predefined.charType ? "c"
                                : "s";
                Object value = expressionExecutor.execute(exprNode);

                if ((dataType == Predefined.charType) && (value instanceof String)) {
                    value = ((String) value).charAt(0);
                }

                // Cadena de texto en formato de Java
                StringBuilder format = new StringBuilder("%");

                // Procesa cualquier campo con valores width y precision
                if (children.size() > 1) {
                    int w = (Integer) children.get(1).getAttribute(VALUE);
                    format.append(w == 0 ? 1 : w);
                }
                if (children.size() > 2) {
                    int p = (Integer) children.get(2).getAttribute(VALUE);
                    format.append(".");
                    format.append(p == 0 ? 1 : p);
                }

                format.append(typeCode);

                // Escribe el valor formateado en la salida estandar
                standardOut.printf(format.toString(), value);
                standardOut.flush();
            }
        }

        // Linea extra para writeln
        if (routineCode == WRITELN) {
            standardOut.println();
            standardOut.flush();
        }

        return null;
    }

    /*
    Ejecuta una llamada a eof o eoln
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @return verdadero o falso
     */
    private Boolean executeEofEoln(ICodeNode callNode, RoutineCode routineCode) {
        try {
            if (routineCode == EOF) {
                return standardIn.atEof();
            } else {
                return standardIn.atEol();
            }
        } catch (Exception ex) {
            errorHandler.flag(callNode, INVALID_INPUT, CallStandardExecutor.this);
            return true;
        }
    }

    /*
    Ejecuta una llamada a abs o sqr
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @param actualNode, el nodo del parametro actual
    @return el valor de la funcion
     */
    private Number executeAbsSqr(ICodeNode callNode, RoutineCode routineCode, ICodeNode actualNode) {
        Object argValue = expressionExecutor.execute(actualNode);

        if (argValue instanceof Integer) {
            int value = (Integer) argValue;
            return  routineCode == ABS ? Math.abs(value) : value*value;
        } else {
            float value = (Float) argValue;
            return routineCode == ABS ? Math.abs(value) : value*value;
        }
    }

    /*
    Ejecuta una llamada a arctan, cos, exp, ln, sin o sqrt
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @param actualNode, el nodo del parametro actual
    @return el valor de la funcion
     */
    private Float executeArctanCosExpLnSinSqrt(ICodeNode callNode, RoutineCode routineCode, ICodeNode actualNode) {
        Object argValue = expressionExecutor.execute(actualNode);
        Float value = argValue instanceof Integer ? (Integer) argValue : (Float) argValue;

        switch ((RoutineCodeImpl) routineCode) {
            case ARCTAN: return (float) Math.atan(value);
            case COS: return (float) Math.cos(value);
            case EXP: return (float) Math.exp(value);
            case SIN: return (float) Math.sin(value);

            case LN: {
                if (value > 0.0f) {
                    return (float) Math.log(value);
                } else {
                    errorHandler.flag(callNode, INVALID_STANDARD_FUNCTION_ARGUMENT, CallStandardExecutor.this);
                    return 0.0f;
                }
            }

            case SQRT: {
                if (value >= 0.0f) {
                    return (float) Math.sqrt(value);
                } else {
                    errorHandler.flag(callNode, INVALID_STANDARD_FUNCTION_ARGUMENT, CallStandardExecutor.this);
                    return 0.0f;
                }
            }

            default: return 0.0f; // nunca deberia llegar aqui
        }
    }

    /*
    Ejecuta una llamada a pred o succ
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @param actualNode, el nodo del parametro actual
    @param type, el tipo del valor
    @return el valor de la funcion
     */
    private Integer executePredSucc(ICodeNode callNode, RoutineCode routineCode, ICodeNode actualNode, TypeSpec type) {
        int value = (Integer) expressionExecutor.execute(actualNode);
        int newValue = routineCode == PRED ? --value : ++value;

        newValue = (Integer) checkRange(callNode, type, newValue);
        return newValue;
    }

    /*
    Ejecuta una llamada a chr
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @param actualNode, el nodo del parametro actual
    @return el valor de la funcion
     */
    private Character executeChr(ICodeNode callNode, RoutineCode routineCode, ICodeNode actualNode) {
        int value = (Integer) expressionExecutor.execute(actualNode);
        char ch = (char) value;
        return ch;
    }

    /*
    Ejecuta una llamada a odd
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @param actualNode, el nodo del parametro actual
    @return verdadero o falso
     */
    private Boolean executeOdd(ICodeNode callNode, RoutineCode routineCode, ICodeNode actualNode) {
        int value = (Integer) expressionExecutor.execute(actualNode);
        return (value & 1) == 1;
    }

    /*
    Ejecuta una llamada a ord
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @param actualNode, el nodo del parametro actual
    @return el valor de la funcion
     */
    private Integer executeOrd(ICodeNode callNode, RoutineCode routineCode, ICodeNode actualNode) {
        Object value = expressionExecutor.execute(actualNode);

        if (value instanceof Character) {
            char ch = ((Character) value).charValue();
            return (int) ch;
        } else if (value instanceof String) {
            char ch = ((String) value).charAt(0);
            return (int) ch;
        } else {
            return (Integer) value;
        }
    }

    /*
    Ejecuta una llamada a round o trunc
    @param callNode, el nodo CALL
    @param routineCode, el codigo de la rutina
    @param actualNode, el nodo del parametro actual
    @return el valor de la funcion
     */
    private Integer executeRoundTrunc(ICodeNode callNode, RoutineCode routineCode, ICodeNode actualNode) {
        float value = (Float) expressionExecutor.execute(actualNode);

        if (routineCode == ROUND) {
            return value >= 0.0f ? (int) (value + 0.5f) : (int) (value - 0.5f);
        } else {
            return (int) value;
        }
    }
}
