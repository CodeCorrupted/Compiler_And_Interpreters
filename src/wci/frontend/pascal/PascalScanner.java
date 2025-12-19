package wci.frontend.pascal;

/*
PascalScanner
El scanner de Pascal
 */

import wci.frontend.*;

import static wci.frontend.Source.EOF;

public class PascalScanner  extends Scanner {
    /*
    Constructor
    @param source, la fuente a ser usada con este scanner
     */
    public PascalScanner(Source source) {
        super(source);
    }

    /*
    Extrae y retorna el siguiente token Pascal de la fuente.
    @return el siguiente token
    @throws una Exception si un error ocurrio
     */
    protected Token extractToken() throws Exception {
        Token token;
        char currentChar = currentChar();
        // Construye el siguiente token. El caracter actual determina el tipo de token
        if (currentChar == EOF) {
            token = new EofToken(source);
        } else  {
            token = new Token(source);
        }
        return token;
    }
}
