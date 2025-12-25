package wci.frontend.pascal.tokens;

import wci.frontend.Source;
import wci.frontend.pascal.PascalToken;

import static java.lang.Float.MAX_EXPONENT;
import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;

public class PascalNumberToken extends PascalToken {
    public PascalNumberToken(Source source) throws Exception {
        super(source);
    }

    /*
        Extrae un token de numero de Pascal de la fuente.
        @throws Exception si ocurrio un error
         */
    protected void extract() throws Exception {
        StringBuilder textBuffer = new StringBuilder(); // caracteres del token
        extractNumber(textBuffer);
        text = textBuffer.toString();
    }

    /*
    Extrae un token de numero de Pascal de la fuente
    @param textBuffer, el buffer donde pegar los caracteres del token
    @throws Exception, si un error ocurrio
     */
    protected void extractNumber(StringBuilder textBuffer) throws Exception {
        String wholeDigits = null; // digitos antes del punto decimal
        String fractionDigits = null; // digitos luego del punto decimal
        String exponentDigits = null; // digitos del exponente
        char exponentSign = '+'; // signo del exponente '+' o '-'
        boolean sawDotDot = false; // true si vio el token ..
        char currentChar; // caracter actual

        type = INTEGER; // asume el tipo de token INTEGER, por ahora

        // Extrae los digitos de la parte entera del numero
        wholeDigits = unsignedIntegerDigits(textBuffer);
        if (type == ERROR) {
            return;
        }

        // Hay un . ?
        // Podria ser un punto decimal o el inicio de un token ..
        currentChar = currentChar();
        if (currentChar == '.') {
            if (peekChar() == '.') {
                sawDotDot = true; // es un token "..", asi que no lo consume
            } else {
                type = REAL; // punto decimal, asi que el token es REAL
                textBuffer.append(currentChar);
                currentChar = nextChar(); // consume el punto decimal

                // Junta los digitos de la parte fraccionaria del numero
                fractionDigits = unsignedIntegerDigits(textBuffer);
                if (type == ERROR) {
                    return;
                }
            }
        }

        // Hay una parte exponencial?
        // No puede haber un exponente si ya se vio el token ".."
        currentChar = currentChar();
        if (!sawDotDot && ((currentChar == 'E') || (currentChar == 'e'))) {
            type = REAL; // exponencial, asi que el token debe ser REAL
            textBuffer.append(currentChar);
            currentChar = nextChar(); // consume 'E' o 'e'

            // Signo exponencial?
            if ((currentChar == '+') || (currentChar == '-')) {
                textBuffer.append(currentChar);
                exponentSign = currentChar;
                currentChar = nextChar(); // consume el signo
            }

            // Extrae los digitos del exponente
            exponentDigits = unsignedIntegerDigits(textBuffer);
        }

        // Calcula el valor de un token de numero entero
        if (type == INTEGER) {
            int integerValue = computeIntegerValue(wholeDigits);

            if (type != ERROR) {
                value = new Integer(integerValue);
            }
        } else if (type == REAL) {  // Calcula el valor de un token de numero real
            float floatValue = computeFloatValue(wholeDigits, fractionDigits, exponentDigits, exponentSign);

            if (type != ERROR) {
                value = new Float(floatValue);
            }
        }
    }

    /*
    Extrae y retorna los digitos de un entero sin signo.
    @param textBuffer, el buffer para pegar los caracteres del token
    @return la cadena de texto de digitos
    @throws Exception, si un error ocurrio
     */
    private String unsignedIntegerDigits(StringBuilder textBuffer) throws Exception {
        char currentChar = currentChar();

        // Debe haber al menos un digito
        if (!Character.isDigit(currentChar)) {
            type = ERROR;
            value = INVALID_NUMBER;
            return null;
        }

        // Extrae los digitos
        StringBuilder digits = new StringBuilder();
        while (Character.isDigit(currentChar)) {
            textBuffer.append(currentChar);
            digits.append(currentChar);
            currentChar = nextChar(); // consume el digito
        }

        return digits.toString();
    }

    /*
    Calcula y retorna el valor entero de una cadena de texto de digitos
    Revisa si hay desbordes
    @param digits, la cadena de texto de digitos
    @return el valor entero
     */
    private int computeIntegerValue(String digits) {
        // Retorna 0 si no hay digitos
        if (digits == null) {
            return 0;
        }

        int integerValue = 0;
        int prevValue = -1; // ocurrio un desborde si integerValue < prevValue
        int index = 0;

        // Cicla sobre los digitos para computar el valor entero
        // mientras no haya desborde
        while ((index < digits.length()) && (integerValue >= prevValue)) {
            prevValue = integerValue;
            integerValue = 10 * integerValue + Character.getNumericValue(digits.charAt(index++));
        }

        // No hay desborde: retorna el valor entero
        if (integerValue >= prevValue) {
            return integerValue;
        } else { // Hay desborde: establece el error de entero fuera de rango
            type = ERROR;
            value = RANGE_INTEGER;
            return 0;
        }
    }

    /*
    Calcula y retorna el valor float de un numero real.
    @param wholeDigits, la cadena de texto de digitos antes del punto decimal
    @param fractionDigits, la cadena de texto de digitos despues del punto decimal
    @param exponentDigits, la cadena de texto de los digitos del exponente
    @param exponentSign, signo del exponente
    @return el valor float.
     */
    private float computeFloatValue(String wholeDigits, String fractionDigits, String exponentDigits, char exponentSign) {
        double floatValue = 0.0;
        int exponentValue = computeIntegerValue(exponentDigits);
        String digits = wholeDigits; // digitos fraccionarios y de la parte entera

        // Negar el exponente si el signo del exponente es '-'
        if (exponentSign == '-') {
            exponentValue = -exponentValue;
        }

        // Si hay cualquier digito de fraccion, ajusta el valor del exponente
        // y agrega los digitos fraccionarios
        if (fractionDigits != null) {
            exponentValue -= fractionDigits.length();
            digits += fractionDigits;
        }

        // Busca un error de numero real fuera de rango
        if (Math.abs(exponentValue + wholeDigits.length()) > MAX_EXPONENT) {
            type = ERROR;
            value = RANGE_REAL;
            return 0.0f;
        }

        // Cicla en los digitos para calcular el valor float
        int index = 0;
        while (index < digits.length()) {
            floatValue = 10 * floatValue + Character.getNumericValue(digits.charAt(index++));
        }

        // Ajusta el valor float basado en el valor del exponente
        if (exponentValue != 0) {
            floatValue *= Math.pow(10, exponentValue);
        }

        return (float) floatValue;
    }
}
