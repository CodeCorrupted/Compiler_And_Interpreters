package wci.frontend.pascal.parsers;

import wci.frontend.EofToken;
import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.*;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeChecker;

import java.util.EnumSet;
import java.util.HashSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.VALUE;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.*;
import static wci.intermediate.symtabimpl.DefinitionImpl.*;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.CONSTANT_VALUE;
import static wci.intermediate.typeimpl.TypeFormImpl.ENUMERATION;

public class CaseStatementParser extends StatementParser{
    public CaseStatementParser(PascalParserTD parent) {
        super(parent);
    }
    private TypeSpec expressionType;

    // Conjunto de sincronizacion para el comienzo de una constante de opcion de CASE
    private static final EnumSet<PascalTokenType> CONSTANT_START_SET = EnumSet.of(IDENTIFIER, INTEGER, PLUS, MINUS, STRING);

    // Conjunto de sincronizacion para OF
    private static final EnumSet<PascalTokenType> OF_SET = CONSTANT_START_SET.clone();
    static {
        OF_SET.add(OF);
        OF_SET.addAll(StatementParser.STMT_FOLLOW_SET);
    }

    /*
    Parsea una sentencia CASE
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    @Override
    public ICodeNode parse(Token token) throws Exception {
         token = nextToken(); // Consume el CASE

        // Crea un nodo SELECT
        ICodeNode selectNode = ICodeFactory.createICodeNode(SELECT);

        // Parsea la expresion CASE
        // El nodo SELECT adopta el suarbol de expresion com su primer hijo
        ExpressionParser expressionParser = new ExpressionParser(this);
        ICodeNode exprNode = expressionParser.parse(token);
        selectNode.addChild(exprNode);

        // Revision de tipo: el tipo de la expresion CASE debe ser
        // entero, caracter o enumeracion.
        TypeSpec exprType = exprNode.getTypeSpec();
        if (!TypeChecker.isInteger(exprType) && !TypeChecker.isChar(exprType) && (exprType.getForm() != ENUMERATION)) {
            errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
        }
        this.expressionType = exprType;

        // Sincroniza al OF
        token = synchronize(OF_SET);
        if (token.getType() == OF) {
            token = nextToken(); // Consume el OF
        } else {
            errorHandler.flag(token, MISSING_OF, this);
        }

        // Conjunto de constantes de ramas CASE
        HashSet<Object> constantSet = new HashSet<Object>();

        // Cicla para parsear cada rama CASE hasta el token END
        // o el final del archivo fuente
        while (!(token instanceof EofToken) && (token.getType() != END)) {
            // El nodo SELECT adopta el subarbol de la rama CASE
            selectNode.addChild(parseBranch(token, constantSet));

            token = currentToken();
            TokenType tokenType = token.getType();

            // Busca el punto y coma entre las ramas CASE
            if (tokenType == SEMICOLON) {
                token = nextToken(); // Consume el ;
            }
            // Si esta al comienzo de la siguiente constante, entonces no hay punto y coma
            else if (CONSTANT_START_SET.contains(tokenType)) {
                errorHandler.flag(token, MISSING_SEMICOLON, this);
            }
        }

        // Busca el token END
        if (token.getType() == END) {
            token = nextToken(); // Consume el token END
        } else {
            errorHandler.flag(token, MISSING_END, this);
        }

        return selectNode;
    }

    /*
    Parsea una rama CASE
    @param token, el token actual
    @param constantSet, el conjunto de constantes de ramas CASE
    @return el nodo root SELECT_BRANCH del subarbol
    @throws Exception si ocurrio un error
     */
    private ICodeNode parseBranch(Token token, HashSet<Object> constantSet) throws Exception {
        // Crea un nodo SELECT_BRANCH y un nodo SELECT_CONSTANTS.
        // El nodo SELECT_BRANCH adopta el nodo SELECT_CONSTANTS
        // como su primer hijo
        ICodeNode branchNode = ICodeFactory.createICodeNode(SELECT_BRANCH);
        ICodeNode constantsNode = ICodeFactory.createICodeNode(SELECT_CONSTANTS);
        branchNode.addChild(constantsNode);

        // Parsea la lista de constantes de ramas CASE
        // El nodo SELECT_CONSTANTS adopta cada constante
        parseConstantList(token, constantsNode, constantSet);

        // Busca el token :
        token = currentToken();
        if (token.getType() == COLON) {
            token = nextToken(); // consume el :
        } else {
            errorHandler.flag(token, MISSING_COLON, this);
        }

        // Parsea la sentencia de la rama CASE. El nodo SELECT_BRANCH
        // adopta el subarbol de sentencia como su segundo hijo
        StatementParser statementParser = new StatementParser(this);
        branchNode.addChild(statementParser.parse(token));

        return branchNode;
    }

    // Conjunto de sincronizacion para COMMA.
    private static final EnumSet<PascalTokenType> COMMA_SET = CONSTANT_START_SET.clone();
    static {
        COMMA_SET.add(COMMA);
        COMMA_SET.add(COLON);
        COMMA_SET.addAll(StatementParser.STMT_START_SET);
        COMMA_SET.addAll(StatementParser.STMT_FOLLOW_SET);
    }

