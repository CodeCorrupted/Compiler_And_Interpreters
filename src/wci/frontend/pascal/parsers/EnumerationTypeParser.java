package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeFactory;
import wci.intermediate.TypeSpec;


import java.util.ArrayList;
import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.ENUMERATION_CONSTANT;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.CONSTANT_VALUE;
import static wci.intermediate.typeimpl.TypeFormImpl.ENUMERATION;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

public class EnumerationTypeParser extends TypeSpecificationParser{
    public EnumerationTypeParser(Scanner scanner) {
        super(scanner);
    }

    public EnumerationTypeParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para iniciar una constante de enumeracion
    private static final EnumSet<PascalTokenType> ENUM_CONSTANT_START_SET = EnumSet.of(IDENTIFIER, COMMA);

    // Conjunto de sincronizacion para lo que sigue a una definicion de enumeracion
    private static final EnumSet<PascalTokenType> ENUM_DEFINITION_FOLLOW_SET = EnumSet.of(RIGHT_PAREN, SEMICOLON);
    static {
        ENUM_DEFINITION_FOLLOW_SET.addAll(DeclarationsParser.VAR_START_SET);
    }

    /*
    Parsea una especificacion de tipo enumeracion de Pascal
    @param token, el token actual
    @return la especificacion de tipo de enumeracion
    @throws Exception, si ocurrio un error
     */

    @Override
    public TypeSpec parse(Token token) throws Exception {
        TypeSpec enumerationType = TypeFactory.createType(ENUMERATION);
        int value = -1;
        ArrayList<SymTabEntry> constants = new ArrayList<SymTabEntry>();

        token = nextToken(); // consume el ( de apertura

        do {
            token = synchronize(ENUM_CONSTANT_START_SET);
            parseEnumerationIdentifier(token, ++value, enumerationType, constants);

            token = currentToken();
            TokenType tokenType = token.getType();

            // Busca la coma
            if (tokenType == COMMA) {
                token = nextToken(); // consume la ,

                if (ENUM_DEFINITION_FOLLOW_SET.contains(token.getType())) {
                    errorHandler.flag(token, MISSING_IDENTIFIER, this);
                }
            } else if (ENUM_CONSTANT_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_COMMA, this);
            }
        } while (!ENUM_DEFINITION_FOLLOW_SET.contains(token.getType()));

        // Busca el ) de cierre
        if (token.getType() == RIGHT_PAREN) {
            token = nextToken(); // consume el )
        } else {
            errorHandler.flag(token, MISSING_RIGHT_PAREN, this);
        }

        enumerationType.setAttribute(ENUMERATION_CONSTANTS, constants);
        return enumerationType;
    }

    /*
    Parsea un identificador de enumeracion
    @param token, el token actual
    @param value, el valor entero del identificador (secuencia de numeros)
    @param enumerationType, la especificacion de tipo de enumeracion
    @param constants, el arreglo de entradas de tabla de simbolos para
    las constantes de enumeracion
    @throws Exception, si ocurrio un error
     */
    private void parseEnumerationIdentifier(Token token, int value, TypeSpec enumerationType, ArrayList<SymTabEntry> constants) throws Exception {
        TokenType tokenType = token.getType();

        if (tokenType == IDENTIFIER) {
            String name = token.getText().toLowerCase();
            SymTabEntry constantId = symTabStack.lookupLocal(name);

            if (constantId != null) {
                errorHandler.flag(token, IDENTIFIER_REDEFINED, this);
            } else {
                constantId = symTabStack.enterLocal(token.getText());
                constantId.setDefinition(ENUMERATION_CONSTANT);
                constantId.setTypeSpec(enumerationType);
                constantId.setAttribute(CONSTANT_VALUE, value);
                constantId.appendLineNumber(token.getLineNumber());
                constants.add(constantId);
            }

            token = nextToken(); // consume el identificador
        } else {
            errorHandler.flag(token, MISSING_IDENTIFIER, this);
        }
    }
}
