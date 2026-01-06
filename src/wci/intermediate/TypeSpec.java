package wci.intermediate;

/*
TypeSpec
La interfaz para una especificacion de tipo
 */

public interface TypeSpec {
    /*
    Getter
    @return la forma de tipo
     */
    public TypeForm getForm();

    /*
    Setter
    @param identifier, el identificador de tipo (entrada de tabla de simbolos)
     */
    public void setIdentifier(SymTabEntry identifier);

    /*
    Getter
    @return el identificador de tipo (entrada de tabla de simbolos)
     */
    public SymTabEntry getIdentifier();

    /*
    Establece un atributo de la especificacion
    @param key, la key del atributo
    @param value, el valor del atributo
     */
    public void setAttribute(TypeKey key, Object value);

    /*
    Obtiene el valor de un atributo de la especificacion
    @param key, la key del atributo
    @return el valor del atributo
     */
    public Object getAttribute(TypeKey key);

    /*
    @return verdadero si este es un tipo de cadena de texto de Pascal
     */
    public boolean isPascalString();

    /*
    @return el tipo base de este tipo
     */
    public TypeSpec baseType();
}
