package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.MISSING_DO;
import static wci.frontend.pascal.PascalErrorCode.MISSING_TO_DOWNTO;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.VALUE;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.*;

public class ForStatementParser extends StatementParser{
    public ForStatementParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para TO o DOWNTO
    static final EnumSet<PascalTokenType> TO_DOWNTO_SET = ExpressionParser.EXPR_START_SET.clone();
    static {
        TO_DOWNTO_SET.add(TO);
        TO_DOWNTO_SET.add(DOWNTO);
        TO_DOWNTO_SET.addAll(StatementParser.STMT_FOLLOW_SET);
    }

    // Conjunto de sincronizacion para DO
    private static final EnumSet<PascalTokenType> DO_SET = StatementParser.STMT_START_SET.clone();
    static {
        DO_SET.add(DO);
        DO_SET.addAll(StatementParser.STMT_FOLLOW_SET);
    }

    /*
    Parsea la sentencia FOR
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception si ocurrio un error
     */

    @Override
    public ICodeNode parse(Token token) throws Exception {
        token = nextToken(); // Consume el FOR
        Token targetToken = token;

        // Crea los nodos LOOP, COMPOUND y TEST
        ICodeNode compoundNode = ICodeFactory.createICodeNode(COMPOUND);
        ICodeNode loopNode = ICodeFactory.createICodeNode(LOOP);
        ICodeNode testNode = ICodeFactory.createICodeNode(TEST);

        // Parsea la asignacion inicial embebida
        AssignmentStatementParser assignmentParser = new AssignmentStatementParser(this);
        ICodeNode initAssignNode = assignmentParser.parse(token);

        // Establece el atributo del numero de linea actual
        setLineNumber(initAssignNode, targetToken);

        // El nodo COMPOUND adopta el nodo ASSIGN inicial y el LOOP
        // como su primer y segundo hijo
        compoundNode.addChild(initAssignNode);
        compoundNode.addChild(loopNode);

        // Sincroniza al TO o DOWNTO
        token = synchronize(TO_DOWNTO_SET);
        TokenType direction = token.getType();

        // Busca el TO o DOWNTO
        if ((direction == TO) || (direction == DOWNTO)) {
            token = nextToken(); // consume el TO o DOWNTO
        } else {
            direction = TO;
            errorHandler.flag(token, MISSING_TO_DOWNTO, this);
        }

        // Crea un nodo de operacion relacional: GT para TO o LT para DOWNTO
        ICodeNode relOpNode = ICodeFactory.createICodeNode(direction == TO ? GT : LT);

        // Copia el nodo de VARIABLE de control. El nodo de operador
        // relacional adopta la expresion como su segundo hijo
        ICodeNode controlVarNode = initAssignNode.getChildren().get(0);
        relOpNode.addChild(controlVarNode.copy());

        // Parsea la expresion de terminacion. El nodo de operador relacional
        // adopta la expresion como su segundo hijo
        ExpressionParser expressionParser = new ExpressionParser(this);
        relOpNode.addChild(expressionParser.parse(token));

        // El nodo TEST adopta el nodo de operador relacional como su
        // unico hijo. El nodo LOOP adopta el nodo TEST como su primer hijo
        testNode.addChild(relOpNode);
        loopNode.addChild(testNode);

        // Sincroniza con el DO
        token = synchronize(DO_SET);
        if (token.getType() == DO) {
            token = nextToken(); // Consume el DO
        } else {
            errorHandler.flag(token, MISSING_DO, this);
        }

        // Parsea la sentencia anidada. El nodo LOOP adopta el nodo
        // de sentencia como su segundo hijo
        StatementParser statementParser = new StatementParser(this);
        loopNode.addChild(statementParser.parse(token));

        // Crea una asignacion con una copia de la variable de control
        // para avanzar el valor de la variable
        ICodeNode nextAssignNode = ICodeFactory.createICodeNode(ASSIGN);
        nextAssignNode.addChild(controlVarNode.copy());

        // Crea el nodo de operador aritmetico
        // ADD para TO, SUBSTRACT para DOWNTO
        ICodeNode arithOpNode = ICodeFactory.createICodeNode(direction == TO ? ADD : SUBSTRACT);

        // El nodo de operador adopta una copia de la variable del ciclo
        // como su primer hijo y el valor 1 como su segundo hijo
        arithOpNode.addChild(controlVarNode.copy());
        ICodeNode oneNode = ICodeFactory.createICodeNode(INTEGER_CONSTANT);
        oneNode.setAttribute(VALUE, 1);
        arithOpNode.addChild(oneNode);

        // El siguiente nodo ASSIGN adopta el nodo de operador aritmentico
        // como su segundo hijo. El nodo de ciclo adopta el siguiente
        // nodo ASSIGN como su tercer hijo
        nextAssignNode.addChild(arithOpNode);
        loopNode.addChild(nextAssignNode);

        // Establece el atributo del numero de linea actual
        setLineNumber(nextAssignNode, targetToken);

        return compoundNode;
    }
}
