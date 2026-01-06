package wci.intermediate.symtabimpl;

import java.util.ArrayList;
import wci.intermediate.*;

/*
SymTabStack
Una implementacion de la pila de tabla de simbolo
 */

public class SymTabStackImpl extends ArrayList<SymTab> implements SymTabStack{
    private int currentNestingLevel; // ambito de nivel de anidacion actual
    private SymTabEntry programId; // entrada para el identificador del programa principal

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
    Empuja una nueva tabla de simbolos en la pila de tablas de simbolos
    @return la tabla de simbolos empujada
     */
    public SymTab push() {
        SymTab symTab = SymTabFactory.createSymTab(++currentNestingLevel);
        add(symTab);

        return symTab;
    }

    /*
    Empuja una tabla de simbolos en la pila de tablas de simbolos
    @param symTab, la tabla de simbolos a empujar
    @return la tabla de simbolos empujada
     */
    public SymTab push(SymTab symTab) {
        ++currentNestingLevel;
        add(symTab);

        return symTab;
    }

    /*
    Saca una tabla de simbolos de la pila de tabla de simbolos
    @return la tabla de simbolos extraida
     */
    public SymTab pop() {
        SymTab symTab = get(currentNestingLevel);
        remove(currentNestingLevel--);

        return symTab;
    }

    /*
    Busca una entrada de la tabla de simbolos existente en toda la pila
    @param name, el nombre de la entrada
    @return la entrada, o null si no existe
     */
    public SymTabEntry lookup(String name) {
        SymTabEntry foundEntry = null;

        // Busca en el ambito actual y los que encierra
        for (int i = currentNestingLevel; (i >= 0) && (foundEntry == null) ; --i) {
            foundEntry = get(i).lookup(name);
        }

        return foundEntry;
    }

    @Override
    public void setProgramId(SymTabEntry entry) {
        this.programId = entry;
    }

    @Override
    public SymTabEntry getProgramId() {
        return this.programId;
    }

    @Override
    public int getCurrentNestingLevel() {
        return this.currentNestingLevel;
    }
}
