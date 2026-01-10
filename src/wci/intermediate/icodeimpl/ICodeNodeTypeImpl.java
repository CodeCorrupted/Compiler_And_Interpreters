package wci.intermediate.icodeimpl;

import wci.intermediate.ICodeNodeType;

/*
ICodeNodeTypeImpl
Tipos de nodos del arbol de parseo del codigo intermedio
 */

public enum ICodeNodeTypeImpl implements ICodeNodeType{
    // Estructura del programa
    PROGRAM, PROCEDURE, FUNCTION,

    // Sentencias
    COMPOUND, ASSIGN, LOOP, TEST, CALL, PARAMETERS,
    IF, SELECT, SELECT_BRANCH, SELECT_CONSTANTS, NO_OP,

    // Operadores relacionales
    EQ, NE, LT, LE, GT, GE, NOT,

    // Operadores aditivos
    ADD, SUBSTRACT, OR, NEGATE,

    // Operadores multiplicativos
    MULTIPLY, INTEGER_DIVIDE, FLOAT_DIVIDE, MOD, AND,

    // Operandos
    VARIABLE, SUBSCRIPTS, FIELD,
    INTEGER_CONSTANT, REAL_CONSTANT,
    STRING_CONSTANT, BOOLEAN_CONSTANT,

    // Parametros
    WRITE_PARM,
}
