package wci.frontend.pascal.parsers;

import wci.frontend.*;
import wci.frontend.pascal.*;
import wci.intermediate.*;
import wci.intermediate.symtabimpl.DefinitionImpl;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.LINE;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.NO_OP;
import static wci.intermediate.symtabimpl.DefinitionImpl.UNDEFINED;

public class StatementParser extends PascalParserTD {
    /*
    Constructor
    @param parent, el parser padre
     */
    public StatementParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para comenzar una sentencia
    protected static final EnumSet<PascalTokenType> STMT_START_SET = EnumSet.of(BEGIN, CASE, FOR, PascalTokenType.IF, REPEAT, WHILE, IDENTIFIER, SEMICOLON);

    // Conjunto de sincronizacion para seguir una sentencia
    protected static final EnumSet<PascalTokenType> STMT_FOLLOW_SET = EnumSet.of(SEMICOLON, END, ELSE, UNTIL, DOT);

    /*
    Parsea una sentencia
    sera sobrescrita por las subclases especializadas en parseo de sentencias
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception si ocurrio un error
     */
    public ICodeNode parse(Token token) throws Exception {
        ICodeNode statementNode = null;

        switch ((PascalTokenType) token.getType()) {

            case BEGIN: {
                CompoundStatementParser compoundParser = new CompoundStatementParser(this);
                statementNode = compoundParser.parse(token);
                break;
            }

            // Una sentencia de asignacion comienza con un identificador de variable
            case IDENTIFIER: {
                String name = token.getText().toLowerCase();
                SymTabEntry id = symTabStack.lookup(name);
                Definition idDefn = id != null ? id.getDefinition() : UNDEFINED;

                // Sentencia de asignacion o llamada a proceso
                switch ((DefinitionImpl) idDefn) {

                    case VARIABLE:
                    case VALUE_PARM:
                    case VAR_PARM:
                    case UNDEFINED: {
                        AssignmentStatementParser assignmentParser = new AssignmentStatementParser(this);
                        statementNode = assignmentParser.parse(token);
                        break;
                    }

                    case FUNCTION: {
                        AssignmentStatementParser assignmentParser = new AssignmentStatementParser(this);
                        statementNode =  assignmentParser.parseFunctionNameAssignment(token);
                        break;
                    }

                    case PROCEDURE: {
                        CallParser callParser = new CallParser(this);
                        statementNode = callParser.parse(token);
                        break;
                    }

                    default: {
                        errorHandler.flag(token, UNEXPECTED_TOKEN, this);
                        token = nextToken(); // consume el identificador
                    }
                }

                break;
            }

            case REPEAT: {
                RepeatStatementParser repeatParser = new RepeatStatementParser(this);
                statementNode = repeatParser.parse(token);
                break;
            }

            case WHILE: {
                WhileStatementParser whileParser = new WhileStatementParser(this);
                statementNode = whileParser.parse(token);
                break;
            }

            case FOR: {
                ForStatementParser forParser = new ForStatementParser(this);
                statementNode = forParser.parse(token);
                break;
            }

            case IF: {
                IfStatementParser ifParser = new IfStatementParser(this);
                statementNode = ifParser.parse(token);
                break;
            }

            case CASE: {
                CaseStatementParser caseParser = new CaseStatementParser(this);
                statementNode = caseParser.parse(token);
                break;
            }

            default: {
                statementNode = ICodeFactory.createICodeNode(NO_OP);
                break;
            }
        }

        // Establece el numero de linea actual como un atributo
        setLineNumber(statementNode, token);

        return statementNode;
    }

    /*
    Establce el numero de linea actual como un atributo del nodo de sentencia
    @param node, ICodeNode
    @param token, el token
     */
    protected void setLineNumber(ICodeNode node, Token token) {
        if (node != null) {
            node.setAttribute(LINE, token.getLineNumber());
        }
    }

    /*
    Parsea una lista de sentencias
    @param token, el token actual
    @param parentNode, el nodo padre de la lista de sentencias
    @param terminator, el tipo de token del nodo que finaliza la lista
    @param errorCode, el codigo de error si el token terminator no se encuentra
    @throws Exception, si ocurrio un error
     */
    protected void parseList(Token token, ICodeNode parentNode, PascalTokenType terminator, PascalErrorCode errorCode) throws Exception{
        // Conjunto de sincronizacion para el terminator
        EnumSet<PascalTokenType> terminatorSet = STMT_START_SET.clone();
        terminatorSet.add(terminator);

        // Cicla para parsear cada sentencia hasta el token END
        // o el final del archivo fuente
        while (!(token instanceof EofToken) && (token.getType() != terminator)) {
            // Parsea una sentencia. El nodo padre adopta el nodo de sentencia
            ICodeNode statementNode = parse(token);
            parentNode.addChild(statementNode);

            token = currentToken();
            TokenType tokenType = token.getType();

            // Busca el punto y coma entre sentencias
            if (tokenType == SEMICOLON) {
                token = nextToken(); // Consume el ;
                // Si es el comienzo de la siguiente sentencia
                // entonces falta un punto y coma
            } else if (STMT_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_SEMICOLON, this);
            }

            // Sincroniza al inicio de la siguiente sentencia
            // o al terminator
            token = synchronize(terminatorSet);
        }

        // Busca el token terminator
        if (token.getType() == terminator) {
            token = nextToken(); // consume el token terminator
        } else {
            errorHandler.flag(token, errorCode, this);
        }
    }
}
