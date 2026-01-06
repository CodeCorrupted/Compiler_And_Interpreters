package wci.intermediate.symtabimpl;

import wci.intermediate.*;

import java.util.HashMap;
import java.util.ArrayList;

/*
SymTabEntryImpl
Una implementacion de una entrada de tabla de simbolos
 */

public class SymTabEntryImpl extends HashMap<SymTabKey, Object> implements SymTabEntry {
    private String name; // nombre de la entrada
    private SymTab symTab; // tabla de simbolos padre
    private ArrayList<Integer> lineNumbers; // numeros de linea fuente
    private Definition definition; // como esta definido el identificador
    private TypeSpec typeSpec; // especificacion de tipo

    /*
    Constructor
    @param name, el nombre de la entrada
    @param symTab, la tabla de simbolos que contiene esta entrada
     */
    public SymTabEntryImpl(String name, SymTab symTab) {
        this.name = name;
        this.symTab = symTab;
        this.lineNumbers = new ArrayList<Integer>();
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public SymTab getSymTab() {
        return this.symTab;
    }

    @Override
    public ArrayList<Integer> getLineNumbers() {
        return this.lineNumbers;
    }

    /*
        Agrega un numero de linea fuente a la entrada
        @param lineNumber, el numero de linea a agregar
         */
    public void appendLineNumber(int lineNumber) {
        lineNumbers.add(lineNumber);
    }

    /*
    Establece un atributo de la entrada
    @param key, la key del atributo
    @param value, el valor del atributo
     */
    public void setAttribute(SymTabKey key, Object value) {
        put(key, value);
    }

    /*
    Obten el valor de un atributo de la entrada
    @param key, la key del atributo
    @return el valor del atributo
     */
    public Object getAttribute(SymTabKey key) {
        return get(key);
    }

    @Override
    public void setDefinition(Definition definition) {
        this.definition = definition;
    }

    @Override
    public Definition getDefinition() {
        return this.definition;
    }

    @Override
    public void setTypeSpec(TypeSpec typeSpec) {
        this.typeSpec = typeSpec;
    }

    @Override
    public TypeSpec getTypeSpec() {
        return this.typeSpec;
    }
}
