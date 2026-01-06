package wci.intermediate.typeimpl;

import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeForm;
import wci.intermediate.TypeKey;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;

import java.util.HashMap;

import static wci.intermediate.typeimpl.TypeFormImpl.ARRAY;
import static wci.intermediate.typeimpl.TypeFormImpl.SUBRANGE;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

/*
TypeSpecImpl
Una implementacion de especificacion de tipo de Pascal
 */

public class TypeSpecImpl extends HashMap<TypeKey, Object> implements TypeSpec {
    private TypeForm form; // forma de tipo
    private SymTabEntry identifier; // identificador de tipo

    /*
    Constructor
    @param form, la forma de tipo
     */
    public TypeSpecImpl(TypeForm form) {
        this.form = form;
        this.identifier = null;
    }

    /*
    Constructor
    @param value, un valor de cadena de texto
     */
    public TypeSpecImpl(String value) {
        this.form = ARRAY;

        TypeSpec indexType = new TypeSpecImpl(SUBRANGE);
        indexType.setAttribute(SUBRANGE_BASE_TYPE, Predefined.integerType);
        indexType.setAttribute(SUBRANGE_MIN_VALUE, 1);
        indexType.setAttribute(SUBRANGE_MAX_VALUE, value.length());

        setAttribute(ARRAY_INDEX_TYPE, indexType);
        setAttribute(ARRAY_ELEMENT_TYPE, Predefined.charType);
        setAttribute(ARRAY_ELEMENT_COUNT, value.length());
    }

    @Override
    public TypeForm getForm() {
        return this.form;
    }

    @Override
    public void setIdentifier(SymTabEntry identifier) {
        this.identifier = identifier;
    }

    @Override
    public SymTabEntry getIdentifier() {
        return this.identifier;
    }

    /*
        Establece un atributo de la especificacion
        @param key, la key del atributo
        @param value, el valor del atributo
         */
    public void setAttribute(TypeKey key, Object value) {
        this.put(key, value);
    }

    /*
    Obtiene el valor de un atributo de la especificacion
    @param key, la key del atributo
    @return el valor del atributo
     */
    public Object getAttribute(TypeKey key) {
        return this.get(key);
    }

    /*
    @return verdadero si este es un tipo de cadena de texto de Pascal
     */
    public boolean isPascalString() {
        if (form == ARRAY) {
            TypeSpec elmtType = (TypeSpec) getAttribute(ARRAY_ELEMENT_TYPE);
            TypeSpec indexType = (TypeSpec) getAttribute(ARRAY_INDEX_TYPE);

            return (elmtType.baseType() == Predefined.charType) && (indexType.baseType() == Predefined.integerType);
        } else {
            return false;
        }
    }

    /*
    @return el tipo base de este tipo
     */
    public TypeSpec baseType() {
        return (TypeFormImpl) form == SUBRANGE ? (TypeSpec) getAttribute(SUBRANGE_BASE_TYPE) : this;
    }
}
