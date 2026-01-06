package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.intermediate.TypeFactory;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.DOT_DOT;
import static wci.frontend.pascal.PascalTokenType.IDENTIFIER;
import static wci.intermediate.typeimpl.TypeFormImpl.ENUMERATION;
import static wci.intermediate.typeimpl.TypeFormImpl.SUBRANGE;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

public class SubrangeTypeParser extends TypeSpecificationParser{
    public SubrangeTypeParser(Scanner scanner) {
        super(scanner);
    }

    public SubrangeTypeParser(PascalParserTD parent) {
        super(parent);
    }

    /*
    Parsea una especificacion de tipo de subrango de Pascal
    @param token, el token actual
    @return la especificacion de tipo de subrango
    @throws Exception, si ocurrio un error
     */

    @Override
    public TypeSpec parse(Token token) throws Exception {
        TypeSpec subrangeType = TypeFactory.createType(SUBRANGE);
        Object minValue = null;
        Object maxValue = null;

        // Parsea la constante minima
        Token constantToken = token;
        ConstantDefinitionsParser constantParser = new ConstantDefinitionsParser(this);
        minValue = constantParser.parseConstant(token);

        // Establece el tipo de la constante minima
        TypeSpec minType = constantToken.getType() == IDENTIFIER ? constantParser.getConstantType(constantToken) : constantParser.getConstantType(minValue);
        minValue = checkValueType(constantToken, minValue, minType);

        token = currentToken();
        Boolean sawDotDot = false;

        // Busca el token ..
        if (token.getType() == DOT_DOT) {
            token = nextToken(); // consume el token ..
            sawDotDot = true;
        }

        TokenType tokenType = token.getType();

        // Al comienzo de la constante maxima?
        if (ConstantDefinitionsParser.CONSTANT_START_SET.contains(tokenType)) {
            if (!sawDotDot) {
                errorHandler.flag(token, MISSING_DOT_DOT, this);
            }

            // Parsea la constante maxima
            token = synchronize(ConstantDefinitionsParser.CONSTANT_START_SET);
            constantToken = token;
            maxValue = constantParser.parseConstant(token);

            // Establece el tipo de la constante maxima
            TypeSpec maxType = constantToken.getType() == IDENTIFIER ? constantParser.getConstantType(constantToken) : constantParser.getConstantType(maxValue);
            maxValue = checkValueType(constantToken, maxValue, maxType);

            // Son el valor minimo y maximo del tipo valido?
            if ((minType == null) || (maxType == null)) {
                errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
            }

            // son los tipos de los valores minimo y maximo los mismos?
            else if (minType != maxType) {
                errorHandler.flag(token, INVALID_SUBRANGE_TYPE, this);
            }

            // Valor minimo > valor maximo?
            else if ((minValue != null) && (maxValue != null) && ((Integer) minValue >= (Integer) maxValue)) {
                errorHandler.flag(token, MIN_GT_MAX, this);
            }
        } else {
            errorHandler.flag(constantToken, INVALID_SUBRANGE_TYPE, this);
        }

        subrangeType.setAttribute(SUBRANGE_BASE_TYPE, minType);
        subrangeType.setAttribute(SUBRANGE_MIN_VALUE, minValue);
        subrangeType.setAttribute(SUBRANGE_MAX_VALUE, maxValue);

        return subrangeType;
    }

    /*
    Revisa un valor de una especificacion de tipo
    @param token, el token actual
    @param value, el valor
    @param type, la especificacion de tipo
    @return el valor
     */
    private Object checkValueType(Token token, Object value, TypeSpec type) {
        if (type == null) {
            return value;
        }
        if (type == Predefined.integerType) {
            return value;
        } else if (type == Predefined.charType) {
            char ch = ((String) value).charAt(0);
            return Character.getNumericValue(ch);
        } else if (type.getForm() == ENUMERATION) {
            return value;
        } else {
            errorHandler.flag(token, INVALID_SUBRANGE_TYPE, this);
            return value;
        }
    }
}
