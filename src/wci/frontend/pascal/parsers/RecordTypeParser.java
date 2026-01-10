package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.TypeFactory;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.DefinitionImpl;
import wci.intermediate.typeimpl.TypeFormImpl;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.MISSING_END;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.FIELD;
import static wci.intermediate.typeimpl.TypeKeyImpl.RECORD_SYMTAB;

public class RecordTypeParser extends TypeSpecificationParser{
    public RecordTypeParser(Scanner scanner) {
        super(scanner);
    }

    public RecordTypeParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para el END
    private static final EnumSet<PascalTokenType> END_SET = DeclarationsParser.VAR_START_SET.clone();
    static {
        END_SET.add(END);
        END_SET.add(SEMICOLON);
    }

    /*
    Parsea una especificacion de tipo record de Pascal
    @param token, el token actual
    @return la especificacion de tipo record
    @throws Exception, si ocurrio un error
     */

    @Override
    public TypeSpec parse(Token token) throws Exception {
        TypeSpec recordType = TypeFactory.createType(TypeFormImpl.RECORD);
        token = nextToken(); // consume RECORD

        // Empuja una tabla de simbolos para la especificacion de tipo RECORD
        recordType.setAttribute(RECORD_SYMTAB, symTabStack.push());

        // Parsea las declaraciones de campos
        VariableDeclarationsParser variableDeclarationsParser = new VariableDeclarationsParser(this);
        variableDeclarationsParser.setDefinition(FIELD);
        variableDeclarationsParser.parse(token, null);

        // Saca la tabla de simbolos del record
        symTabStack.pop();

        // Sincroniza al END
        token = synchronize(END_SET);

        // Busca el END
        if (token.getType() == END) {
            token = nextToken(); // Consume el END
        } else {
            errorHandler.flag(token, MISSING_END, this);
        }

        return recordType;
    }
}
