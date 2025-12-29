package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;

import static wci.frontend.pascal.PascalErrorCode.MISSING_END;
import static wci.frontend.pascal.PascalTokenType.END;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.COMPOUND;

public class CompoundStatementParser extends StatementParser{
    public CompoundStatementParser(PascalParserTD parent) {
        super(parent);
    }

    /*
        Parsea una sentencia compuesta
        @param token, el token inicial
        @return el nodo root del arbol de parseo generado
        @throws Exception, si ocurrio un error
         */
    public ICodeNode parse(Token token) throws Exception {
        token = nextToken(); // consume el BEGIN

        // Crea el nodo COMPOUND (compuesto)
        ICodeNode compoundNode = ICodeFactory.createICodeNode(COMPOUND);

        // Parsea la lista de sentencias terminadas por el token END
        StatementParser statementParser = new StatementParser(this);
        statementParser.parseList(token, compoundNode, END, MISSING_END);

        return compoundNode;
    }
}