    /*
    Parsea una lista de constantes de rama CASE
    @param token, el token actual
    @param constantsNode, el nodo SELECT_CONSTANTS padre
    @param constantSet, el conjunto de constantes de ramas CASE
    @throws Exception, si ocurrio un error
     */
    private void parseConstantList(Token token, ICodeNode constantsNode, HashSet<Object> constantSet) throws Exception {
        // Cicla para parsear cada constante
        while (CONSTANT_START_SET.contains(token.getType())) {
            // El nodo de lista de contantes adopta el nodo constante
            constantsNode.addChild(parseConstant(token, constantSet));

            // Sincroniza a la coma entre constantes
            token = synchronize(COMMA_SET);

            // Busca la coma
            if (token.getType() == COMMA) {
                token = nextToken(); // consume la ,
            }
            // Si esta al comienzo de la siguiente constante, entonces falta una coma
            else if (CONSTANT_START_SET.contains(token.getType())) {
                errorHandler.flag(token, MISSING_COMMA, this);
            }
        }
    }

    /*
    Parsea una constante de rama de CASE
    @param token, el token actual
    @param constantSet, el conjunto de constantes de ramas CASE
    @return el nodo de la constante
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseConstant(Token token, HashSet<Object> constantSet) throws Exception {
        TokenType sign = null;
        ICodeNode constantNode = null;

        // Sincroniza al iniciio de una constante
        token = synchronize(CONSTANT_START_SET);
        TokenType tokenType = token.getType();

        // Signo mas o menos?
        if ((tokenType == PLUS) || (tokenType == MINUS)) {
            sign = tokenType;
            token = nextToken(); // consume el signo
        }

        TypeSpec constantType = null;

        // Parsea la constante
        switch ((PascalTokenType) token.getType()) {
            case IDENTIFIER : {
                constantNode = parseIdentifierConstant(token, sign);
                if (constantNode != null) {
                    constantType = constantNode.getTypeSpec();
                }
                break;
            }

            case INTEGER : {
                constantNode = parseIntegerConstant(token.getText(), sign);
                constantType = Predefined.integerType;
                break;
            }

            case STRING: {
                constantNode = parseCharacterConstant(token, (String) token.getValue(), sign);
                constantType = Predefined.charType;
                break;
            }

            default: {
                errorHandler.flag(token, INVALID_CONSTANT, this);
                break;
            }
        }

        // Comprueba la reutilizacion de constantes
        if (constantNode != null) {
            Object value = constantNode.getAttribute(VALUE);

            if (constantSet.contains(value)) {
                errorHandler.flag(token, CASE_CONSTANT_REUSED, this);
            } else {
                constantSet.add(value);
            }
        }

        // Revision de tipo: el tipo de constante debe ser compatible
        // en comparacion con el tipo de expresion de CASE
        if (!TypeChecker.areComparisonCompatible(expressionType, constantType)) {
            errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
        }

        token = nextToken(); // consume la constante

        constantNode.setTypeSpec(constantType);
        return constantNode;
    }

    /*
    Parsea un identificador de una constante CASE
    @param value, la cadena de texto del valor del token actual
    @param sign, el signo, si hay
    @return el nodo de la constante
     */
    private ICodeNode parseIdentifierConstant(Token token, TokenType sign) throws Exception {
        ICodeNode constantNode = null;
        TypeSpec constantType = null;

        // Busca el identificador en la pila de tablas de simbolos
        String name = token.getText().toLowerCase();
        SymTabEntry id = symTabStack.lookup(name);

        // Indefinido
        if (id == null) {
            id = symTabStack.enterLocal(name);
            id.setDefinition(UNDEFINED);
            id.setTypeSpec(Predefined.undefinedType);
            errorHandler.flag(token, IDENTIFIER_UNDEFINED, this);
            return null;
        }

        Definition defnCode = id.getDefinition();

        // Identificador de constante
        if ((defnCode == CONSTANT) || (defnCode == ENUMERATION_CONSTANT)) {
            Object constantValue = id.getAttribute(CONSTANT_VALUE);
            constantType = id.getTypeSpec();

            // Revision de tipo: signo permitido solo para constantes enteras
            if ((sign != null) && !TypeChecker.isInteger(constantType)) {
                errorHandler.flag(token, INVALID_CONSTANT, this);
            }

            constantNode = ICodeFactory.createICodeNode(INTEGER_CONSTANT);
            constantNode.setAttribute(VALUE, constantValue);
        }

        id.appendLineNumber(token.getLineNumber());

        if (constantNode != null) {
            constantNode.setTypeSpec(constantType);
        }

        return constantNode;
    }

    /*
    Parsea una constante de CASE entera
    @param value, la cadena de texto del valor del token actual
    @param sign, el signo, si hay
    @return el nodo de la constante
     */
    private ICodeNode parseIntegerConstant(String value, TokenType sign) {
        ICodeNode constantNode = ICodeFactory.createICodeNode(INTEGER_CONSTANT);
        int intValue = Integer.parseInt(value);

        if (sign == MINUS) {
            intValue = -intValue;
        }

        constantNode.setAttribute(VALUE, intValue);
        return constantNode;
    }

    /*
    Parsea una constante de CASE caracter
    @param token, el token actual
    @param value, la cadena de texto del valor del token
    @param sign, el signo, si hay
    @return el nodo de la constante
     */
    private ICodeNode parseCharacterConstant(Token token, String value, TokenType sign) {
        ICodeNode constantNode = null;

        if (sign != null) {
            errorHandler.flag(token, INVALID_CONSTANT, this);
        } else {
            if (value.length() == 1) {
                constantNode = ICodeFactory.createICodeNode(STRING_CONSTANT);
                constantNode.setAttribute(VALUE, value);
            } else {
                errorHandler.flag(token, INVALID_CONSTANT, this);
            }
        }

        return constantNode;
    }
}
