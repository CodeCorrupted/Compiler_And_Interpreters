package wci.frontend.pascal;

import wci.frontend.*;
import wci.intermediate.SymTabEntry;
import wci.message.Message;

import static wci.frontend.pascal.PascalErrorCode.IO_ERROR;
import static wci.frontend.pascal.PascalTokenType.ERROR;
import static wci.frontend.pascal.PascalTokenType.IDENTIFIER;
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
     */
    public void parse() throws Exception {
        Token token;
        long startTime = System.currentTimeMillis();

        try {
            // Cicla en cada token hasta el final del archivo
            while (!((token = nextToken()) instanceof EofToken)) {
                TokenType tokenType = token.getType();

                // Referencia cruzada solo de los identificadores
                if (tokenType == IDENTIFIER) {
                    String name = token.getText().toLowerCase();

                    // Si aun no esta en la tabla de simbolos
                    // crea e ingresa una nueva entrada para el identificador
                    SymTabEntry entry = symTabStack.lookup(name);
                    if (entry == null) {
                        entry = symTabStack.enterLocal(name);
                    }

                    // Agrega el numero de linea actual a la entrada
                    entry.appendLineNumber(token.getLineNumber());
                } else if (tokenType == ERROR) {
                    errorHandler.flag(token, (PascalErrorCode) token.getValue(), this);
                }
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
}
