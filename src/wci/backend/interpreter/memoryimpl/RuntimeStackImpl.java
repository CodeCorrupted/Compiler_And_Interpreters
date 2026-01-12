package wci.backend.interpreter.memoryimpl;

import wci.backend.interpreter.ActivationRecord;
import wci.backend.interpreter.RuntimeDisplay;
import wci.backend.interpreter.RuntimeStack;

import java.util.ArrayList;

/*
RuntimeStackImpl
La pila de ejecucion del interprete
 */

public class RuntimeStackImpl extends ArrayList<ActivationRecord> implements RuntimeStack {
    private RuntimeDisplay display; // display de ejecucion

    /*
    Constructor
     */
    public RuntimeStackImpl() {
        display = MemoryFactory.createRuntimeDisplay();
    }

    /*
    @return un ArrayList de los registros de activacion en la pila
     */
    @Override
    public ArrayList<ActivationRecord> records() {
        return this;
    }

    /*
    Obtiene el registro de activacion de mas arriba a un nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
    @return el registro de activacion
     */
    @Override
    public ActivationRecord getTopMost(int nestingLevel) {
        return display.getActivationRecord(nestingLevel);
    }

    /*
    @return el nivel de anidacion actual
     */
    @Override
    public int currentNestingLevel() {
        int topIndex = size() - 1;
        return topIndex >= 0 ? get(topIndex).getNestingLevel() : -1;
    }

    /*
    Retira un registro de activacion de la pila para un retorno de rutina
     */
    @Override
    public void pop() {
        display.returnUpdate(currentNestingLevel());
        remove(size() - 1);
    }

    /*
    Empuja un registro de activacion en la pila para una rutina siendo llamada
    @param ar, el registro de activacion a empujar
     */
    @Override
    public void push(ActivationRecord ar) {
        int nestingLevel = ar.getNestingLevel();

        add(ar);
        display.callUpdate(nestingLevel, ar);
    }
}
