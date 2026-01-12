package wci.backend.interpreter.memoryimpl;

import wci.backend.interpreter.Cell;
import wci.backend.interpreter.MemoryMap;
import wci.intermediate.*;
import wci.intermediate.typeimpl.TypeFormImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

import static wci.intermediate.symtabimpl.DefinitionImpl.*;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

/*
MemoryMapImpl
El mapa de memroria en ejecucion del interprete
 */

public class MemoryMapImpl extends HashMap<String, Cell> implements MemoryMap {
    /*
    Constructor
    Crea un mapa de memoria y aloja sus celdas de memoria
    basado en las entradas en una tabla de simbolos
    @param symTab, la tabla de simbolos
     */
    public MemoryMapImpl(SymTab symTab) {
        ArrayList<SymTabEntry> entries = symTab.sortedEntries();

        // Cicla por cada entrada en la tabla de simbolos
        for (SymTabEntry entry : entries) {
            Definition defn = entry.getDefinition();

            // No un parametro VAR: Aloja la celda por el
            // tipo de dato en el hashmap
            if ((defn == VARIABLE) || (defn == FUNCTION) || (defn == VALUE_PARM) || (defn == FIELD)) {
                String name = entry.getName();
                TypeSpec type = entry.getTypeSpec();
                put(name, MemoryFactory.createCell(allocateCellValue(type)));
            }

            // Parametro VAR: Aloja una sola celda para contener
            // una referencia en el hashmap
            else if (defn == VAR_PARM) {
                String name = entry.getName();
                put(name, MemoryFactory.createCell(null));
            }
        }
    }

    /*
    Retorna la celda de memoria con un nombre dado
    @param name, el nombre
    @return la celda
     */
    @Override
    public Cell getCell(String name) {
        return get(name);
    }

    /*
    @return la lista de todos los nombres
     */
    @Override
    public ArrayList<String> getAllNames() {
        ArrayList<String> list = new ArrayList<String>();

        Set<String> names = keySet();
        Iterator<String> it = names.iterator();

        while (it.hasNext()) {
            list.add(it.next());
        }

        return list;
    }

    /*
    Crea un espacio para un valor de un tipo de dato dado para una celda de memoria
    @param type, el tipo de dato
    @return el espacio
     */
    private Object allocateCellValue(TypeSpec type) {
        TypeForm form = type.getForm();

        switch ((TypeFormImpl) form) {

            case ARRAY: return allocateArrayCells(type);

            case RECORD: return allocateRecordMap(type);

            default: return null; // valor escalar no inicializado
        }
    }

    /*
    Aloja la celda de memoria de un arreglo
    @param type, el tipo del arreglo
    @return el alojamiento
     */
    private Object[] allocateArrayCells(TypeSpec type) {
        int elmtCount = (Integer) type.getAttribute(ARRAY_ELEMENT_COUNT);
        TypeSpec elmtType = (TypeSpec) type.getAttribute(ARRAY_ELEMENT_TYPE);
        Cell allocation[] = new Cell[elmtCount];

        for (int i = 0; i < elmtCount; ++i) {
            allocation[i] = MemoryFactory.createCell(allocateCellValue(elmtType));
        }

        return allocation;
    }

    /*
    Aloja el mapa de memoria para un record
    @param type, el tipo de record
    @return el alojamiento
     */
    private MemoryMap allocateRecordMap(TypeSpec type) {
        SymTab symTab = (SymTab) type.getAttribute(RECORD_SYMTAB);
        MemoryMap memoryMap = MemoryFactory.createMemoryMap(symTab);

        return memoryMap;
    }
}
