package wci.intermediate;

import java.util.ArrayList;

/*
SymTab
La interfaz de framework que representa la tabla de simbolos
 */

public interface SymTab {
    /*
    Getter
    @return el ambito de nivel de anidacion de esta entrada
     */
    public int getNestingLevel();

    /*
    Crea y agrega una nueva entrada a la tabla de simbolos
    @param name, el nombre de la entrada
    @return la nueva entrada
     */
    public SymTabEntry enter(String name);

    /*
    Busca una entrada de tabla de simbolos existente
    @param name, el nombre de la entrada
    @return la entrada, o null si no existe
     */
    public SymTabEntry lookup(String name);

    /*
    @return una lista de entradas de tabla de simbolos
    ordenada por nombre
     */
    public ArrayList<SymTabEntry> sortedEntries();
}
