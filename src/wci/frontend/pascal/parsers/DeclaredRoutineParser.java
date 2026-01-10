package wci.frontend.pascal.parsers;

import wci.frontend.Scanner;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.*;
import wci.intermediate.symtabimpl.DefinitionImpl;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeFormImpl;

import java.util.ArrayList;
import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.*;
import static wci.intermediate.symtabimpl.RoutineCodeImpl.DECLARED;
import static wci.intermediate.symtabimpl.RoutineCodeImpl.FORWARD;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.*;

public class DeclaredRoutineParser extends DeclarationsParser{
    public DeclaredRoutineParser(PascalParserTD parent) {
        super(parent);
    }

    public DeclaredRoutineParser(Scanner scanner) {
        super(scanner);
    }

    private static int dummyCounter = 0; // contador para nombres de rutinas tontos
    private SymTabEntry parentId; // entrada del nombre de la rutina padre

    /*
    Parsea una declaracion de subrutina estandar
    @param token, el token inicial
    @param parentId, la entrada de tabla de simbolos del nombre de la rutina padre
    @return la entrada de tabla de simbolos del nombre de la rutina declarada
    @throws Exception, si ocurrio un error
     */

    @Override
    public SymTabEntry parse(Token token, SymTabEntry parentId) throws Exception {
        Definition routineDefn = null;
        String dummyName = null;
        SymTabEntry routineId = null;
        TokenType routineType = token.getType();

        // Inicializar
        switch ((PascalTokenType) routineType) {

            case PROGRAM: {
                token = nextToken(); // consume PROGRAM
                routineDefn = DefinitionImpl.PROGRAM;
                dummyName = "DummyPrgramName".toLowerCase();
                break;
            }

            case PROCEDURE: {
                token = nextToken(); // Consume PROCEDURE
                routineDefn = DefinitionImpl.PROCEDURE;
                dummyName = "DummyProcedureName_".toLowerCase() + String.format("%03d", dummyCounter);
                break;
            }

            case FUNCTION: {
                token = nextToken(); // Consume FUNCTION
                routineDefn = DefinitionImpl.FUNCTION;
                dummyName = "DummyFunctionName_".toLowerCase() + String.format("%03d", ++dummyCounter);
                break;
            }

            default: {
                routineDefn = DefinitionImpl.PROGRAM;
                dummyName = "DummyProgramName".toLowerCase();
                break;
            }
        }

        // Parsea el nombre de la rutina
        routineId = parseRoutineName(token, dummyName);
        routineId.setDefinition(routineDefn);

        token = currentToken();

        // Crea nuevo codigo intermedio para la rutina
        ICode iCode = ICodeFactory.createICode();
        routineId.setAttribute(ROUTINE_ICODE, iCode);
        routineId.setAttribute(ROUTINE_ROUTINES, new ArrayList<SymTabEntry>());

        // Empuja la nueva tabla de simbolos de la rutina en la pila
        // Si fue saltado (forwarded), empuja su tabla de simbolos existente
        if (routineId.getAttribute(ROUTINE_CODE) == FORWARD) {
            SymTab symTab = (SymTab) routineId.getAttribute(ROUTINE_SYMTAB);
            symTabStack.push(symTab);
        } else {
            routineId.setAttribute(ROUTINE_SYMTAB, symTabStack.push());
        }

        // Programa: Establece el identificador del programa en la pila de tablas de simbolos
        if (routineDefn == DefinitionImpl.PROGRAM) {
            symTabStack.setProgramId(routineId);
        }

        // Proceso o funcion no saltado (non-forwarded): Agrega
        // a la lista de rutinas del padre
        else if (routineId.getAttribute(ROUTINE_CODE) != FORWARD) {
            ArrayList<SymTabEntry> subroutines = (ArrayList<SymTabEntry>) parentId.getAttribute(ROUTINE_ROUTINES);
            subroutines.add(routineId);
        }

        // Si la rutina fue saltada, no deberia haber ningun
        // parametro formal o tipo de retorno de la funcion
        // Pero los parsea de todas formas si estan aqui
        if (routineId.getAttribute(ROUTINE_CODE) == FORWARD) {
            if (token.getType() != SEMICOLON) {
                errorHandler.flag(token, ALREADY_FORWARDED, this);
                parseHeader(token, routineId);
            }
        }

        // Parsea los parametros formales de la rutina y el tipo de retorno de la funcion
        else {
            parseHeader(token, routineId);
        }

        // Busca el punto y coma
        token = currentToken();
        if(token.getType() == SEMICOLON) {
            do {
                token = nextToken(); // Consume los ;
            } while (token.getType() == SEMICOLON);
        } else {
            errorHandler.flag(token, MISSING_SEMICOLON, this);
        }

        // Parsea el bloque de la rutina o la declaracion forward
        if ((token.getType() == IDENTIFIER) && (token.getText().equalsIgnoreCase("forward"))) {
            token = nextToken(); // consume el forward
            routineId.setAttribute(ROUTINE_CODE, FORWARD);
        } else {
            routineId.setAttribute(ROUTINE_CODE, DECLARED);

            BlockParser blockParser = new BlockParser(this);
            ICodeNode rootNode = blockParser.parse(token, routineId);
            iCode.setRoot(rootNode);
        }

        // Saca la taba de simbolos de la rutina de la pila
        symTabStack.pop();

        return routineId;
    }

