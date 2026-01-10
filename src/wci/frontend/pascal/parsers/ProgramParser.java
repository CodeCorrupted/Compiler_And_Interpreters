package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.SymTabEntry;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.MISSING_PERIOD;
import static wci.frontend.pascal.PascalTokenType.*;

public class ProgramParser extends DeclarationsParser{
    public ProgramParser(PascalParserTD parent) {
        super(parent);
    }

    public ProgramParser(Scanner scanner) {
        super(scanner);
    }

    // Conjunto de sincronziacion para iniciar un programa
    static final EnumSet<PascalTokenType> PROGRAM_START_SET = EnumSet.of(PROGRAM, SEMICOLON);
    static {
        PROGRAM_START_SET.addAll(DeclarationsParser.DECLARATIONS_START_SET);
    }

    /*
    Parsea un programa
    @param token, el token inicial
    @param parentId, la entrada de tabla de simbolos del nombre de la rutina padre
    @return null
    @throws Exception, si ocurrio un error
     */

    @Override
    public SymTabEntry parse(Token token, SymTabEntry parentId) throws Exception {
        token = synchronize(PROGRAM_START_SET);

        // Parsea el programa
        DeclaredRoutineParser routineParser = new DeclaredRoutineParser(this);
        routineParser.parse(token, parentId);

        // Busca el punto final
        token = currentToken();
        if (token.getType() != DOT) {
            errorHandler.flag(token, MISSING_PERIOD, this);
        }

        return null;
    }
}
