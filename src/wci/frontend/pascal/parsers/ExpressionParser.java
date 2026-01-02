package wci.frontend.pascal.parsers;

import wci.frontend.Token;

import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.ICodeNodeType;
import wci.intermediate.SymTabEntry;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.VALUE;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.*;

import java.util.EnumSet;
import java.util.HashMap;

public class ExpressionParser extends StatementParser{
    // Conjunto de sincronizacion para el comienzo de una expresion
    static final EnumSet<PascalTokenType> EXPR_START_SET = EnumSet.of(PLUS, MINUS, IDENTIFIER, INTEGER, REAL, STRING, PascalTokenType.NOT, LEFT_PAREN);

    public ExpressionParser(PascalParserTD parent) {
        super(parent);
    }

    /*
        Parsea una expresion
        @param token, el token inicial
        @return el nodo root del arbol de parseo generado
        @throws Exception, si ocurrio un error
         */
    public ICodeNode parse(Token token) throws Exception {
        return parseExpression(token);
    }

    // Conjunto de operadores relacionales
    private static final EnumSet<PascalTokenType> REL_OPS = EnumSet.of(EQUALS, NOT_EQUALS, LESS_THAN, LESS_EQUALS, GREATER_THAN, GREATER_EQUALS);

    // Mapeo de tokens de operadores relacionales a tipos de nodos
    private static final HashMap<PascalTokenType, ICodeNodeType> REL_OPS_MAP = new HashMap<PascalTokenType, ICodeNodeType>();
    static {
        REL_OPS_MAP.put(EQUALS, EQ);
        REL_OPS_MAP.put(NOT_EQUALS, NE);
        REL_OPS_MAP.put(LESS_THAN, LT);
        REL_OPS_MAP.put(LESS_EQUALS, LE);
        REL_OPS_MAP.put(GREATER_THAN, GT);
        REL_OPS_MAP.put(GREATER_EQUALS, GE);
    }

    /*
    Parsea una expresion
    @param token, el token inicial
    @return el root del subarbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseExpression(Token token) throws Exception {
        // Parsea una expresion simple y hace el root de su arbol
        // el nodo root
        ICodeNode rootNode = parseSimpleExpression(token);

        token = currentToken();
        TokenType tokenType = token.getType();

        // Busca un operador relacional
        if (REL_OPS.contains(tokenType)) {
            // Crea un nuevo nodo operador y adopta al arbol actual
            // como su primer hijo
            ICodeNodeType nodeType = REL_OPS_MAP.get(tokenType);
            ICodeNode opNode = ICodeFactory.createICodeNode(nodeType);
            opNode.addChild(rootNode);

            token = nextToken(); // consume el operador

            // Parsea la segunda expresion simple. El nodo operador
            // adopta el arbol de la expresion simple como su segundo
            // hijo
            opNode.addChild(parseSimpleExpression(token));

            // El nodo operador se vuelve el nuevo nodo root
            rootNode = opNode;
        }

        return rootNode;
    }

    // Conjunto de operadores aditivos
    private static final EnumSet<PascalTokenType> ADD_OPS = EnumSet.of(PLUS, MINUS, PascalTokenType.OR);

    // Map de tokens de operadores aditivos para tipos de nodos
    private static final HashMap<PascalTokenType, ICodeNodeTypeImpl> ADD_OPS_OPS_MAP = new HashMap<PascalTokenType, ICodeNodeTypeImpl>();
    static {
        ADD_OPS_OPS_MAP.put(PLUS, ADD);
        ADD_OPS_OPS_MAP.put(MINUS, SUBSTRACT);
        ADD_OPS_OPS_MAP.put(PascalTokenType.OR, ICodeNodeTypeImpl.OR);
    }

    /*
    Parsea una expresion simple
    @param token, el token inicial
    @return el root del subarbol de parseo generado
    @throws Exception si ocurrio un error
     */
    private ICodeNode parseSimpleExpression(Token token) throws Exception {
        TokenType signType = null; // tipo de signo (si hay alguno)

        // Busca un signo + o -
        TokenType tokenType = token.getType();
        if ((tokenType == PLUS) || (tokenType == MINUS)) {
            signType = tokenType;
            token = nextToken(); // consume el + o -
        }

        // Parsea un termino y lo hace el root de su arbol
        // el nodo root
        ICodeNode rootNode = parseTerm(token);

        // Habia un signo -?
        if (signType == MINUS) {
            // Crea un nodo NEGATE y adopta al arbol actual
            // como su hijo. El nodo NEGATE se vuelve el nuevo nodo root
            ICodeNode negateNode = ICodeFactory.createICodeNode(NEGATE);
            negateNode.addChild(rootNode);
            rootNode = negateNode;
        }

        token = currentToken();
        tokenType = token.getType();

        // Cicla sobre los operadores aditivos
        while (ADD_OPS.contains(tokenType)) {
            // Crea un nuevo nodo operador y adopta al arbol actual
            // como su primer hijo
            ICodeNodeType nodeType = ADD_OPS_OPS_MAP.get(tokenType);
            ICodeNode opNode = ICodeFactory.createICodeNode(nodeType);
            opNode.addChild(rootNode);

            token = nextToken(); // consume el operador

            // Parsea otro termino. El nodo operador adopta
            // el arbol del termino como su segundo hijo
            opNode.addChild(parseTerm(token));

            // El nodo operador se vuelve el nuevo nodo root
            rootNode = opNode;

            token = currentToken();
            tokenType = token.getType();
        }

        return rootNode;
    }

