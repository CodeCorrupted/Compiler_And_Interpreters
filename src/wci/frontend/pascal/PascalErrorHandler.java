package wci.frontend.pascal;

import wci.frontend.*;
import wci.message.Message;

import static wci.frontend.pascal.PascalTokenType.*;
import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.message.MessageType.SYNTAX_ERROR;

/*
PascalErrorHandler
Manejador de errores de sintaxis para Pascal
 */

public class PascalErrorHandler {
    private static final int MAX_ERRORS = 25;
    private static int errorCount = 0; // conteo de errores de sintaxis

    /*
    Marca un error en la linea de la fuente
    @param token, el token malo
    @param errorCode, el codigo del error
    @param parser, el parser
    @return la cadena de texto marcadora
     */
    public void flag(Token token, PascalErrorCode errorCode, Parser parser) {
        // Notifica a los listeners del parser
        parser.sendMessage(new Message(SYNTAX_ERROR, new Object[]{token.getLineNumber(), token.getPosition(), token.getText(), errorCode.toString()}));
        if (++errorCount > MAX_ERRORS) {
            abortTranslation(TOO_MANY_ERRORS, parser);
        }
    }

    /*
    Aborta la traduccion
    @param errorCode, el codigo de error
    @param parser, el parser
     */
    public void abortTranslation(PascalErrorCode errorCode, Parser parser) {
        // Notifica a los listeners del parser y luego aborta
        String fatalText = "FATAL ERROR: " + errorCode.toString();
        parser.sendMessage(new Message(SYNTAX_ERROR, new Object[]{0, 0, "", fatalText}));
        System.exit(errorCode.getStatus());
    }

    public static int getErrorCount() {
        return errorCount;
    }
}
