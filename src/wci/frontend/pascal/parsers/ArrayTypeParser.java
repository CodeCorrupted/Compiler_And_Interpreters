package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeFactory;
import wci.intermediate.TypeForm;
import wci.intermediate.TypeSpec;

import java.util.ArrayList;
import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.typeimpl.TypeFormImpl.*;
import static wci.intermediate.typeimpl.TypeFormImpl.ARRAY;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

public class ArrayTypeParser extends TypeSpecificationParser{
    public ArrayTypeParser(Scanner scanner) {
        super(scanner);
    }

    public ArrayTypeParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para el token [
    private static final EnumSet<PascalTokenType> LEFT_BRACKET_SET = SimpleTypeParser.SIMPLE_TYPE_START_SET.clone();
    static {
        LEFT_BRACKET_SET.add(LEFT_BRACKET);
        LEFT_BRACKET_SET.add(RIGHT_BRACKET);
    }

    // Conjunto de sincronizacion para el token ]
    private static final EnumSet<PascalTokenType> RIGHT_BRACKET_SET = EnumSet.of(RIGHT_BRACKET, OF, SEMICOLON);

    // Conjunto de sincronizacion para OF
    private static final EnumSet<PascalTokenType> OF_SET = TypeSpecificationParser.TYPE_START_SET.clone();
    static {
        OF_SET.add(OF);
        OF_SET.add(SEMICOLON);
    }

    /*
    Parsea una especificacion de tipo arreglo de Pascal
    @param token, el token actual
    @return la especificacion de tipo arreglo
    @throws Exception, si ocurrio un error
     */

    @Override
    public TypeSpec parse(Token token) throws Exception {
        TypeSpec arrayType = TypeFactory.createType(ARRAY);
        token = nextToken(); // consume ARRAY

        // Sincroniza al token [
        token = synchronize(LEFT_BRACKET_SET);
        if (token.getType() != LEFT_BRACKET) {
            errorHandler.flag(token, MISSING_LEFT_BRACKET, this);
        }

        // Parsea la lista de tipos indice
        TypeSpec elementType = parseIndexTypeList(token, arrayType);

        // Sincroniza al token ]
        token = synchronize(RIGHT_BRACKET_SET);
        if (token.getType() != RIGHT_BRACKET) {
            errorHandler.flag(token, MISSING_RIGHT_BRACKET, this);
        } else {
            token = nextToken(); // consume el ]
        }

        // Sincroniza al OF
        token = synchronize(OF_SET);
        if (token.getType() == OF) {
            token = nextToken(); // consume el OF
        } else {
            errorHandler.flag(token, MISSING_OF, this);
        }

        // Parsea el tipo de elemento
        elementType.setAttribute(ARRAY_ELEMENT_TYPE, parseElementType(token));

        return arrayType;
    }

    // Conjunto de sincronizacion para iniciar un tipo indice
    private static final EnumSet<PascalTokenType> INDEX_START_SET = SimpleTypeParser.SIMPLE_TYPE_START_SET.clone();
    static {
        INDEX_START_SET.add(COMMA);
    }

    // Conjunto de sincronizacion para terminar un tipo indice
    private static final EnumSet<PascalTokenType> INDEX_END_SET = EnumSet.of(RIGHT_BRACKET, OF, SEMICOLON);

    // Conjunto de sincronizacion para lo que sigue a un tipo indice
    private static final EnumSet<PascalTokenType> INDEX_FOLLOW_SET = INDEX_START_SET.clone();
    static {
        INDEX_FOLLOW_SET.addAll(INDEX_END_SET);
    }

    /*
    Parsea la lista de especificaciones de tipo indice
    @param token, el token actual
    @param arrayType, la especificacion de tipo arreglo actual
    @return la especificacion de tipo elemento
    @throws Exception, si ocurrio un error
     */
    private TypeSpec parseIndexTypeList(Token token, TypeSpec arrayType) throws Exception {
        TypeSpec elementType = arrayType;
        boolean anotherIndex;

        token = nextToken(); // consume el token [

        // Parsea la lista de especificaciones de tipo indice
        do {
            anotherIndex = false;

            // Parsea el tipo indice
            token = synchronize(INDEX_START_SET);
            parseIndexType(token, elementType);

            // Sincroniza al token ,
            token = synchronize(INDEX_FOLLOW_SET);
            TokenType tokenType = token.getType();
            if ((tokenType != COMMA) && (tokenType != RIGHT_BRACKET)) {
                if (INDEX_START_SET.contains(tokenType)) {
                    errorHandler.flag(token, MISSING_COMMA, this);
                    anotherIndex = true;
                }
            }

            // Crea un objeto de tipo elemento ARRAY
            // por cada tipo indice subsecuente
            else if (tokenType == COMMA) {
                TypeSpec newElementType = TypeFactory.createType(ARRAY);
                elementType.setAttribute(ARRAY_ELEMENT_TYPE, newElementType);
                elementType = newElementType;

                token = nextToken(); // consume el token ,
                anotherIndex = true;
            }
        } while (anotherIndex);

        return elementType;
    }

    /*
    Parsea una especificacion de tipo indice
    @param token, el token actual
    @param arrayType, la especificacion de tipo arreglo actual
    @throws Exception, si ocurrio un error
     */
    private void parseIndexType(Token token, TypeSpec arrayType) throws Exception {
        SimpleTypeParser simpleTypeParser = new SimpleTypeParser(this);
        TypeSpec indexType = simpleTypeParser.parse(token);
        arrayType.setAttribute(ARRAY_INDEX_TYPE, indexType);

        if (indexType == null) {
            return;
        }

        TypeForm form = indexType.getForm();
        int count = 0;

        // Revisa el tipo indice y establece el conteo de elemento
        if (form == SUBRANGE) {
            Integer minValue = (Integer) indexType.getAttribute(SUBRANGE_MIN_VALUE);
            Integer maxValue = (Integer) indexType.getAttribute(SUBRANGE_MAX_VALUE);

            if ((minValue != null) && (maxValue != null)) {
                count = maxValue - minValue + 1;
            }
        } else if (form == ENUMERATION) {
            ArrayList<SymTabEntry> constants = (ArrayList<SymTabEntry>) indexType.getAttribute(ENUMERATION_CONSTANTS);
            count = constants.size();
        } else {
            errorHandler.flag(token, INVALID_INDEX_TYPE, this);
        }
        arrayType.setAttribute(ARRAY_ELEMENT_COUNT, count);
    }

    /*
    Parsea la especifiacion de tipo de elemento
    @param token, el token actual
    @return la especificacion de tipo de elemento
    @throws Exception, si ocurrio un error
     */
    private TypeSpec parseElementType(Token token) throws Exception {
        TypeSpecificationParser typeSpecificationParser = new TypeSpecificationParser(this);
        return typeSpecificationParser.parse(token);
    }
}
