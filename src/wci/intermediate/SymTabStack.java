package wci.intermediate;

import java.util.ArrayList;

/*
SymTabStack
La interfaz para la pila de tablas de simbolos
 */

public interface SymTabStack {
    /*
    Getter
    @return el nivel actual de anidacion
     */
    public int getCurrentNestingLevel();

    /*
    Retorna la tabla de simbolos local que
    esta en la cima de la pila
    @return la tabla de simbolos local
     */
    public SymTab getLocalSymTab();

    /*
    Crea e ingresa una nueva entrada a la tabla de
    simbolos local
    @param name, el nombre de la entrada
    @return la nueva entrada
     */
    public SymTabEntry enterLocal(String name);

    /*
    Busca una entrada de la tabla de simbolos existente
    en la tabla de simbolos local
    @param name, el nombre de la entrada
    @return la entrada, o null si no existe.
     */
    public SymTabEntry lookupLocal(String name);

    /*
    Busca una entrada de la tabla de simbolos existente
    a traves de la pila
    @param name, el nombre de la entrada
    @return la entrada, o null si no existe
     */
    public SymTabEntry lookup(String name);
}
