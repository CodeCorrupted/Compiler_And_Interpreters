package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeChecker;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.INCOMPATIBLE_TYPES;
import static wci.frontend.pascal.PascalErrorCode.MISSING_COLON_EQUALS;
import static wci.frontend.pascal.PascalTokenType.COLON_EQUALS;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.ASSIGN;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.VARIABLE;

public class AssignmentStatementParser extends StatementParser{

    public AssignmentStatementParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para el token :=
    private static final EnumSet<PascalTokenType> COLON_EQUALS_SET = ExpressionParser.EXPR_START_SET.clone();
    static {
        COLON_EQUALS_SET.add(COLON_EQUALS);
        COLON_EQUALS_SET.addAll(StatementParser.STMT_FOLLOW_SET);
    }

    /*
        Parsea una sentencia de asignacion
        @param token, el token inicial
        @return informacion intermedia conteniendo el nodo root del
        arbol de parseo generado y la especificacion de tipo
        @throws Exception, si ocurrio un error
         */
    public ICodeNode parse(Token token) throws Exception{
        // Crea el nodo ASSIGN
        ICodeNode assignNode = ICodeFactory.createICodeNode(ASSIGN);

        // Parsea la variable objetivo
        VariableParser variableParser = new VariableParser(this);
        ICodeNode targetNode = isFunctionTarget ? variableParser.parseFunctionNameTarget(token) : variableParser.parse(token);
        TypeSpec targetType = targetNode != null ? targetNode.getTypeSpec() : Predefined.undefinedType;

        // El nodo ASSIGN adopta el nodo de variable como su primer hijo
        assignNode.addChild(targetNode);

        // Sincroniza el token :=
        token = synchronize(COLON_EQUALS_SET);
        if (token.getType() == COLON_EQUALS) {
            token = nextToken(); // consume el :=
        } else {
            errorHandler.flag(token, MISSING_COLON_EQUALS, this);
        }

        // Parsea la expresion. El nodo ASSIGN adopta el nodo
        // de la expresion como su segundo hijo
        ExpressionParser expressionParser = new ExpressionParser(this);
        ICodeNode exprNode = expressionParser.parse(token);
        assignNode.addChild(exprNode);

        // Revision de tipo: Asignacion compatible?
        TypeSpec exprType = exprNode != null ? exprNode.getTypeSpec() : Predefined.undefinedType;
        if (!TypeChecker.areAssignmentCompatible(targetType, exprType)) {
            errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
        }

        assignNode.setTypeSpec(targetType);
        return assignNode;
    }

    // Establece a verdadero para parsear el nombre de una funcion
    // como el objetivo de una asignacion
    private boolean isFunctionTarget = false;

    /*
    Parsea una asignacion al nombre de una funcion
    @param token, token
    @return ICodeNode
    @throws Exception, si ocurrio un error
     */
    public ICodeNode parseFunctionNameAssignment(Token token) throws Exception {
        isFunctionTarget = true;
        return parse(token);
    }
}
