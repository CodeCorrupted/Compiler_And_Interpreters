package wci.intermediate.symtabimpl;

import wci.intermediate.*;

import java.util.ArrayList;

import static wci.intermediate.symtabimpl.DefinitionImpl.FUNCTION;
import static wci.intermediate.symtabimpl.DefinitionImpl.PROCEDURE;
import static wci.intermediate.symtabimpl.RoutineCodeImpl.*;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.CONSTANT_VALUE;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_CODE;
import static wci.intermediate.typeimpl.TypeFormImpl.ENUMERATION;
import static wci.intermediate.typeimpl.TypeFormImpl.SCALAR;
import static wci.intermediate.typeimpl.TypeKeyImpl.ENUMERATION_CONSTANTS;

public class Predefined {
    // tipos predefinidos
    public static TypeSpec integerType;
    public static TypeSpec realType;
    public static TypeSpec booleanType;
    public static TypeSpec charType;
    public static TypeSpec undefinedType;

    // identificadores predefinidos
    public static SymTabEntry integerId;
    public static SymTabEntry realId;
    public static SymTabEntry booleanId;
    public static SymTabEntry charId;
    public static SymTabEntry trueId;
    public static SymTabEntry falseId;

    public static SymTabEntry readId;
    public static SymTabEntry readlnId;
    public static SymTabEntry writeId;
    public static SymTabEntry writelnId;
    public static SymTabEntry absId;
    public static SymTabEntry arctanId;
    public static SymTabEntry chrId;
    public static SymTabEntry cosId;
    public static SymTabEntry eofId;
    public static SymTabEntry eolnId;
    public static SymTabEntry expId;
    public static SymTabEntry lnId;
    public static SymTabEntry oddId;
    public static SymTabEntry ordId;
    public static SymTabEntry predId;
    public static SymTabEntry roundId;
    public static SymTabEntry sinId;
    public static SymTabEntry sqrId;
    public static SymTabEntry sqrtId;
    public static SymTabEntry succId;
    public static SymTabEntry truncId;

    /*
    Inicializa una pila de tablas de simbolos con identificadores predefinidos
    @param symTabStack, la pila de tablas de simbolos a inicializar
     */
    public static void initialize(SymTabStack symTabStack) {
        initializeTypes(symTabStack);
        initializeConstants(symTabStack);
        initializeStandardRoutines(symTabStack);
    }

    /*
    Inicializa los procesos y funciones estandar
    @param symTabStack, la pila de tablas de simbolos a inicializar
     */
    private static void initializeStandardRoutines(SymTabStack symTabStack) {
        readId = enterStandard(symTabStack, PROCEDURE, "read", READ);
        readlnId = enterStandard(symTabStack, PROCEDURE, "readln", READLN);
        writeId = enterStandard(symTabStack, PROCEDURE, "write", WRITE);
        writelnId = enterStandard(symTabStack, PROCEDURE, "writeln", WRITELN);

        absId = enterStandard(symTabStack, FUNCTION, "abs", ABS);
        arctanId = enterStandard(symTabStack, FUNCTION, "arctan", ARCTAN);
        chrId = enterStandard(symTabStack, FUNCTION, "chr", CHR);
        cosId = enterStandard(symTabStack, FUNCTION, "cos", COS);
        eofId = enterStandard(symTabStack, FUNCTION, "eof", EOF);
        eolnId = enterStandard(symTabStack, FUNCTION, "eoln", EOLN);
        expId = enterStandard(symTabStack, FUNCTION, "exp", EXP);
        lnId = enterStandard(symTabStack, FUNCTION, "ln", LN);
        oddId = enterStandard(symTabStack, FUNCTION, "odd", ODD);
        ordId = enterStandard(symTabStack, FUNCTION, "ord", ORD);
        predId = enterStandard(symTabStack, FUNCTION, "pred", PRED);
        roundId = enterStandard(symTabStack, FUNCTION, "round", ROUND);
        sinId = enterStandard(symTabStack, FUNCTION, "sin", SIN);
        sqrId = enterStandard(symTabStack, FUNCTION, "sqr", SQR);
        sqrtId = enterStandard(symTabStack, FUNCTION, "sqrt", SQRT);
        succId = enterStandard(symTabStack, FUNCTION, "succ", SUCC);
        truncId = enterStandard(symTabStack, FUNCTION, "trunc", TRUNC);
    }

    /*
    Ingresa un proceso o funcion estandar en la pila de tablas de simbolos
    @param symTabStack, la pila de tablas de simbolos a inicializar
    @param defn, ya sea PROCEDURE o FUNCTION
    @param name, el nombre del proceso o funcion
     */
    private static SymTabEntry enterStandard(SymTabStack symTabStack, Definition defn, String name, RoutineCode routineCode) {
        SymTabEntry procId = symTabStack.enterLocal(name);
        procId.setDefinition(defn);
        procId.setAttribute(ROUTINE_CODE, routineCode);

        return  procId;
    }

    /*
    Inicializa los tipos predefinidos
    @param symTabStack, la pila de tablas de simbolos a inicializar
     */
    private static void initializeTypes(SymTabStack symTabStack) {
        // Tipo entero
        integerId = symTabStack.enterLocal("integer");
        integerType = TypeFactory.createType(SCALAR);
        integerType.setIdentifier(integerId);
        integerId.setDefinition(DefinitionImpl.TYPE);
        integerId.setTypeSpec(integerType);

        // Tipo real
        realId = symTabStack.enterLocal("real");
        realType = TypeFactory.createType(SCALAR);
        realType.setIdentifier(realId);
        realId.setDefinition(DefinitionImpl.TYPE);
        realId.setTypeSpec(realType);

        // Tipo booleano
        booleanId = symTabStack.enterLocal("boolean");
        booleanType = TypeFactory.createType(ENUMERATION);
        booleanType.setIdentifier(booleanId);
        booleanId.setDefinition(DefinitionImpl.TYPE);
        booleanId.setTypeSpec(booleanType);

        // Tipo char
        charId = symTabStack.enterLocal("char");
        charType = TypeFactory.createType(SCALAR);
        charType.setIdentifier(charId);
        charId.setDefinition(DefinitionImpl.TYPE);
        charId.setTypeSpec(charType);

        // Tipo indefinido
        undefinedType = TypeFactory.createType(SCALAR);
    }

    /*
    Inicializa la constante predefinida
    @param symTabStack, la pila de tablas de simbolos a inicializar
     */
    private static void initializeConstants(SymTabStack symTabStack) {
        // constante de enumeracion booleana falsa.
        falseId = symTabStack.enterLocal("false");
        falseId.setDefinition(DefinitionImpl.ENUMERATION_CONSTANT);
        falseId.setTypeSpec(booleanType);
        falseId.setAttribute(CONSTANT_VALUE, new Integer(0));

        // constante de enumeracion boolean true
        trueId = symTabStack.enterLocal("true");
        trueId.setDefinition(DefinitionImpl.ENUMERATION_CONSTANT);
        trueId.setTypeSpec(booleanType);
        trueId.setAttribute(CONSTANT_VALUE, new Integer(1));

        // agrega falso y verdadero al tipo de enumeracion booleana
        ArrayList<SymTabEntry> constants = new ArrayList<SymTabEntry>();
        constants.add(falseId);
        constants.add(trueId);
        booleanType.setAttribute(ENUMERATION_CONSTANTS, constants);
    }
}
