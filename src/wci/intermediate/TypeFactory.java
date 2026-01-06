package wci.intermediate;

import wci.intermediate.typeimpl.TypeSpecImpl;

/*
TypeFactory
Una fabrica para crear especificaciones de tipo
 */

public class TypeFactory {
    /*
    Crea una especificacion de tipo de una forma dada
    @param form, la forma
    @return la especificacion de tipo
     */
    public static TypeSpec createType(TypeForm form) {
        return new TypeSpecImpl(form);
    }

    /*
    Crea una especificacion de tipo cadena de texto
    @param value, el valor de cadena de texto
    @return la especificacion de tipo
     */
    public static TypeSpec createStringType(String value) {
        return new TypeSpecImpl(value);
    }
}
