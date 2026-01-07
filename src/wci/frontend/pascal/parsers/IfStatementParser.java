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
import static wci.frontend.pascal.PascalErrorCode.MISSING_THEN;
import static wci.frontend.pascal.PascalTokenType.ELSE;
import static wci.frontend.pascal.PascalTokenType.THEN;

public class IfStatementParser extends StatementParser{
    public IfStatementParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para THEN
    private static final EnumSet<PascalTokenType> THEN_SET = StatementParser.STMT_START_SET.clone();
    static {
        THEN_SET.add(THEN);
        THEN_SET.addAll(StatementParser.STMT_FOLLOW_SET);
    }

    /*
    Parsea una sentencia IF
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    @Override
    public ICodeNode parse(Token token) throws Exception {
        token = nextToken(); // consume el IF

        // Crea un nodo IF
        ICodeNode ifNode = ICodeFactory.createICodeNode(ICodeNodeTypeImpl.IF);

        // Parsea la expresion
        // El nodo IF adopta el subarbol de expresion como su primer hijo
        ExpressionParser expressionParser = new ExpressionParser(this);
        ICodeNode exprNode = expressionParser.parse(token);
        ifNode.addChild(exprNode);

        // Revision de tipo: el tipo de expresion debe ser booleano
        TypeSpec exprType = exprNode != null ? exprNode.getTypeSpec() : Predefined.undefinedType;
        if (!TypeChecker.isBoolean(exprType)) {
            errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
        }

        // Sincroniza al THEN
        token = synchronize(THEN_SET);
        if (token.getType() == THEN) {
            token = nextToken(); // consume el THEN
        } else {
            errorHandler.flag(token, MISSING_THEN, this);
        }

        // Parsea la sentencia THEN
        // El nodo IF adopta el subarbol de sentencia como su segundo hijo
        StatementParser statementParser = new StatementParser(this);
        ifNode.addChild(statementParser.parse(token));
        token = currentToken();

        // Busca un ELSE
        if (token.getType() == ELSE) {
            token = nextToken(); // consume el ELSE

            // Parsea la sentencia ELSE
            // El nodo IF adopta el subarbol de sentencia como su tercer hijo
            ifNode.addChild(statementParser.parse(token));
        }

        return ifNode;
    }
}