    /*
    Parsea un nombre de la rutina
    @param token, el token actual
    @param routineDefn, como la rutina esta definida
    @param dummyName, un nombre tonto en caso de problemas de parseo
    @throws Exception, si ocurrio un error
    @return la entrada de tabla de simbolos del nombre de la rutina declarado
     */
    private SymTabEntry parseRoutineName(Token token, String dummyName) throws Exception {
        SymTabEntry routineId = null;

        // Parsea el identificador de nombre de rutina
        if (token.getType() == IDENTIFIER) {
            String routineName = token.getText().toLowerCase();
            routineId = symTabStack.lookupLocal(routineName);

            // Aun no definido localmente: lo ingresa en la tabla de simbolos local
            if (routineId == null) {
                routineId = symTabStack.enterLocal(routineName);
            }

            // Si ya esta definido, deberia ser una definicion forward
            else if (routineId.getAttribute(ROUTINE_CODE) != FORWARD) {
                routineId = null;
                errorHandler.flag(token, IDENTIFIER_REDEFINED, this);
            }

            token = nextToken(); // consume el identificador de nombre de rutina
        } else  {
            errorHandler.flag(token, MISSING_IDENTIFIER, this);
        }

        // Si es necesario, crea una entrada de tabla de simbolos de nombre de rutina tonto
        if (routineId == null) {
            routineId = symTabStack.enterLocal(dummyName);
        }

        return routineId;
    }

    /*
    Parsea una lista de parametros formales de una rutina y tipo de retorno de funcion
    @param token, el token actual
    @param routineId, la entrada de tabla de simbolos del nombre de rutina declarado
    @throws Exception si ocurrio un error
     */
    private void parseHeader(Token token, SymTabEntry routineId) throws Exception {
        // Parsea los parametros formal de la rutina
        parseFormalParameters(token, routineId);
        token = currentToken();

        // Si esta es una funcion, parsea y establece su tipo de retorno
        if (routineId.getDefinition() == DefinitionImpl.FUNCTION) {
            VariableDeclarationsParser variableDeclarationsParser = new VariableDeclarationsParser(this);
            variableDeclarationsParser.setDefinition(DefinitionImpl.FUNCTION);
            TypeSpec type = variableDeclarationsParser.parseTypeSpec(token);

            token = currentToken();

            // El tipo de retorno no puede ser un arreglo o record
            if (type != null) {
                TypeForm form = type.getForm();
                if ((form == TypeFormImpl.ARRAY) || (form == TypeFormImpl.RECORD)) {
                    errorHandler.flag(token, INVALID_TYPE, this);
                }
            }

            // Falta el tipo de retorno
            else {
                type = Predefined.undefinedType;
            }

            routineId.setTypeSpec(type);
            token = currentToken();
        }
    }

    // Conjunto de sincronizacion para una sublista de parametros formales
    private static final EnumSet<PascalTokenType> PARAMETER_SET = DeclarationsParser.DECLARATIONS_START_SET.clone();
    static {
        PARAMETER_SET.add(VAR);
        PARAMETER_SET.add(IDENTIFIER);
        PARAMETER_SET.add(RIGHT_PAREN);
    }

    // Conjunto de sincronizacion para el parentesis izquierdo de apertura
    private static final EnumSet<PascalTokenType> LEFT_PAREN_SET = DeclarationsParser.DECLARATIONS_START_SET.clone();
    static {
        LEFT_PAREN_SET.add(LEFT_PAREN);
        LEFT_PAREN_SET.add(SEMICOLON);
        LEFT_PAREN_SET.add(COLON);
    }

