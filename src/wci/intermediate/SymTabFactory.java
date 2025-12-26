package wci.intermediate;

import wci.intermediate.symtabimpl.*;

/*
SymTabFactory
Una fabrica para crear objetos que implementen la tabla de simbolos
 */

public interface SymTabFactory {
    /*
    Crea y retorna una implementacion de pila de tabla de simbolos
    @return la implementacion de la pila de tabla de simbolos
     */
    public static SymTabStack createSymTabStack() {
        return new SymTabStackImpl();
    }

    /*
    Crea y retorna una implementacion de tabla de simbolos
    @param nestingLevel, el nivel de anidacion
    @return la implementacion de la tabla de simbolos
     */
    public static SymTab createSymTab(int nestingLevel) {
        return new SymTabImpl(nestingLevel);
    }

    /*
    Crea y retorna una implementacion de entrada de tabla de simbolos
    @param name, el nombre del identificador
    @param symTab, la tabla de simbolos que contiene esta entrada
    @return la implementacion de la entrada de tabla de simbolos
     */
    public static SymTabEntry createSymTabEntry(String name, SymTab symTab) {
        return new SymTabEntryImpl(name, symTab);
    }
}
