package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.SymTabEntry;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.VARIABLE;

public class DeclarationsParser extends PascalParserTD {
    public DeclarationsParser(PascalParserTD parent) {
        super(parent);
    }

    public DeclarationsParser(Scanner scanner) {
        super(scanner);
    }

    static final EnumSet<PascalTokenType> DECLARATIONS_START_SET = EnumSet.of(CONST, TYPE, VAR, PROCEDURE, FUNCTION, BEGIN);

    static final EnumSet<PascalTokenType> TYPE_START_SET = DECLARATIONS_START_SET.clone();
    static {
        TYPE_START_SET.remove(CONST);
    }

    static final EnumSet<PascalTokenType> VAR_START_SET = TYPE_START_SET.clone();
    static {
        VAR_START_SET.remove(TYPE);
    }

    static final EnumSet<PascalTokenType> ROUTINE_START_SET = VAR_START_SET.clone();
    static {
        ROUTINE_START_SET.remove(VAR);
    }

    /*
    Parsea declaraciones
    Sera sobrescrito por las subclases de parser de declaraciones especializadas
    @param token, el token inicial
    @param parentId, la entrada de tabla de simbolos del nombre de la rutina padre
    @return null
    @throws Exception si ocurrio un error
     */
    public SymTabEntry parse(Token token, SymTabEntry parentId) throws Exception{
        token = synchronize(DECLARATIONS_START_SET);

        if (token.getType() == CONST) {
            token = nextToken(); // consume CONST

            ConstantDefinitionsParser constantDefinitionsParser = new ConstantDefinitionsParser(this);
            constantDefinitionsParser.parse(token, null);
        }

        token = synchronize(TYPE_START_SET);

        if (token.getType() == TYPE) {
            token = nextToken(); // consume TYPE

            TypeDefinitionsParser typeDefinitionsParser = new TypeDefinitionsParser(this);
            typeDefinitionsParser.parse(token, null);
        }

        token = synchronize(VAR_START_SET);

        if (token.getType() == VAR) {
            token = nextToken(); // Consume VAR

            VariableDeclarationsParser variableDeclarationsParser = new VariableDeclarationsParser(this);
            variableDeclarationsParser.setDefinition(VARIABLE);
            variableDeclarationsParser.parse(token, null);
        }

        token = synchronize(ROUTINE_START_SET);
        TokenType tokenType = token.getType();

        while ((tokenType == PROCEDURE) || (tokenType == FUNCTION)) {
            DeclaredRoutineParser routineParser = new DeclaredRoutineParser(this);
            routineParser.parse(token, parentId);

            // Busca uno o mas punto y comas luego de una definicion
            token = currentToken();
            if(token.getType() == SEMICOLON) {
                while (token.getType() == SEMICOLON) {
                    token = nextToken(); // consume los ;
                }
            }

            token = synchronize(ROUTINE_START_SET);
            tokenType = token.getType();
        }

        return null;
    }
}
