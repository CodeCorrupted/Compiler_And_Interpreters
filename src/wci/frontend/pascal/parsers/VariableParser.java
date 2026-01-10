package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.TokenType;
import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.*;
import wci.intermediate.icodeimpl.ICodeNodeTypeImpl;
import wci.intermediate.symtabimpl.DefinitionImpl;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeChecker;
import wci.intermediate.typeimpl.TypeFormImpl;

import java.util.EnumSet;

import static wci.frontend.pascal.PascalErrorCode.*;
import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.SUBSCRIPTS;
import static wci.intermediate.symtabimpl.DefinitionImpl.*;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

public class VariableParser extends StatementParser{
    public VariableParser(PascalParserTD parent) {
        super(parent);
    }

    // Conjunto de sincronizacion para comenzar un subscript o un campo
    private static final EnumSet<PascalTokenType> SUBSCRIPT_FIELD_START_SET = EnumSet.of(LEFT_BRACKET, DOT);

    // Establece a verdadero para parsear el nombre de una funcion
    // como el objetivo de una asignacion
    private boolean isFunctionTarget = false;

    /*
    Parsea el nombre de una funcion como el objetivo de una sentencia de asignacion
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    public ICodeNode parseFunctionNameTarget(Token token) throws Exception {
        isFunctionTarget = true;
        return parse(token);
    }

    /*
    Parsea una variable
    @param token, el token inicial
    @param variableId, la entrada de tabla de simbolos del identificador de variable
    @return el nodo root del arbol de parseo generado
    @throws Exception si ocurrio un error
     */
    public ICodeNode parse(Token token, SymTabEntry variableId) throws Exception {
        // Revisa como esta definida la variable
        Definition defnCode = variableId.getDefinition();
        if (!((defnCode == VARIABLE) || (defnCode == VAR_PARM) || (defnCode == VALUE_PARM) || (isFunctionTarget && (defnCode == DefinitionImpl.FUNCTION)))) {
            errorHandler.flag(token, INVALID_IDENTIFIER_USAGE, this);
        }

        variableId.appendLineNumber(token.getLineNumber());

        ICodeNode variableNode = ICodeFactory.createICodeNode(ICodeNodeTypeImpl.VARIABLE);
        variableNode.setAttribute(ID, variableId);

        token = nextToken(); // consume el identificador
        TypeSpec variableType = variableId.getTypeSpec();

        if (!isFunctionTarget) {
            // Parsea subscripts de arreglo o campos de record
            while (SUBSCRIPT_FIELD_START_SET.contains(token.getType())) {
                ICodeNode subFldNode = token.getType() == LEFT_BRACKET ? parseSubscripts(variableType) : parseField(variableType);
                token = currentToken();

                // Actualiza el tipo de la variable
                // El nodo variable adopta el nodo SUBSCRIPT o FIELD
                variableType = subFldNode.getTypeSpec();
                variableNode.addChild(subFldNode);
            }
        }

        variableNode.setTypeSpec(variableType);
        return variableNode;
    }

    /*
    Parsea una variable
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception si ocurrio un error
     */

    @Override
    public ICodeNode parse(Token token) throws Exception {
        // Busca el identificador en la pila de tablas de simbolos
        String name = token.getText().toLowerCase();
        SymTabEntry variableId = symTabStack.lookup(name);

        // Si no se encontro, señala el error e ingresa el identificador
        // como un identificador indefinido con un tipo indefinido
        if (variableId == null) {
            errorHandler.flag(token, IDENTIFIER_UNDEFINED, this);
            variableId = symTabStack.enterLocal(name);
            variableId.setDefinition(UNDEFINED);
            variableId.setTypeSpec(Predefined.undefinedType);
        }

        return parse(token, variableId);
    }

    // Conjunto de sincronizacion para el token ]
    private static final EnumSet<PascalTokenType> RIGHT_BRACKET_SET = EnumSet.of(RIGHT_BRACKET, EQUALS, SEMICOLON);

    /*
    Parsea un conjunto de expresiones sub-scripts separadas por coma
    @param variableType, el tipo de la variable arreglo
    @return el nodo root del arbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseSubscripts(TypeSpec variableType) throws Exception {
        Token token;
        ExpressionParser expressionParser = new ExpressionParser(this);

        // Crea un nodo SUBSCRIPTS
        ICodeNode subscriptsNode = ICodeFactory.createICodeNode(SUBSCRIPTS);

        do {
            token = nextToken(); // consume el token [ o ,

            // La variable actual es un arreglo
            if (variableType.getForm() == TypeFormImpl.ARRAY) {
                // Parsea la expresion subscript
                ICodeNode exprNode = expressionParser.parse(token);
                TypeSpec exprType = exprNode != null ? exprNode.getTypeSpec() : Predefined.undefinedType;

                // El tipo de la expresion subscript debe ser compatible
                // en asignacion con el tipo de indice de arreglo
                TypeSpec indexType = (TypeSpec) variableType.getAttribute(ARRAY_INDEX_TYPE);
                if (!TypeChecker.areAssignmentCompatible(indexType, exprType)) {
                    errorHandler.flag(token, INCOMPATIBLE_TYPES, this);
                }

                // El nodo SUBSCRIPTS adopta el arbol de expresion subscript
                subscriptsNode.addChild(exprNode);

                // Actualiza el tipo de la variable
                variableType = (TypeSpec) variableType.getAttribute(ARRAY_ELEMENT_TYPE);
            }
            // No es un tipo arreglo
            else {
                errorHandler.flag(token, TOO_MANY_SUBSCRIPTS, this);
                expressionParser.parse(token);
            }

            token = currentToken();
        } while (token.getType() == COMMA);

        // sincroniza al token ]
        token = synchronize(RIGHT_BRACKET_SET);
        if (token.getType() == RIGHT_BRACKET) {
            token = nextToken(); // consume el ]
        } else {
            errorHandler.flag(token, MISSING_RIGHT_BRACKET, this);
        }

        subscriptsNode.setTypeSpec(variableType);
        return subscriptsNode;
    }

    /*
    Parsea un campo de record
    @param variableType, el tipo de la variable de record
    @return el nodo root del arbol de parseo generado
    @throws Exception, si ocurrio un error
     */
    private ICodeNode parseField(TypeSpec variableType) throws Exception {
        // Crea un nodo FIELD
        ICodeNode fieldNode = ICodeFactory.createICodeNode(ICodeNodeTypeImpl.FIELD);

        Token token = nextToken(); // consume el token .
        TokenType tokenType = token.getType();
        TypeForm variableForm = variableType.getForm();

        if ((tokenType == IDENTIFIER) && (variableForm == TypeFormImpl.RECORD)) {
            SymTab symTab = (SymTab) variableType.getAttribute(RECORD_SYMTAB);
            String fieldName = token.getText().toLowerCase();
            SymTabEntry fieldId = symTab.lookup(fieldName);

            if(fieldId != null) {
                variableType = fieldId.getTypeSpec();
                fieldId.appendLineNumber(token.getLineNumber());

                // Establece el nombre del identificador del campo
                fieldNode.setAttribute(ID, fieldId);
            } else {
                errorHandler.flag(token, INVALID_FIELD, this);
            }
        } else {
            errorHandler.flag(token, INVALID_FIELD, this);
        }

        token = nextToken(); // consume el identificador de campo

        fieldNode.setTypeSpec(variableType);
        return fieldNode;
    }
}
