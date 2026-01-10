package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.Definition;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeFactory;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.CONSTANT;
import static wci.intermediate.symtabimpl.DefinitionImpl.ENUMERATION_CONSTANT;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.CONSTANT_VALUE;

public class ConstantDefinitionsParser extends DeclarationsParser{
    public ConstantDefinitionsParser(PascalParserTD parent) {
        super(parent);
    }

    public ConstantDefinitionsParser(Scanner scanner) {
        super(scanner);
    }

    // Conjunto de sincronizacion para un identificador de constante
    private static final EnumSet<PascalTokenType> IDENTIFIER_SET = DeclarationsParser.TYPE_START_SET.clone();
    static {
        IDENTIFIER_SET.add(IDENTIFIER);
    }

    // Conjunto de sincronizacion para el comienzo de una constante
    static final EnumSet<PascalTokenType> CONSTANT_START_SET = EnumSet.of(IDENTIFIER, INTEGER, REAL, PLUS, MINUS, STRING, SEMICOLON);

    // Conjunto de sincronizacion para el token =
    private static final EnumSet<PascalTokenType> EQUALS_SET = CONSTANT_START_SET.clone();
    static {
        EQUALS_SET.add(EQUALS);
        EQUALS_SET.add(SEMICOLON);
    }

    // Conjunto de sincronizacion para el comienzo de la siguiente definicion o declaracion
    private static final EnumSet<PascalTokenType> NEXT_START_SET = DeclarationsParser.TYPE_START_SET.clone();
    static {
        NEXT_START_SET.add(SEMICOLON);
        NEXT_START_SET.add(IDENTIFIER);
    }

    /*
    Parsea definiciones de constantes
    @param token, el token inicial
    @throws Exception, si ocurrio un error
     */
    public SymTabEntry parse(Token token, SymTabEntry parentId) throws Exception {
        token = synchronize(IDENTIFIER_SET);

        // Cicla para parsear una secuencia de definiciones de constantes
        // separadas por punto y comas
        while (token.getType() == IDENTIFIER){
            String name = token.getText().toLowerCase();
            SymTabEntry constantId = symTabStack.lookupLocal(name);

            // Ingresa el nuevo identificador en la tabla de simbolos
            // pero no establece como esta definido aun
            if (constantId == null) {
                constantId = symTabStack.enterLocal(name);
                constantId.appendLineNumber(token.getLineNumber());
            } else {
                errorHandler.flag(token, IDENTIFIER_REDEFINED, this);
                constantId = null;
            }

            token = nextToken(); // consume el token identificador

            // Sincroniza el token =
            token = synchronize(EQUALS_SET);
            if (token.getType() == EQUALS) {
                token = nextToken(); // consume el =
            } else {
                errorHandler.flag(token, MISSING_EQUALS, this);
            }

            // Parsea el valor de la constante
            Token constantToken = token;
            Object value = parseConstant(token);

            // Establece el identificador para ser una constante y establce su valor
            if (constantId != null) {
                constantId.setDefinition(CONSTANT);
                constantId.setAttribute(CONSTANT_VALUE, value);

                // Establece el tipo de la constante
                TypeSpec constantType = constantToken.getType() == IDENTIFIER ? getConstantType(constantToken) : getConstantType(value);
                constantId.setTypeSpec(constantType);
            }

            token = currentToken();
            TokenType tokenType = token.getType();

            // Busca uno o mas puntos y comas luego de una definicion
            if (tokenType == SEMICOLON) {
                while (token.getType() == SEMICOLON) {
                    token = nextToken(); // consume el ;
                }
            }

            // Si al comienzo de la seguiente definicion o declaracion
            // entonces falta un punto y coma
            else if (NEXT_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_SEMICOLON, this);
            }

            token = synchronize(IDENTIFIER_SET);
        }

