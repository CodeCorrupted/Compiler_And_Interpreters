package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;

import static wci.frontend.pascal.PascalErrorCode.MISSING_BEGIN;
import static wci.frontend.pascal.PascalErrorCode.MISSING_END;
import static wci.frontend.pascal.PascalTokenType.BEGIN;
import static wci.frontend.pascal.PascalTokenType.END;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.COMPOUND;

public class BlockParser extends PascalParserTD {
    public BlockParser(Scanner scanner) {
        super(scanner);
    }

    public BlockParser(PascalParserTD parent) {
        super(parent);
    }

    /*
    Parsea un bloque.
    @param token, el token inicial
    @param routineId, la entrada de tabla de simbolos del nombre de la rutina
    @return el nodo root del arbol de parseo
    @throws Exception si ocurrio un error
     */
    public ICodeNode parse(Token token, SymTabEntry routineId) throws Exception {
        DeclarationsParser declarationsParser = new DeclarationsParser(this);
        StatementParser statementParser = new StatementParser(this);

        // Parsea cualquier declaracion
        declarationsParser.parse(token, routineId);

        token = synchronize(StatementParser.STMT_START_SET);
        TokenType tokenType = token.getType();
        ICodeNode rootNode = null;

        // Busca el token BEGIN para parsear una sentencia compuesta
        if (tokenType == BEGIN) {
            rootNode = statementParser.parse(token);
        }

        // Falta BEGIN: Intenta parsear de todas formas, si es posible
        else {
            errorHandler.flag(token, MISSING_BEGIN, this);

            if (StatementParser.STMT_START_SET.contains(tokenType)) {
                rootNode = ICodeFactory.createICodeNode(COMPOUND);
                statementParser.parseList(token, rootNode, END, MISSING_END);
            }
        }

        return rootNode;
    }
}
