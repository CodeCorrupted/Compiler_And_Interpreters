package wci.frontend.pascal;

/*
PascalScanner
El scanner de Pascal
 */

import wci.frontend.*;
import wci.frontend.pascal.tokens.*;

import static wci.frontend.Source.EOF;
import static wci.frontend.pascal.PascalErrorCode.INVALID_CHARACTER;
import static wci.frontend.pascal.PascalTokenType.END_OF_FILE;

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
        skipWhiteSpace();

        Token token;
        char currentChar = currentChar();

        // Construye el siguiente token. El caracter actual determina el tipo de token
        if (currentChar == EOF) {
            token = new EofToken(source, END_OF_FILE);
        } else if (Character.isLetter(currentChar)) {
            token = new PascalWordToken(source);
        } else if (Character.isDigit(currentChar)) {
            token = new PascalNumberToken(source);
        } else if (currentChar == '\'') {
            token = new PascalStringToken(source);
        } else if (PascalTokenType.SPECIAL_SYMBOLS.containsKey(Character.toString(currentChar))) {
            token = new PascalSpecialSymbolToken(source);
        } else {
            token = new PascalErrorToken(source, INVALID_CHARACTER, Character.toString(currentChar));
            nextChar(); // consume el caracter
        }
        return token;
    }

    /*
    Salta los caracteres de espacio en blanco al consumirlos. Un comentario es espacio
    en blanco
    @throws Exception si un error ocurrio
     */
    private void skipWhiteSpace() throws Exception {
        char currentChar = currentChar();
        while (Character.isWhitespace(currentChar) || currentChar == '{') {
            // ¿Comienzo de un comentario?
            if (currentChar == '{') {
                do {
                    currentChar = nextChar(); // consume los caracteres del comentario
                } while ((currentChar != '}') && (currentChar != EOF));

                // ¿Encontro el cierre '}'?
                if (currentChar == '}') {
                    currentChar = nextChar(); // consume el '}'
                }
            } else { // no es un comentario
                currentChar = nextChar(); // consume el caracter de espacio en blanco
            }
        }
    }
}
