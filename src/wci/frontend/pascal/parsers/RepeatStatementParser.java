package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;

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
        testNode.addChild(expressionParser.parse(token));
        loopNode.addChild(testNode);

        return loopNode;
    }

    public RepeatStatementParser(PascalParserTD parent) {
        super(parent);
    }
}
