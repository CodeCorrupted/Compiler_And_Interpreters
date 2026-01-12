package wci.backend.interpreter.memoryimpl;

/*
MemoryFactory
Una clase fabrica que crea componentes de ejecucion
 */

import wci.backend.interpreter.*;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabEntry;

public class MemoryFactory {
    /*
    Crea una pila de ejecucion
    @return la nueva pila de ejecucion
     */
    public static RuntimeStack createRuntimeStack() {
        return new RuntimeStackImpl();
    }

    /*
    Crea un display de ejecucion
    @return el nuevo display de ejecucion
     */
    public static RuntimeDisplay createRuntimeDisplay() {
        return new RuntimeDisplayImpl();
    }

    /*
    Crea un registro de activacion para una rutina
    @param routineId, la entrada de tabla de simbolos del nombre de rutina
    @return el nuevo registro de activacion
     */
    public static ActivationRecord createActivationRecord(SymTabEntry routineId) {
        return new ActivationRecordImpl(routineId);
    }

    /*
    Crea un mapa de memoria de una tabla de simbolos
    @param symTab, la tabla de simbolos
    @return el nuevo mapa de memoria
     */
    public static MemoryMap createMemoryMap(SymTab symTab) {
        return  new MemoryMapImpl(symTab);
    }

    /*
    Crea una celda de memoria
    @param value, el valor para la celda
    @return la nueva celda de memoria
     */
    public static Cell createCell(Object value) {
        return new CellImpl(value);
    }
}
