package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.DefinitionImpl;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;

public class TypeDefinitionsParser extends DeclarationsParser{
    public TypeDefinitionsParser(Scanner scanner) {
        super(scanner);
    }

    public TypeDefinitionsParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para un identificador de tipo
    private static final EnumSet<PascalTokenType> IDENTIFIER_SET = DeclarationsParser.VAR_START_SET.clone();
    static {
        IDENTIFIER_SET.add(IDENTIFIER);
    }

    // Conjunto de sincronizacion para el token =
    private static final EnumSet<PascalTokenType> EQUALS_SET = ConstantDefinitionsParser.CONSTANT_START_SET.clone();
    static {
        EQUALS_SET.add(EQUALS);
        EQUALS_SET.add(SEMICOLON);
    }

    // Conjunto de sincronizacion para lo que sigue a una definicion o declaracion
    private static final EnumSet<PascalTokenType> FOLLOW_SET = EnumSet.of(SEMICOLON);

    // Conjunto de sincronizacion para el comienzo de la siguiente definicion o
    // declaracion
    private static final EnumSet<PascalTokenType> NEXT_START_SET = DeclarationsParser.VAR_START_SET.clone();
    static {
        NEXT_START_SET.add(SEMICOLON);
        NEXT_START_SET.add(IDENTIFIER);
    }

    /*
    Parsea definiciones de tipos
    @param token, el token inicial
    @throws Exception, si ocurrio un error
     */

    @Override
    public SymTabEntry parse(Token token, SymTabEntry parentId) throws Exception {
        token = synchronize(IDENTIFIER_SET);

        // Cicla para parsear una secuencia de definiciones de tipos
        // separadas por punto y comas
        while (token.getType() == IDENTIFIER) {
            String name = token.getText().toLowerCase();
            SymTabEntry typeId = symTabStack.lookupLocal(name);

            // Ingresa el nuevo identificador en la tabla de simbolos
            // pero no establece como esta definido aun
            if (typeId == null) {
                typeId = symTabStack.enterLocal(name);
                typeId.appendLineNumber(token.getLineNumber());
            } else {
                errorHandler.flag(token, IDENTIFIER_REDEFINED, this);
                typeId = null;
            }

            token = nextToken(); // consume el token identificador

            // Sincroniza al token =
            token = synchronize(EQUALS_SET);
            if (token.getType() == EQUALS) {
                token = nextToken(); // Consume el =
            } else {
                errorHandler.flag(token, MISSING_EQUALS, this);
            }

            // Parsea la especificacion de tipo
            TypeSpecificationParser typeSpecificationParser = new TypeSpecificationParser(this);
            TypeSpec type = typeSpecificationParser.parse(token);

            // Establece el identificador para ser un tipo y establece su especificacion de tipo
            if (typeId != null) {
                typeId.setDefinition(DefinitionImpl.TYPE);
            }

            // Enlace cruzado del identificador de tipo y la especificacion de tipo
            if ((type != null) && (typeId != null)) {
                if (type.getIdentifier() == null) {
                    type.setIdentifier(typeId);
                }
                typeId.setTypeSpec(type);
            } else {
                token = synchronize(FOLLOW_SET);
            }

            token = currentToken();
            TokenType tokenType = token.getType();

            // Busca uno o mas punto y comas luego de una definicion
            if (tokenType == SEMICOLON) {
                while (token.getType() == SEMICOLON) {
                    token = nextToken(); // consume el ;
                }
            }

            // Si esta al comienzo de la siguiente definicion o declaracion
            // entonces falta un punto y coma
            else if (NEXT_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_SEMICOLON, this);
            }

            token = synchronize(IDENTIFIER_SET);
        }

        return null;
    }
}
