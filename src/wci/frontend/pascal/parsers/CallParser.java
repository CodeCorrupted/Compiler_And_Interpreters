package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.*;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeChecker;

import java.util.ArrayList;
import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.VAR_PARM;
import static wci.intermediate.symtabimpl.RoutineCodeImpl.DECLARED;
import static wci.intermediate.symtabimpl.RoutineCodeImpl.FORWARD;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_CODE;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_PARMS;
import static wci.intermediate.typeimpl.TypeFormImpl.SCALAR;
import static wci.intermediate.typeimpl.TypeFormImpl.SUBRANGE;

public class CallParser extends StatementParser {
    public CallParser(PascalParserTD parent) {
        super(parent);
    }

    /*
    Parsea una llamada a un proceso o funcion declarado
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception si ocurrio un error
     */

    @Override
    public ICodeNode parse(Token token) throws Exception {
        SymTabEntry pfId = symTabStack.lookup(token.getText().toLowerCase());
        RoutineCode routineCode = (RoutineCode) pfId.getAttribute(ROUTINE_CODE);
        StatementParser callParser = (routineCode == DECLARED) || (routineCode == FORWARD) ? new CallDeclaredParser(this) : new CallStandardParser(this);

        return callParser.parse(token);
    }

    // Conjunto de sincronziacion para ,
    private static final EnumSet<PascalTokenType> COMMA_SET = ExpressionParser.EXPR_START_SET.clone();
    static {
        COMMA_SET.add(COMMA);
        COMMA_SET.add(RIGHT_PAREN);
    }

    /*
    Parsea los parametros actuales de una llamada a un proceso o funcion
    @param token, el token actual
    @param pfId, la entrada de tabla de simbolos del nombre de funcion o proceso
    @param isDeclared, verdadero si se parsea parametros de una rutina declarada
    @param isReadReadln, verdadero si se parsea parametros de read o readln
    @param isWriteWriteln, verdadero si se parsea parametros de write o writeln
    @return el nodo PARAMETERS, o null si no hay parametros
    @throws Exception, si ocurrio un error
     */
    protected ICodeNode parseActualParameters(Token token, SymTabEntry pfId, boolean isDeclared, boolean isReadReadln, boolean isWriteWriteln) throws Exception {
        ExpressionParser expressionParser = new ExpressionParser(this);
        ICodeNode parmsNode = ICodeFactory.createICodeNode(PARAMETERS);
        ArrayList<SymTabEntry> formalParms = null;
        int parmCount = 0;
        int parmIndex = -1;

        if (isDeclared) {
            formalParms = (ArrayList<SymTabEntry>) pfId.getAttribute(ROUTINE_PARMS);
            parmCount = formalParms != null ? formalParms.size() : 0;
        }

        if (token.getType() != LEFT_PAREN) {
            if (parmCount != 0) {
                errorHandler.flag(token, WRONG_NUMBER_OF_PARMS, this);
            }

            return null;
        }

        token = nextToken(); // consume el ( de apertura

        // Cicla para parsear cada parametro
        while (token.getType() != RIGHT_PAREN) {
            ICodeNode actualNode = expressionParser.parse(token);

            // Proceso o funcion declarada: revisa el numero de parametros
            // actuales, y compara cada parametro actual con el parametro
            // formal correspondiente
            if (isDeclared) {
                if (++parmIndex < parmCount) {
                    SymTabEntry formalId = formalParms.get(parmIndex);
                    checkActualParameter(token, formalId, actualNode);
                } else if (parmIndex == parmCount) {
                    errorHandler.flag(token, WRONG_NUMBER_OF_PARMS, this);
                }
            }

            // read o readln: cada parametro actual debe ser una variable
            // que es un escalar, booleano o subrango de entero
            else if (isReadReadln) {
                TypeSpec type = actualNode.getTypeSpec();
                TypeForm form = type.getForm();

                if (!((actualNode.getType() == ICodeNodeTypeImpl.VARIABLE) && ((form == SCALAR) || (type == Predefined.booleanType) || ((form == SUBRANGE) && (type.baseType() == Predefined.integerType))))) {
                    errorHandler.flag(token, INVALID_VAR_PARM, this);
                }
            }

            // write o writeln: el tipo de cada parametro actual debe ser un
            // escalar, booleano o cadena de texto de Pascal. Parsea cualquier
            // campo width y precision
            else if (isWriteWriteln) {
                // Crea un nodo WRITE_PARM el cual adopta el nodo de expresion
                ICodeNode exprNode = actualNode;
                actualNode = ICodeFactory.createICodeNode(WRITE_PARM);
                actualNode.addChild(exprNode);

                TypeSpec type = exprNode.getTypeSpec().baseType();
                TypeForm form = type.getForm();

                if (!((form == SCALAR) || (type == Predefined.booleanType) || (type.isPascalString()))) {
                    errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
                }

                // Campo opcional width
                token = currentToken();
                actualNode.addChild(parseWriteSpec(token));

                // Opcional precision
                token = currentToken();
                actualNode.addChild(parseWriteSpec(token));
            }

            parmsNode.addChild(actualNode);
            token = synchronize(COMMA_SET);
            TokenType tokenType = token.getType();

            // Busca la coma
            if (tokenType == COMMA) {
                token = nextToken(); // consume ,
            } else if (ExpressionParser.EXPR_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_COMMA, this);
            } else if (tokenType != RIGHT_PAREN) {
                token = synchronize(ExpressionParser.EXPR_START_SET);
            }
        }

        token = nextToken(); // consume el ) de cierre

        if ((parmsNode.getChildren().size() == 0) || (isDeclared && (parmIndex != parmCount - 1))) {
            errorHandler.flag(token, WRONG_NUMBER_OF_PARMS, this);
        }

        return parmsNode;
    }

    /*
    Compara un parámetro actual con el parametro formal correspondiente
    @param token, el token actual
    @param formalId, al entrada de tabla de simbolos del parametro formal
    @param actualNode, el nodo de arbol de parseo del parametro actual
     */
    private void checkActualParameter(Token token, SymTabEntry formalId, ICodeNode actualNode) {
        Definition formalDefn = formalId.getDefinition();
        TypeSpec formalType = formalId.getTypeSpec();
        TypeSpec actualType = actualNode.getTypeSpec();

        // parametro VAR: el parametro actual debe ser una variable
        // del mismo tipo que el parametro formal
        if (formalDefn == VAR_PARM) {
            if ((actualNode.getType() != ICodeNodeTypeImpl.VARIABLE) || (actualType != formalType)) {
                errorHandler.flag(token, INVALID_VAR_PARM, this);
            }
        }

        // Valor de parametro: el parametro actual debe ser compatible
        // en asignacion con el parametro formal
        else if (!TypeChecker.areAssignmentCompatible(formalType, actualType)) {
            errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
        }
    }

    /*
    Parsea el campo field o precision para un parametro actual
    de una llamada a write o writeln
    @param token, el token actual
    @return el nodo INTEGER_CONSTANT o null
    @throws Exception si ocurrio un error
     */
    private ICodeNode parseWriteSpec(Token token) throws Exception {
        if (token.getType() == COLON) {
            token = nextToken(); // consume :

            ExpressionParser expressionParser = new ExpressionParser(this);
            ICodeNode specNode = expressionParser.parse(token);

            if (specNode.getType() == INTEGER_CONSTANT) {
                return specNode;
            } else {
                errorHandler.flag(token, INVALID_NUMBER, this);
                return null;
            }
        } else {
            return null;
        }
    }
}
