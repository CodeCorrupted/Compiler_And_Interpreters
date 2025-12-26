package wci.intermediate.symtabimpl;

import java.util.ArrayList;
import wci.intermediate.*;

/*
SymTabStack
Una implementacion de la pila de tabla de simbolo
 */

public class SymTabStackImpl extends ArrayList<SymTab> implements SymTabStack{
    private int currentNestingLevel; // ambito de nivel de anidacion actual

    /*
    Constructor
     */
    public SymTabStackImpl() {
        this.currentNestingLevel = 0;
        add(SymTabFactory.createSymTab(currentNestingLevel));
    }

    /*
        Retorna la tabla de simbolos local que esta en la cima de la pila
        @return la tabla de simbolos local
         */
    public SymTab getLocalSymTab() {
        return get(currentNestingLevel);
    }

    /*
    Crea y agrega una nueva entrada en la tabla de simbolos local
    @param name, el nombre de la entrada
    @return la nueva entrada
     */
    public SymTabEntry enterLocal(String name) {
        return get(currentNestingLevel).enter(name);
    }

    /*
    Busca una entrada de la tabla de simbolos existente en la tabla de simbolos local
    @param name, el nombre de la entrada
    @return la entrada, o null si no existe
     */
    public SymTabEntry lookupLocal(String name) {
        return get(currentNestingLevel).lookup(name);
    }

    /*
    Busca una entrada de la tabla de simbolos existente en toda la pila
    @param name, el nombre de la entrada
    @return la entrada, o null si no existe
     */
    public SymTabEntry lookup(String name) {
        return lookupLocal(name);
    }

    @Override
    public int getCurrentNestingLevel() {
        return this.currentNestingLevel;
    }
}
