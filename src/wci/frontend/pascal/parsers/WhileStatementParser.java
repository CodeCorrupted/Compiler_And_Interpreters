package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.TypeSpec;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeChecker;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.INCOMPATIBLE_TYPES;
import static wci.frontend.pascal.PascalErrorCode.MISSING_DO;
import static wci.frontend.pascal.PascalTokenType.DO;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.LOOP;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.TEST;

public class WhileStatementParser extends StatementParser{
    public WhileStatementParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para DO
    private static final EnumSet<PascalTokenType> DO_SET = StatementParser.STMT_START_SET.clone();
    static {
        DO_SET.add(DO);
        DO_SET.addAll(StatementParser.STMT_FOLLOW_SET);
    }

    /*
    Parsea una sentencia WHILE
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception si ocurrio un error
     */
    public ICodeNode parse(Token token) throws Exception {
        token = nextToken(); // consume el WHILE

        // Crea los nodos LOOP, TEST y NOT
        ICodeNode loopNode = ICodeFactory.createICodeNode(LOOP);
        ICodeNode breakNode = ICodeFactory.createICodeNode(TEST);
        ICodeNode notNode = ICodeFactory.createICodeNode(ICodeNodeTypeImpl.NOT);

        // El nodo LOOP adopta el nodo TEST como su primer hijo
        // El nodo TEST adopta el nodo NOT como su unico hijo
        loopNode.addChild(breakNode);
        breakNode.addChild(notNode);

        // Parsea la expresion
        // El nodo NOT adopta el subarbol de expresion com su unico hijo
        ExpressionParser expressionParser = new ExpressionParser(this);
        ICodeNode exprNode = expressionParser.parse(token);
        notNode.addChild(exprNode);

        // Revision de tipo: la expresion de prueba debe ser booleano
        TypeSpec exprType = exprNode != null ? exprNode.getTypeSpec() : Predefined.undefinedType;
        if(!TypeChecker.isBoolean(exprType)) {
            errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
        }

        // Sincroniza al DO
        token = synchronize(DO_SET);
        if (token.getType() == DO) {
            token = nextToken(); // consume el DO
        } else {
            errorHandler.flag(token, MISSING_DO, this);
        }

        // Parsea la sentencia
        // El nodo LOOP adopta el subarbol de sentencia generado como su segundo hijo
        StatementParser statementParser = new StatementParser(this);
        loopNode.addChild(statementParser.parse(token));

        return loopNode;
    }
}
