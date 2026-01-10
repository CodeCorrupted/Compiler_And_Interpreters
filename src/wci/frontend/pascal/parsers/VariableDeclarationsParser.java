package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.Definition;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeSpec;

import java.util.ArrayList;
import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.PROGRAM_PARM;

public class VariableDeclarationsParser extends DeclarationsParser {
    public VariableDeclarationsParser(Scanner scanner) {
        super(scanner);
    }

    public VariableDeclarationsParser(PascalParserTD parent) {
        super(parent);
    }

    private Definition definition; // como definir el identificador

    // Conjunto de sincronizacion para un identificador de variable
    static final EnumSet<PascalTokenType> IDENTIFIER_SET = DeclarationsParser.VAR_START_SET.clone();

    static {
        IDENTIFIER_SET.add(IDENTIFIER);
        IDENTIFIER_SET.add(END);
        IDENTIFIER_SET.add(SEMICOLON);
    }

    // Conjunto de sincronizacion para el inicio de la siguiente declaracion o definicion
    static final EnumSet<PascalTokenType> NEXT_START_SET = DeclarationsParser.ROUTINE_START_SET.clone();

    static {
        NEXT_START_SET.add(IDENTIFIER);
        NEXT_START_SET.add(SEMICOLON);
    }

    /*
    Parsea declaraciones de variables
    @param token, el token inicial
    @throws Exception, si ocurrio un error
     */

    public SymTabEntry parse(Token token, SymTabEntry parentId) throws Exception {
        token = synchronize(IDENTIFIER_SET);

        // Cicla para parsear una secuencia de declaraciones de variables
        // separadas por punto y comas
        while (token.getType() == IDENTIFIER) {
            // Parsea la sublista de identificadores y su especificacion de tipo
            parseIdentifierSublist(token, IDENTIFIER_FOLLOW_SET, COMMA_SET);

            token = currentToken();
            TokenType tokenType = token.getType();

            // Busca uno o mas punto y comas luego de la definicion
            if (tokenType == SEMICOLON) {
                while (token.getType() == SEMICOLON) {
                    token = nextToken();
                }
            }

            // Si esta al inicio de la siguiente definicion o declaracion
            // entonces falta un punto y coma
            else if (NEXT_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_SEMICOLON, this);
            }

            token = synchronize(IDENTIFIER_SET);
        }

        return null;
    }

    // Conjunto de sincronizacion para iniciar un identificador de sublista
    static final EnumSet<PascalTokenType> IDENTIFIER_START_SET = EnumSet.of(IDENTIFIER, COMMA);

    // Conjunto de sincronizacion para lo que sigue a un identificador de sublista
    private static final EnumSet<PascalTokenType> IDENTIFIER_FOLLOW_SET = EnumSet.of(COLON, SEMICOLON);

    static {
        IDENTIFIER_FOLLOW_SET.addAll(DeclarationsParser.VAR_START_SET);
    }

    // Conjunto de sincronizacion para el token ,
    private static final EnumSet<PascalTokenType> COMMA_SET = EnumSet.of(COMMA, COLON, IDENTIFIER, SEMICOLON);

    /*
    Parsea una sublista de identificadores y su especificacion de tipo
    @param token, el token actual
    @param followSet, el conjunto de sincronizacion para lo que sigue a un identificador
    @return la sublista de identificadores en una declaracion
    @throws Exception, si ocurrio un error
     */
    protected ArrayList<SymTabEntry> parseIdentifierSublist(Token token, EnumSet<PascalTokenType> followSet, EnumSet<PascalTokenType> commaSet) throws Exception {
        ArrayList<SymTabEntry> sublist = new ArrayList<SymTabEntry>();

        do {
            token = synchronize(IDENTIFIER_START_SET);
            SymTabEntry id = parseIdentifier(token);

            if (id != null) {
                sublist.add(id);
            }

            token = synchronize(commaSet);
            TokenType tokenType = token.getType();

            // Busca la coma
            if (tokenType == COMMA) {
                token = nextToken(); // consume la coma

                if (followSet.contains(token.getType())) {
                    errorHandler.flag(token, MISSING_IDENTIFIER, this);
                }
            } else if (IDENTIFIER_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_COMMA, this);
            }
        } while (!followSet.contains(token.getType()));

        if (definition != PROGRAM_PARM) {
            // Parsea la especificacion de tipo
            TypeSpec type = parseTypeSpec(token);

            // Asigna la especificacion de tipo a cada identificador en la lista
            for (SymTabEntry variableId : sublist) {
                variableId.setTypeSpec(type);
            }
        }

        return sublist;
    }

    /*
    Parsea un identificador
    @param token, el token actual
    @return la entrada de tabla de simbolos del identificador
    @throws Exception, si ocurrio un error
     */
    private SymTabEntry parseIdentifier(Token token) throws Exception {
        SymTabEntry id = null;

        if (token.getType() == IDENTIFIER) {
            String name = token.getText().toLowerCase();
            id = symTabStack.lookupLocal(name);

            // ingresa un nuevo identificador en la tabla de simbolos
            if (id == null) {
                id = symTabStack.enterLocal(name);
                id.setDefinition(definition);
                id.appendLineNumber(token.getLineNumber());
            } else {
                errorHandler.flag(token, IDENTIFIER_REDEFINED, this);
            }

            token = nextToken(); // consume el token identificador
        } else {
            errorHandler.flag(token, MISSING_IDENTIFIER, this);
        }

        return id;
    }

    // Conjunto de sincronizacion para el token :
    private static final EnumSet<PascalTokenType> COLON_SET = EnumSet.of(COLON, SEMICOLON);

    /*
    Parsea la especificacion de tipo
    @param token, el token actual
    @return la especificacion de tipo
    @throws Exception si un error ocurrio
     */
    protected TypeSpec parseTypeSpec(Token token) throws Exception {
        // Sincroniza al token :
        token = synchronize(COLON_SET);
        if (token.getType() == COLON) {
            token = nextToken(); // consume el :
        } else {
            errorHandler.flag(token, MISSING_COLON, this);
        }

        // Parsea la especificacion de tipo
        TypeSpecificationParser typeSpecificationParser = new TypeSpecificationParser(this);
        TypeSpec type = typeSpecificationParser.parse(token);

        return type;
    }

    public Definition getDefinition() {
        return definition;
    }

    public void setDefinition(Definition definition) {
        this.definition = definition;
    }
}
