package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;

import java.util.EnumSet;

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
        @return el nodo root del arbol de parseo generado
        @throws Exception, si ocurrio un error
         */
    public ICodeNode parse(Token token) throws Exception{
        // Crea el nodo ASSIGN
        ICodeNode assignNode = ICodeFactory.createICodeNode(ASSIGN);

        // Busca el identificador objetivo en la pila de tabla de simbolos
        // Ingresa el identificador a la tabla si no se encuentra
        String targetName = token.getText().toLowerCase();
        SymTabEntry targetId = symTabStack.lookup(targetName);
        if (targetId == null) {
            targetId = symTabStack.enterLocal(targetName);
        }
        targetId.appendLineNumber(token.getLineNumber());

        token = nextToken(); // consume el token de identificador

        // Crea el nodo de la variable y establece su atributo name
        ICodeNode variableNode = ICodeFactory.createICodeNode(VARIABLE);
        variableNode.setAttribute(ID, targetId);

        // El nodo ASSIGN adopta el nodo variable como su primer hijo
        assignNode.addChild(variableNode);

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
        assignNode.addChild(expressionParser.parse(token));

        return assignNode;
    }
}
