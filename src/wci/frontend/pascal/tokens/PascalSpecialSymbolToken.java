package wci.frontend.pascal.tokens;

import wci.frontend.Source;
import wci.frontend.pascal.PascalToken;

import static wci.frontend.pascal.PascalErrorCode.INVALID_CHARACTER;
import static wci.frontend.pascal.PascalTokenType.ERROR;
import static wci.frontend.pascal.PascalTokenType.SPECIAL_SYMBOLS;

public class PascalSpecialSymbolToken extends PascalToken {
    public PascalSpecialSymbolToken(Source source) throws Exception {
        super(source);
    }

    /*
        Extrae un token de simbolo especial de Pascal de la fuente
        @throws Exception si un error ocurrio
         */
    protected void extract() throws Exception {
        char currentChar = currentChar();

        text = Character.toString(currentChar);
        type = null;

        switch (currentChar) {

            // Simbolos especiales de un solo caracter
            case '+':
            case '-':
            case '*':
            case '/':
            case ',':
            case ';':
            case '\'':
            case '=':
            case '(':
            case ')':
            case '[':
            case ']':
            case '{':
            case '}':
            case '^': {
                nextChar(); // Consume el caracter
                break;
            }

            // : o :=
            case ':': {
                currentChar = nextChar(); // consume el ':'

                if (currentChar == '=') {
                    text += currentChar;
                    nextChar(); // consume el '='
                }
                break;
            }

            // < o <= o <>
            case '<': {
                currentChar = nextChar(); // consum el '<'

                if (currentChar == '=') {
                    text += currentChar;
                    nextChar(); // consume el '=
                } else if (currentChar == '>') {
                    text += currentChar;
                    nextChar(); // consume el '>
                }
                break;
            }

            // > o >=
            case '>': {
                currentChar = nextChar(); // consume el '>'

                if (currentChar == '=') {
                    text += currentChar;
                    nextChar(); // consume el '='
                }
                break;
            }

            // . o ..
            case '.': {
                currentChar = nextChar(); // consume el '.'

                if (currentChar == '.') {
                    text += currentChar;
                    nextChar(); // consume el '.'
                }
                break;
            }

            default: {
                nextChar(); // consume el caracter malo
                type = ERROR;
                value = INVALID_CHARACTER;
            }
        }

        // Establece el tipo si no hubo un error
        if (type == null) {
            type = SPECIAL_SYMBOLS.get(text);
        }
    }
}
