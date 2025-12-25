package wci.frontend.pascal.tokens;

import wci.frontend.Source;
import wci.frontend.pascal.PascalToken;
import wci.frontend.pascal.PascalTokenType;

import static wci.frontend.pascal.PascalTokenType.IDENTIFIER;
import static wci.frontend.pascal.PascalTokenType.RESERVED_WORDS;

public class PascalWordToken extends PascalToken {
    public PascalWordToken(Source source) throws Exception {
        super(source);
    }

    /*
        Extrae un token de palabra de Pascal de la fuente.
        @throws Exception si un error ocurrio.
         */
    protected void extract() throws Exception {
        StringBuilder textBuffer = new StringBuilder();
        char currentChar = currentChar();

        // Obten los caracteres de la palabra (letra o digito). El scanner
        // ya ha determinado que el primer caracter es una letra
        while (Character.isLetterOrDigit(currentChar)) {
            textBuffer.append(currentChar);
            currentChar = nextChar(); // consume el caracter
        }
        text = textBuffer.toString();

        // Es una palabra reservada o un identificador?
        type = (RESERVED_WORDS.contains(text.toLowerCase())) ? PascalTokenType.valueOf(text.toUpperCase()) : IDENTIFIER;
    }
}
