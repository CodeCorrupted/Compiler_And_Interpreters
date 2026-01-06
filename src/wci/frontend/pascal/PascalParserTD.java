package wci.frontend.pascal;

import wci.frontend.*;
import wci.frontend.pascal.parsers.BlockParser;
import wci.frontend.pascal.parsers.StatementParser;
import wci.intermediate.ICode;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;
import wci.intermediate.symtabimpl.DefinitionImpl;
import wci.intermediate.symtabimpl.Predefined;
import wci.message.Message;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.*;
import static wci.message.MessageType.PARSER_SUMMARY;

/*
PascalParserTD
El parser top-down de Pascal
 */

public class PascalParserTD extends Parser {
    /*
    Constructor
    @param scanner, el scanner a ser usado con este parser
     */
    public PascalParserTD(Scanner scanner) {
        super(scanner);
    }

    protected static PascalErrorHandler errorHandler = new PascalErrorHandler();
    private SymTabEntry routineId; // nombre de la rutina siendo parseada

    /*
    Parsea un programa fuente Pascal y genera la tabla de simbolos
    y el codigo intermedio
    @throws Exception, si ocurrio un error
     */
    public void parse() throws Exception {
        long startTime = System.currentTimeMillis();

        ICode iCode = ICodeFactory.createICode();
        Predefined.initialize(symTabStack);

        // Crea una entrada de tabla de simbolos de identificador de progrma tonto
        routineId = symTabStack.enterLocal("DummyProgramName".toLowerCase());
        routineId.setDefinition(DefinitionImpl.PROGRAM);
        symTabStack.setProgramId(routineId);

        // Empuja una nueva tabla de simbolos a la pila de tabla de simbolos y
        // establce la tabla de simbolos de la rutina y el codigo intermedio
        routineId.setAttribute(ROUTINE_SYMTAB, symTabStack.push());
        routineId.setAttribute(ROUTINE_ICODE, iCode);

        BlockParser blockParser = new BlockParser(this);

        try {
            Token token = nextToken();

            // Parsea un bloque
            ICodeNode rootNode = blockParser.parse(token, routineId);
            iCode.setRoot(rootNode);
            symTabStack.pop();

            // Busca el punto final
            token = currentToken();
            if (token.getType() != DOT) {
                errorHandler.flag(token, MISSING_PERIOD, this);
            }
            token = currentToken();

            // envia el mensaje de resumen del parser
            float elapsedTime = (System.currentTimeMillis() - startTime) / 1000f;
            sendMessage(new Message(PARSER_SUMMARY, new Number[] {token.getLineNumber(), getErrorCount(), elapsedTime}));
        } catch (java.io.IOException ex) {
            errorHandler.abortTranslation(IO_ERROR, this);
        }
    }

    /*
    Retorna el numero de errores de sintaxis encontrados por el parser
    @return el conteo de errores
     */
    public int getErrorCount() {
        return errorHandler.getErrorCount();
    }

    /*
    Constructor para las subclases
    @param parent, el parser padre
     */
    public PascalParserTD(PascalParserTD parent) {
        super(parent.getScanner());
    }

    /*
    Sincroniza el parser
    @param syncSet, el conjunto de tipos de tokens para sincronizar el parser
    @return el token donde el parser ha sincronizado
    @throws Exception, si ocurrio un error
     */
    public Token synchronize(EnumSet syncSet) throws Exception {
        Token token = currentToken();

        // Si el token actual no esta en el conjunto de sincronizacion,
        // entonces es inesperado y el parser se debe recuperar
        if (!syncSet.contains(token.getType())) {
            // Señala el token inesperado
            errorHandler.flag(token, UNEXPECTED_TOKEN, this);

            // Se recupera al saltar tokens que no
            // estan en el conjunto de sincronizacion
            do {
                token = nextToken();
            } while (!(token instanceof EofToken) && !syncSet.contains(token.getType()));
        }

        return token;
    }
}
