package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeChecker;

import static wci.frontend.pascal.PascalErrorCode.INCOMPATIBLE_TYPES;
import static wci.frontend.pascal.PascalErrorCode.MISSING_UNTIL;
import static wci.frontend.pascal.PascalTokenType.UNTIL;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.LOOP;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.TEST;

public class RepeatStatementParser extends StatementParser{
    /*
    Parsea una sentencia REPEAT
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    public ICodeNode parse(Token token) throws Exception {
        token = nextToken(); // consume el REPEAT

        // Crea los nodos LOOP y TEST
        ICodeNode loopNode = ICodeFactory.createICodeNode(LOOP);
        ICodeNode testNode = ICodeFactory.createICodeNode(TEST);

        // Parsea la lista de sentencias terminadas por el token UNTIL
        // El nodo LOOP es el padre de los subarboles de sentencia
        StatementParser statementParser = new StatementParser(this);
        statementParser.parseList(token, loopNode, UNTIL, MISSING_UNTIL);
        token = currentToken();

        // Parsea la expresion
        // El nodo TEST adopta el subarbol de expresion como su unico hijo
        // El nodo LOOP adopta al nodo TEST
        ExpressionParser expressionParser = new ExpressionParser(this);
        ICodeNode exprNode = expressionParser.parse(token);
        testNode.addChild(exprNode);
        loopNode.addChild(testNode);

        // Revision de tipo: la expresion test debe ser booleana
        TypeSpec exprType = exprNode != null ? exprNode.getTypeSpec() : Predefined.undefinedType;
        if (!TypeChecker.isBoolean(exprType)) {
            errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
        }

        return loopNode;
    }

    public RepeatStatementParser(PascalParserTD parent) {
        super(parent);
    }
}
