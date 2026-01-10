package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.intermediate.*;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.symtabimpl.RoutineCodeImpl;

import static wci.frontend.pascal.PascalErrorCode.INVALID_TYPE;
import static wci.frontend.pascal.PascalErrorCode.WRONG_NUMBER_OF_PARMS;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.CALL;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_CODE;
import static wci.intermediate.typeimpl.TypeFormImpl.ENUMERATION;

public class CallStandardParser extends CallParser{
    public CallStandardParser(PascalParserTD parent) {
        super(parent);
    }

    /*
    Parsea una llamada a una funcion o proceso estandar
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    @Override
    public ICodeNode parse(Token token) throws Exception {
        ICodeNode callNode = ICodeFactory.createICodeNode(CALL);
        SymTabEntry pfId = symTabStack.lookup(token.getText().toLowerCase());
        RoutineCode routineCode = (RoutineCode) pfId.getAttribute(ROUTINE_CODE);
        callNode.setAttribute(ID, pfId);

        token = nextToken(); // consume el identificador de proceso o funcion

        switch ((RoutineCodeImpl) routineCode) {
            case READ:
            case READLN: return parseReadReadln(token, callNode, pfId);

            case WRITE:
            case WRITELN: return parseWriteWriteln(token, callNode, pfId);

            case EOF:
            case EOLN: return parseEofEoln(token, callNode, pfId);

            case ABS:
            case SQR: return parseAbsSqr(token, callNode, pfId);

            case ARCTAN:
            case COS:
            case EXP:
            case LN:
            case SIN:
            case SQRT: return parseArctanCosExpLnSinSqrt(token, callNode, pfId);

            case PRED:
            case SUCC: return parsePredSucc(token, callNode, pfId);

            case CHR: return parseChr(token, callNode, pfId);
            case ODD: return parseOdd(token, callNode, pfId);
            case ORD: return parseOrd(token, callNode, pfId);

            case ROUND:
            case TRUNC: return parseRoundTrunc(token, callNode, pfId);

            default: return null; // nunca deberia llegar aqui
        }
    }

    /*
    Parsea una llamada a read o readln
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseReadReadln(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, true, false);
        callNode.addChild(parmsNode);

        // Read debe tener parametros
        if ((pfId == Predefined.readId) && (callNode.getChildren().size() == 0)) {
            errorHandler.flag(token, WRONG_NUMBER_OF_PARMS, this);
        }

        return callNode;
    }

    /*
    Parsea una llamada a write o writeln
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseWriteWriteln(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, true);
        callNode.addChild(parmsNode);

        // Write debe tener parametros
        if ((pfId == Predefined.writeId) && (callNode.getChildren().size() == 0)) {
            errorHandler.flag(token, WRONG_NUMBER_OF_PARMS, this);
        }

        return callNode;
    }

    /*
    Parsea una llamada a eof o eoln
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseEofEoln(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // No deberia haber parametros
        if (checkParmCount(token, parmsNode, 0)) {
            callNode.setTypeSpec(Predefined.booleanType);
        }

        return callNode;
    }

    /*
    Parsea una llamada a abs o sqr
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseAbsSqr(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // Deberia haber un parametro entero o real
        // El tipo de retorno de la funcion es el tipo del parametro
        if (checkParmCount(token, parmsNode, 1)) {
            TypeSpec argType = parmsNode.getChildren().get(0).getTypeSpec().baseType();

            if ((argType == Predefined.integerType) || (argType == Predefined.realType)) {
                callNode.setTypeSpec(argType);
            } else {
                errorHandler.flag(token, INVALID_TYPE, this);
            }
        }

        return callNode;
    }

    /*
    Parsea una llamada a arctan, cos, exp, ln, sin o sqrt
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseArctanCosExpLnSinSqrt(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // Deberia haber un parametro real o entero
        // El tipo de retorno de la funcion es real
        if (checkParmCount(token, parmsNode, 1)) {
            TypeSpec argType = parmsNode.getChildren().get(0).getTypeSpec().baseType();

            if ((argType == Predefined.integerType) || (argType == Predefined.realType)) {
                callNode.setTypeSpec(Predefined.realType);
            } else {
                errorHandler.flag(token, INVALID_TYPE, this);
            }
        }

        return callNode;
    }

    /*
    Parsea una llamada a pred o succ
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parsePredSucc(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // Deberia haber un parametro de enumeracion o entero
        // El tipo de retorno de la funcion es del tipo del parametro
        if (checkParmCount(token, parmsNode, 1)) {
            TypeSpec argType = parmsNode.getChildren().get(0).getTypeSpec().baseType();

            if ((argType == Predefined.integerType)  || (argType.getForm() == ENUMERATION)) {
                callNode.setTypeSpec(argType);
            } else {
                errorHandler.flag(token, INVALID_TYPE, this);
            }
        }

        return callNode;
    }

    /*
    Parsea una llamada a chr
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseChr(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // Deberia haber un parametro entero
        // El tipo de retorno de la funcion es caracter
        if (checkParmCount(token, parmsNode, 1)) {
            TypeSpec argType = parmsNode.getChildren().get(0).getTypeSpec().baseType();

            if (argType == Predefined.integerType) {
                callNode.setTypeSpec(Predefined.charType);
            } else {
                errorHandler.flag(token, INVALID_TYPE, this);
            }
        }

        return callNode;
    }

    /*
    Parsea una llamada a odd
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseOdd(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // Deberia haber un parametro entero
        // El tipo de retorno de la funcion es booleano
        if (checkParmCount(token, parmsNode, 1)) {
            TypeSpec argType = parmsNode.getChildren().get(0).getTypeSpec().baseType();

            if (argType == Predefined.integerType) {
                callNode.setTypeSpec(Predefined.booleanType);
            } else {
                errorHandler.flag(token, INVALID_TYPE, this);
            }
        }

        return callNode;
    }

    /*
    Parsea una llamada a ord
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseOrd(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // Deberia haber un parametro caracter o enumeracion
        // El tipo de retorno de la funcion es entero
        if (checkParmCount(token, parmsNode, 1)) {
            TypeSpec argType = parmsNode.getChildren().get(0).getTypeSpec().baseType();

            if ((argType == Predefined.charType) || (argType.getForm() == ENUMERATION)) {
                callNode.setTypeSpec(Predefined.integerType);
            } else {
                errorHandler.flag(token, INVALID_TYPE, this);
            }
        }

        return callNode;
    }

    /*
    Parsea una llamada a round o trunc
    @param token, el token actual
    @param callNode, el nodo CALL
    @param pfId, la entrada de tabla de simbolos del nombre de rutina estandar
    @return ICodeNode, el nodo CALL
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseRoundTrunc(Token token, ICodeNode callNode, SymTabEntry pfId) throws Exception {
        // Parsea cualquier parametro actual
        ICodeNode parmsNode = parseActualParameters(token, pfId, false, false, false);
        callNode.addChild(parmsNode);

        // Deberia haber un parametro real
        // El tipo de retorno de la funcion es entero
        if (checkParmCount(token, parmsNode, 1)) {
            TypeSpec argType = parmsNode.getChildren().get(0).getTypeSpec().baseType();

            if (argType == Predefined.realType) {
                callNode.setTypeSpec(Predefined.integerType);
            } else {
                errorHandler.flag(token, INVALID_TYPE, this);
            }
        }

        return callNode;
    }

    /*
    Revisa el numero de parametros actuales
    @param token, el token actual
    @param parmsNode, el nodo de parametros
    @param count, el numero correcto de parametros
    @return verdadero si el numero de parametros es correcto
     */
    private boolean checkParmCount(Token token, ICodeNode parmsNode, int count) {
        if (((parmsNode == null) && (count == 0)) || (parmsNode.getChildren().size() == count)) {
            return true;
        } else {
            errorHandler.flag(token, WRONG_NUMBER_OF_PARMS, this);
            return false;
        }
    }
}
