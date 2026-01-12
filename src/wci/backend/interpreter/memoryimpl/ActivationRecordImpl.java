package wci.backend.interpreter.memoryimpl;

import wci.backend.interpreter.ActivationRecord;
import wci.backend.interpreter.Cell;
import wci.backend.interpreter.MemoryMap;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabEntry;

import java.util.ArrayList;

import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_SYMTAB;

/*
ActivationRecordImpl
El registro de activacion de ejecucion
 */

public class ActivationRecordImpl implements ActivationRecord {
    private SymTabEntry routineId; // entrada de tabla de simbolos del nombre de rutina
    private ActivationRecord link; // enlace dinamico al registro previo
    private int nestingLevel; // nivel de anidacion de ambito de este registro
    private MemoryMap memoryMap; // Mapa de memoria de este registro de pila

    /*
    Constructor
    @param routineId, la entrada de tabla de simbolos del nombre de rutina
     */
    public ActivationRecordImpl(SymTabEntry routineId) {
        SymTab symTab = (SymTab) routineId.getAttribute(ROUTINE_SYMTAB);

        this.routineId = routineId;
        this.nestingLevel = symTab.getNestingLevel();
        this.memoryMap = MemoryFactory.createMemoryMap(symTab);
    }

    /*
    Getter
    @return la entrada de tabla de simbolos del nombre de rutina
     */
    @Override
    public SymTabEntry getRoutineId() {
        return routineId;
    }

    /*
    Retorna la celda de memoria para el nombre dado del mapa de memoria
    @param name, el nombre
    @return la celda
     */
    @Override
    public Cell getCell(String name) {
        return memoryMap.getCell(name);
    }

    /*
    @return la lista de todos los nombres en el mapa de memoria
     */
    @Override
    public ArrayList<String> getAllNames() {
        return memoryMap.getAllNames();
    }

    /*
    Getter
    @return el ambito de nivel de anidacion
     */
    @Override
    public int getNestingLevel() {
        return nestingLevel;
    }

    /*
    @return el registro de activacion con el cual este registro esta enlazado dinamicamente
     */
    @Override
    public ActivationRecord linkedTo() {
        return link;
    }

    /*
    Crea un enlace dinamico de este registro de activacion a otro
    @param ar, el registro de activacion a enlazar
    @return este registro de activacion
     */
    @Override
    public ActivationRecord makeLinkTo(ActivationRecord ar) {
        link = ar;
        return this;
    }
}