    // Conjunto de sincronizacion para el parentesis derecho de cierre
    private static final EnumSet<PascalTokenType> RIGHT_PAREN_SET = LEFT_PAREN_SET.clone();
    static {
        RIGHT_PAREN_SET.remove(LEFT_PAREN);
        RIGHT_PAREN_SET.add(RIGHT_PAREN);
    }

    /*
    Parsea una lista de parametros formales de la rutina
    @param token, el token actual
    @param routineId, la entrada de tabla de simbolos del nombre de rutina declarado
    @throws Exception, si ocurrio un error
     */
    protected void parseFormalParameters(Token token, SymTabEntry routineId) throws Exception {
        // Parsea los parametros formales si hay un parentesis izquierdo de apertura
        token = synchronize(LEFT_PAREN_SET);
        if (token.getType() == LEFT_PAREN) {
            token = nextToken(); // consume el token (

            ArrayList<SymTabEntry> parms = new ArrayList<SymTabEntry>();

            token = synchronize(PARAMETER_SET);
            TokenType tokenType = token.getType();

            // Cicla para parsear sublistas de declaraciones de parametros formales
            while ((tokenType == IDENTIFIER) || (tokenType == VAR)) {
                parms.addAll(parseParmSublist(token, routineId));
                token = currentToken();
                tokenType = token.getType();
            }

            // Parentesis derecho de cierre
            if (token.getType() == RIGHT_PAREN) {
                token = nextToken(); // Consume )
            } else {
                errorHandler.flag(token, MISSING_RIGHT_PAREN, this);
            }

            routineId.setAttribute(ROUTINE_PARMS, parms);
        }
    }

    // Conjunto de sincronizacion para lo que sigue a un identificador de parametro formal
    private static final EnumSet<PascalTokenType> PARAMETER_FOLLOW_SET = EnumSet.of(COLON, RIGHT_PAREN, SEMICOLON);
    static {
        PARAMETER_FOLLOW_SET.addAll(DeclarationsParser.DECLARATIONS_START_SET);
    }

    // Consjunto de sincronizacion para el token ,
    private static final EnumSet<PascalTokenType> COMMA_SET = EnumSet.of(COMMA, COLON, IDENTIFIER, RIGHT_PAREN, SEMICOLON);
    static {
        COMMA_SET.addAll(DeclarationsParser.DECLARATIONS_START_SET);
    }

    /*
    Parsea una sublista de declaraciones de parametros formales
    @param token, el token actual
    @param routineId, la entrada de tabla de simbolos del nombre de rutina declarado
    @return la sublista de entradas de tabla de simbolos para los identificadores de parametros
    @throws Exception si ocurrio un error
     */
    private ArrayList<SymTabEntry> parseParmSublist(Token token, SymTabEntry routineId) throws Exception {
        boolean isProgram = routineId.getDefinition() == DefinitionImpl.PROGRAM;
        Definition parmDefn = isProgram ? PROGRAM_PARM : null;
        TokenType tokenType = token.getType();

        // VAR o valor de parametro?
        if (tokenType == VAR) {
            if (!isProgram) {
                parmDefn = VAR_PARM;
            } else {
                errorHandler.flag(token, INVALID_VAR_PARM, this);
            }

            token = nextToken(); // consume VAR
        } else if (!isProgram) {
            parmDefn = VALUE_PARM;
        }

        // Parsea la sublista de parametros y su especificacion de tipo
        VariableDeclarationsParser variableDeclarationsParser = new VariableDeclarationsParser(this);
        variableDeclarationsParser.setDefinition(parmDefn);
        ArrayList<SymTabEntry> sublist = variableDeclarationsParser.parseIdentifierSublist(token, PARAMETER_FOLLOW_SET, COMMA_SET);

        token = currentToken();
        tokenType = token.getType();

        if(!isProgram) {
            // Busca uno o mas punto y comas luego de una sublista
            if (tokenType == SEMICOLON) {
                while (token.getType() == SEMICOLON) {
                    token = nextToken(); // consume los ;
                }
            }

            // Si esta al inicio de la siguiente sublis, entonces falta un punto y coma
            else if (VariableDeclarationsParser.NEXT_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_SEMICOLON, this);
            }

            token = synchronize(PARAMETER_SET);
        }

        return sublist;
    }
}
