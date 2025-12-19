package wci.frontend.pascal;

import wci.frontend.*;
import wci.message.Message;
import wci.message.MessageType;

import static wci.message.MessageType.PARSER_SUMMARY;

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

    /*
    Parsea un programa fuente Pascal y genera la tabla de simbolos
    y el codigo intermedio
     */
    public void parse() throws Exception {
        Token token;
        long startTime = System.currentTimeMillis();
        while (!((token = nextToken()) instanceof EofToken)) {}

        // Envia el mensaje resumido del parser
        float elapsedTime = (System.currentTimeMillis() - startTime) / 1000f;
        sendMessage(new Message(PARSER_SUMMARY, new Number[] {token.getLineNumber(), getErrorCount(), elapsedTime}));
    }

    /*
    Retorna el numero de errores de sintaxis encontrados por el parser
    @return el conteo de errores
     */
    public int getErrorCount() {
        return 0;
    }
}
