package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.Definition;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.DefinitionImpl;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.CONSTANT;
import static wci.intermediate.symtabimpl.DefinitionImpl.ENUMERATION_CONSTANT;

public class SimpleTypeParser extends TypeSpecificationParser{
    public SimpleTypeParser(Scanner scanner) {
        super(scanner);
    }

    public SimpleTypeParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para comenzar una especificacion de tipo simple
    static final EnumSet<PascalTokenType> SIMPLE_TYPE_START_SET = ConstantDefinitionsParser.CONSTANT_START_SET.clone();
    static {
        SIMPLE_TYPE_START_SET.add(LEFT_PAREN);
        SIMPLE_TYPE_START_SET.add(COMMA);
        SIMPLE_TYPE_START_SET.add(SEMICOLON);
    }

    /*
    Parsea una especificacion de tipo de Pascal simple
    @param token, el token actual
    @return la especificacion de tipo simple
    @throws Exception, si ocurrio un error
     */
    public TypeSpec parse(Token token) throws Exception{
        // Sincroniza al inicio de una especificacion de tipo simple
        token = synchronize(SIMPLE_TYPE_START_SET);

        switch ((PascalTokenType) token.getType()) {

            case IDENTIFIER: {
                String name = token.getText().toLowerCase();
                SymTabEntry id = symTabStack.lookup(name);

                if (id != null) {
                    Definition definition = id.getDefinition();

                    // Es un identificador de tipo o es el
                    // inicio de un tipo de subrango
                    if (definition == DefinitionImpl.TYPE) {
                        id.appendLineNumber(token.getLineNumber());
                        token = nextToken(); // consume el identificador

                        // Retorna el tipo del tipo de referencia
                        return id.getTypeSpec();
                    } else if ((definition != CONSTANT) && (definition != ENUMERATION_CONSTANT)) {
                        errorHandler.flag(token, NOT_TYPE_IDENTIFIER, this);
                        token = nextToken(); // consume el identificador
                        return null;
                    } else {
                        SubrangeTypeParser subrangeTypeParser = new SubrangeTypeParser(this);
                        return subrangeTypeParser.parse(token);
                    }
                } else {
                    errorHandler.flag(token, IDENTIFIER_UNDEFINED, this);
                    token = nextToken(); // consume el identificador
                    return null;
                }
            }

            case LEFT_PAREN: {
                EnumerationTypeParser enumerationTypeParser = new EnumerationTypeParser(this);
                return enumerationTypeParser.parse(token);
            }

            case COMMA: case SEMICOLON: {
                errorHandler.flag(token, INVALID_TYPE, this);
                return null;
            }

            default: {
                SubrangeTypeParser subrangeTypeParser = new SubrangeTypeParser(this);
                return subrangeTypeParser.parse(token);
            }
        }
    }
}
