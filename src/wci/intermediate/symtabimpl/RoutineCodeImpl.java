package wci.intermediate.symtabimpl;

import wci.intermediate.RoutineCode;

public enum RoutineCodeImpl implements RoutineCode {
    DECLARED,
    FORWARD,
    STANDARD,

    // Procesos estandar
    READ, READLN, WRITE, WRITELN,

    // Funciones estandar
    ABS, ARCTAN, CHR, COS, EOF, EOLN, EXP, LN,
    ODD, ORD, PRED, ROUND, SIN, SQR, SQRT, SUCC, TRUNC,
}
