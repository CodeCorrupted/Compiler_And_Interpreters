package wci.frontend.pascal;

import wci.frontend.*;
import wci.frontend.pascal.parsers.StatementParser;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.ICodeNodeType;
import wci.intermediate.SymTabEntry;
import wci.message.Message;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.message.MessageType.PARSER_SUMMARY;
import static wci.message.MessageType.TOKEN;

/*
PascalParserTD
El parser top-down de Pascal
 */

public class PascalParserTD extends Parser {
    /*
    Constructor
    @param scanner, el scanner a ser usado con este parser
     */
    public PascalParserTD(Scanner scanner) {
        super(scanner);
    }

    protected static PascalErrorHandler errorHandler = new PascalErrorHandler();

    /*
    Parsea un programa fuente Pascal y genera la tabla de simbolos
    y el codigo intermedio
    @throws Exception, si ocurrio un error
     */
    public void parse() throws Exception {
        long startTime = System.currentTimeMillis();
        iCode = ICodeFactory.createICode();

        try {
            Token token = nextToken();
            ICodeNode rootNode = null;

            // Busca el token BEGIN para parsear una sentencia compuesta
            if (token.getType() == BEGIN) {
                StatementParser statementParser = new StatementParser(this);
                rootNode = statementParser.parse(token);
                token = currentToken();
            } else {
                errorHandler.flag(token, UNEXPECTED_TOKEN, this);
            }

            // Busca el punto final
            if (token.getType() != DOT) {
                errorHandler.flag(token,MISSING_PERIOD, this);
            }
            token = currentToken();

            // Establce el nodo root del arbol de parseo
            if (rootNode != null) {
                iCode.setRoot(rootNode);
            }

            // Envia el mensaje resumido del parser
            float elapsedTime = (System.currentTimeMillis() - startTime) / 1000f;
            sendMessage(new Message(PARSER_SUMMARY, new Number[] {token.getLineNumber(), getErrorCount(), elapsedTime}));
        } catch (java.io.IOException ex) {
            errorHandler.abortTranslation(IO_ERROR, this);
        }
    }

    /*
    Retorna el numero de errores de sintaxis encontrados por el parser
    @return el conteo de errores
     */
    public int getErrorCount() {
        return errorHandler.getErrorCount();
    }

    /*
    Constructor para las subclases
    @param parent, el parser padre
     */
    public PascalParserTD(PascalParserTD parent) {
        super(parent.getScanner());
    }

    /*
    Sincroniza el parser
    @param syncSet, el conjunto de tipos de tokens para sincronizar el parser
    @return el token donde el parser ha sincronizado
    @throws Exception, si ocurrio un error
     */
    public Token synchronize(EnumSet syncSet) throws Exception {
        Token token = currentToken();

        // Si el token actual no esta en el conjunto de sincronizacion,
        // entonces es inesperado y el parser se debe recuperar
        if (!syncSet.contains(token.getType())) {
            // Señala el token inesperado
            errorHandler.flag(token, UNEXPECTED_TOKEN, this);

            // Se recupera al saltar tokens que no
            // estan en el conjunto de sincronizacion
            do {
                token = nextToken();
            } while (!(token instanceof EofToken) && !syncSet.contains(token.getType()));
        }

        return token;
    }
}
