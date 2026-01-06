package wci.intermediate;

import java.util.ArrayList;

/*
SymTabEntry
La interfaz para una entrada en la tabla de simbolos
 */

public interface SymTabEntry {
    /*
    Getter
    @return el nombre de la entrada
     */
    public String getName();

    /*
    Getter
    @return la tabla de simbolos que contiene
    esta entrada
     */
    public SymTab getSymTab();

    /*
    Agrega un numero de linea fuente a la entrada
    @param lineNumber, el numero de linea a agregar.
     */
    public void appendLineNumber(int lineNumber);

    /*
    Getter
    @return la lista de numeros de linea fuente
     */
    public ArrayList<Integer> getLineNumbers();

    /*
    Establece un atributo de la entrada
    @param key, la key del atributo
    @param value, el valor del atributo
     */
    public void setAttribute(SymTabKey key, Object value);

    /*
    Obten el valor de un atributo de la entrada
    @param key, la key del atributo
    @return el valor del atributo
     */
    public Object getAttribute(SymTabKey key);

    /*
    Setter
    @param definition, la definicion a establecer
     */
    public void setDefinition(Definition definition);

    /*
    Getter
    @return la definicion
     */
    public Definition getDefinition();

    /*
    Setter
    @param typeSpec, la especificacion de tipo a establecer
     */
    public void setTypeSpec(TypeSpec typeSpec);

    /*
    Getter
    @return la especificacion de tipo
     */
    public TypeSpec getTypeSpec();
}
