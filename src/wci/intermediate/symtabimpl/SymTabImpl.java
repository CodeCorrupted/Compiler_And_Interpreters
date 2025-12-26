package wci.intermediate.symtabimpl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.TreeMap;
import wci.intermediate.*;

/*
SymTabImpl
Una implementacion de la tabla de simbolos
 */

public class SymTabImpl extends TreeMap<String, SymTabEntry> implements SymTab{
    private int nestingLevel;

    public SymTabImpl(int nestingLevel) {
        this.nestingLevel = nestingLevel;
    }

    @Override
    public int getNestingLevel() {
        return this.nestingLevel;
    }

    /*
        Crea e ingresa una nueva entrada a la tabla de simbolos
        @param name, el nombre de la entrada
        @return la nueva entrada
         */
    public SymTabEntry enter(String name) {
        SymTabEntry entry = SymTabFactory.createSymTabEntry(name, this);
        put(name, entry);

        return entry;
    }

    /*
    Busca una entrada de tabla de simbolos existente
    @param name, el nombre de la entrada
    @return la entrada, o null si no existe
     */
    public SymTabEntry lookup(String name) {
        return get(name);
    }

    /*
    @return una lista de entradas de tabla de simbolos ordenada por nombre
     */
    public ArrayList<SymTabEntry> sortedEntries() {
        Collection<SymTabEntry> entries = values();
        Iterator<SymTabEntry> iter = entries.iterator();
        ArrayList<SymTabEntry> list = new ArrayList<SymTabEntry>(size());

        // Itera sobre las entradas ordenadas y agregalas a la lista
        while (iter.hasNext()) {
            list.add(iter.next());
        }

        return  list; // lista ordenada de entradas
    }
}
