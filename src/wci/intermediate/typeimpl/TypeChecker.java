package wci.intermediate.typeimpl;

import wci.intermediate.TypeForm;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;

import static wci.intermediate.typeimpl.TypeFormImpl.ENUMERATION;
import static wci.intermediate.typeimpl.TypeFormImpl.SCALAR;

public class TypeChecker {
    /*
    Revisa si una especificacion de tipo es entera
    @param type, la especificacion de tipo a revisar
    @return verdadero si es entero, sino falso
     */
    public static boolean isInteger(TypeSpec type) {
        return (type != null) && (type.baseType() == Predefined.integerType);
    }

    /*
    Revisa si ambas especificaciones de tipo son enteras.
    @param type1, la primera especificacion de tipo a revisar
    @param type2, la segunda especificacion de tipo a revisar
    @return verdadero si ambos son enteros, sino falso
     */
    public static boolean areBothInteger(TypeSpec type1, TypeSpec type2) {
        return isInteger(type1) && isInteger(type2);
    }

    /*
    Revisa si una especificacion de tipo es real
    @param type, la especificacion de tipo a revisar
    @return verdadero si es real, sino falso
     */
    public static boolean isReal(TypeSpec type) {
        return (type != null) && (type.baseType() == Predefined.realType);
    }

    /*
    Revisa si una especificacion de tipo es real o entera
    @param type, la especificacion de tipo a revisar
    @return verdadero si es entero o real, sino falso
     */
    public static boolean isIntegerOrReal(TypeSpec type) {
        return isInteger(type) || isReal(type);
    }

    /*
    Revisa si al menos una de las dos especificaciones de tipos es real.
    @param type1, la primera especificacion de tipo a revisar
    @param type2, la segunda especificacion de tipo a revisar
    @return verdadero si al menos uno es real, sino falso
     */
    public static boolean isAtLeastOneReal(TypeSpec type1, TypeSpec type2) {
        return (isReal(type1) && isReal(type2)) || (isReal(type1) && isInteger(type2)) || (isInteger(type1) && isReal(type2));
    }

    /*
    Revisa si una especificacion de tipo es booleana
    @param type, la especificacion de tipo a revisar
    @return verdadero si es booleana, sino falso
     */
    public static boolean isBoolean(TypeSpec type) {
        return (type != null) && (type.baseType() == Predefined.booleanType);
    }

    /*
    Revisa si ambas especificaciones de tipos son booleanas
    @param type1, la primera especificacion de tipo a revisar
    @param type2, la segunda especificacion de tipo a revisar
    @return verdadero si ambas son booleanas, sino false
     */
    public static boolean areBothBoolean(TypeSpec type1, TypeSpec type2) {
        return isBoolean(type1) && isBoolean(type2);
    }

    /*
    Revisa si una especificacion de tipo es char
    @param type, la especificacion de tipo a revisar
    @return verdadero si es char, sino falso
     */
    public static boolean isChar(TypeSpec type) {
        return (type != null) && (type.baseType() == Predefined.charType);
    }

    /*
    Revisa si dos especificaciones de tipo son asignaciones compatibles
    @param targetType, la especificacion de tipo objetivo
    @param valueType, la especificacion de tipo del valor
    @return verdadero si el valor puede ser asignado al objetivo, sino falso
     */
    public static boolean areAssignmentCompatible(TypeSpec targetType, TypeSpec valueType) {
        if ((targetType == null) || (valueType == null)) {
            return false;
        }

        targetType = targetType.baseType();
        valueType = valueType.baseType();

        boolean compatible = false;

        // Tipos identicos
        if (targetType == valueType) {
            compatible = true;
        }

        // Real := entero
        else if (isReal(targetType) && isInteger(valueType)) {
            compatible = true;
        }

        // Cadena de texto
        else {
            compatible = targetType.isPascalString() && valueType.isPascalString();
        }

        return compatible;
    }

    /*
    Revisa si dos especificaciones de tipo son comparables
    @param type1, la primera especificacion de tipo a revisar
    @param type2, la segunda especificacion de tipo a revisar
    @return verdadero si los tipos se pueden comparar entre ellos, sino falso
     */
    public static boolean areComparisonCompatible(TypeSpec type1, TypeSpec type2) {
        if ((type1 == null) || (type2 == null)) {
            return false;
        }

        type1 = type1.baseType();
        type2 = type2.baseType();
        TypeForm form = type1.getForm();

        boolean compatible = false;

        // Dos tipos de enumeracion o escalares identicos
        if ((type1 == type2) && ((form == SCALAR) || (form == ENUMERATION))) {
            compatible = true;
        }

        // Un entero y un real
        else if (isAtLeastOneReal(type1, type2)) {
            compatible = true;
        }

        // Dos cadenas
        else {
            compatible = type2.isPascalString() && type2.isPascalString();
        }

        return compatible;
    }
}
