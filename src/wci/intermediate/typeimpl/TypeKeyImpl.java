package wci.intermediate.typeimpl;

import wci.intermediate.TypeKey;

/*
TypeKeyImpl
Las keys de los atributos para una especificacion de tipo Pascal
 */

public enum TypeKeyImpl implements TypeKey {
    // Enumeracion
    ENUMERATION_CONSTANTS,

    // Subrango
    SUBRANGE_BASE_TYPE, SUBRANGE_MIN_VALUE, SUBRANGE_MAX_VALUE,

    // Arreglo
    ARRAY_INDEX_TYPE, ARRAY_ELEMENT_TYPE, ARRAY_ELEMENT_COUNT,

    // Record
    RECORD_SYMTAB
}