        return null;
    }

    /*
     Parsea un valor de constante
     @param token, el token actual
     @return el valor de la constante
     @throws Exception si ocurrio un error
     */
    protected Object parseConstant(Token token) throws Exception {
        TokenType sign = null;

        // Sincroniza con el comienzo de una constante
        token = synchronize(CONSTANT_START_SET);
        TokenType tokenType = token.getType();

        // Signo + o - ?
        if ((tokenType == PLUS) || (tokenType == MINUS)) {
            sign = tokenType;
            token = nextToken(); // consume el + o -
        }

        // Parsea la constante
        switch ((PascalTokenType) token.getType()) {

            case IDENTIFIER: {
                return parseIdentifierConstant(token, sign);
            }

            case INTEGER: {
                Integer value = (Integer) token.getValue();
                nextToken(); // consume el numero
                return sign == MINUS ? -value : value;
            }

            case REAL: {
                Float value = (Float) token.getValue();
                nextToken(); // consume el numero
                return sign == MINUS ? -value : value;
            }

            case STRING: {
                if (sign != null) {
                    errorHandler.flag(token, INVALID_CONSTANT, this);
                }

                nextToken(); // consume la cadena de texto
                return (String) token.getValue();
            }

            default: {
                errorHandler.flag(token, INVALID_CONSTANT, this);
                return null;
            }
        }
    }

    /*
    Parsea una constante de identificador
    @param token, el token actual
    @param sign, el signo, si hay
    @return Object, el valor de la constante
    @throws Exception, si ocurrio un error
     */
    protected Object parseIdentifierConstant(Token token, TokenType sign) throws Exception {
        String name = token.getText();
        SymTabEntry id = symTabStack.lookup(name);

        nextToken(); // consume el identificador

        // El identificador y debe haber sido definido
        // como un identificador de constante
        if (id == null) {
            errorHandler.flag(token, IDENTIFIER_UNDEFINED, this);
            return null;
        }

        Definition definition = id.getDefinition();

        if (definition == CONSTANT) {
            Object value = id.getAttribute(CONSTANT_VALUE);
            id.appendLineNumber(token.getLineNumber());

            if (value instanceof Integer) {
                return sign == MINUS ? -((Integer) value ) : value;
            } else if (value instanceof Float) {
                return sign == MINUS ? -((Float) value) : value;
            } else if (value instanceof String) {
                if (sign != null) {
                    errorHandler.flag(token, INVALID_CONSTANT, this);
                }

                return value;
            } else {
                return null;
            }
        } else if (definition == ENUMERATION_CONSTANT) {
            Object value = id.getAttribute(CONSTANT_VALUE);
            id.appendLineNumber(token.getLineNumber());

            if (sign != null) {
                errorHandler.flag(token, INVALID_CONSTANT, this);
            }

            return value;
        } else if (definition == null) {
            errorHandler.flag(token, NOT_CONSTANT_IDENTIFIER, this);
            return null;
        } else {
            errorHandler.flag(token, INVALID_CONSTANT, this);
            return null;
        }
    }

    /*
    Retorna el tipo de una constante dado su valor
    @param value, el valor de la constante
    @return la especificacion de tipo
     */
    protected TypeSpec getConstantType(Object value) {
        TypeSpec constantType = null;

        if (value instanceof Integer) {
            constantType = Predefined.integerType;
        } else if (value instanceof Float) {
            constantType = Predefined.realType;
        } else if (value instanceof String) {
            if (((String) value).length() == 1) {
                constantType = Predefined.charType;
            } else {
                constantType = TypeFactory.createStringType((String) value);
            }
        }

        return constantType;
    }

    /*
    Retorna el tipo de una constante dado su identifcador
    @param identifier, el identificador de la constante
    @return la especificacion de tipo
     */
    protected TypeSpec getConstantType(Token identifier) {
        SymTabEntry id = symTabStack.lookup(identifier.getText());

        if (id == null) {
            return null;
        }

        Definition definition = id.getDefinition();

        if ((definition == CONSTANT) || (definition == ENUMERATION_CONSTANT)) {
            return id.getTypeSpec();
        } else {
            return null;
        }
    }
}