    // Conjunto de operadores multiplicativos
    private static final EnumSet<PascalTokenType> MULT_OPS = EnumSet.of(STAR, SLASH, DIV, PascalTokenType.MOD, PascalTokenType.AND);

    // Map de tokens de operadores multiplicativos para tipos de nodos
    private static final HashMap<PascalTokenType, ICodeNodeType> MULT_OPS_OPS_MAP = new HashMap<PascalTokenType, ICodeNodeType>();
    static {
        MULT_OPS_OPS_MAP.put(STAR, MULTIPLY);
        MULT_OPS_OPS_MAP.put(SLASH, FLOAT_DIVIDE);
        MULT_OPS_OPS_MAP.put(DIV, INTEGER_DIVIDE);
        MULT_OPS_OPS_MAP.put(PascalTokenType.MOD, ICodeNodeTypeImpl.MOD);
        MULT_OPS_OPS_MAP.put(PascalTokenType.AND, ICodeNodeTypeImpl.AND);
    }

    /*
    Parsea un termino
    @param token, el token inicial
    @return el root del subarbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseTerm(Token token) throws Exception {
        // Parsea un factor y hace su nodo el nodo root
        ICodeNode rootNode = parseFactor(token);

        token = currentToken();
        TokenType tokenType = token.getType();

        // Cicla sobre los operadores multiplicativos
        while (MULT_OPS.contains(tokenType)) {
            // Crea un nuevo nodo operador y adopta el arbol actual
            // como su primer hijo
            ICodeNodeType nodeType = MULT_OPS_OPS_MAP.get(tokenType);
            ICodeNode opNode = ICodeFactory.createICodeNode(nodeType);
            opNode.addChild(rootNode);

            token = nextToken(); // coinsume el operador

            // Parsea otro factor. El nodo operador adopta
            // el arbol del termino como su segundo hijo
            opNode.addChild(parseFactor(token));

            // El nodo operador se vuelve el nuevo nodo root
            rootNode = opNode;

            token = currentToken();
            tokenType = token.getType();
        }

        return rootNode;
    }

    /*
    Parsea un factor
    @param token, el token inicial
    @return el root del subarbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseFactor(Token token) throws Exception {
        TokenType tokenType = token.getType();
        ICodeNode rootNode = null;

        switch ((PascalTokenType) tokenType) {

            case IDENTIFIER : {
                // Busca el identificador en la pila de tabla de simbolos
                // Señala al identificador como indefinido si no se encontro
                String name = token.getText().toLowerCase();
                SymTabEntry id = symTabStack.lookup(name);
                if (id == null) {
                    errorHandler.flag(token, IDENTIFIER_UNDEFINED, this);
                    id = symTabStack.enterLocal(name);
                }

                rootNode = ICodeFactory.createICodeNode(VARIABLE);
                rootNode.setAttribute(ID, id);
                id.appendLineNumber(token.getLineNumber());

                token = nextToken(); // consume el identificador
                break;
            }

            case INTEGER: {
                // Crea un nodo INTEGER_CONSTANT como el nodo root
                rootNode = ICodeFactory.createICodeNode(INTEGER_CONSTANT);
                rootNode.setAttribute(VALUE, token.getValue());

                token = nextToken(); // Consume el entero
                break;
            }

            case REAL: {
                // Crea un nodo REAL_CONSTANT como el nodo root
                rootNode = ICodeFactory.createICodeNode(REAL_CONSTANT);
                rootNode.setAttribute(VALUE, token.getValue());

                token = nextToken(); // consume el real
                break;
            }

            case STRING: {
                String value = (String) token.getValue();

                // Crea un nodo STRING_CONSTANT como el nodo root
                rootNode = ICodeFactory.createICodeNode(STRING_CONSTANT);
                rootNode.setAttribute(VALUE, value);

                token = nextToken(); // Consume la cadena de texto
                break;
            }

            case NOT: {
                token = nextToken(); // consume el NOT

                // Crea un nodo NOT como el nodo root
                rootNode = ICodeFactory.createICodeNode(ICodeNodeTypeImpl.NOT);

                // Parsea el factor. El nodo NOT adopta el
                // nodo factor como su hijo
                rootNode.addChild(parseFactor(token));

                break;
            }

            case LEFT_PAREN: {
                token = nextToken(); // Consume el (

                // Parsea una expresión y hace a su nodo el nodo root
                rootNode = parseExpression(token);

                // Busca el token )
                token = currentToken();
                if (token.getType() == RIGHT_PAREN) {
                    token = nextToken(); // consume el )
                } else {
                    errorHandler.flag(token, MISSING_RIGHT_PAREN, this);
                }

                break;
            }

            default: {
                errorHandler.flag(token, UNEXPECTED_TOKEN, this);
                break;
            }
        }
        return rootNode;
    }
}
