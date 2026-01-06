package wci.intermediate.typeimpl;

import wci.intermediate.TypeForm;

/*
TypeFormImpl
Formas de tipo para una especificacion de tipo de Pascal
 */

public enum TypeFormImpl implements TypeForm {
    SCALAR, ENUMERATION, SUBRANGE, ARRAY, RECORD;

    public String toString() {
        return super.toString().toLowerCase();
    }
}
