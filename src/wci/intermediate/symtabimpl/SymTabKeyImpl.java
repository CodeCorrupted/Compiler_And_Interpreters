package wci.intermediate.symtabimpl;

import wci.intermediate.SymTabKey;

/*
SymTabKeyImpl
Las keys de atributos para una entrada de tabla de simbolos
 */

public enum SymTabKeyImpl implements SymTabKey {
    // Constante
    CONSTANT_VALUE,

    // Proceso o funcion
    ROUTINE_ICODE, ROUTINE_SYMTAB, RUTINE_ICODE,
    ROUTINE_PARMS, ROUTINE_ROUTINES,

    // valor de una variable o record
    DATA_VALUE
}
