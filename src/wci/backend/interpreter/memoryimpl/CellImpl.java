package wci.backend.interpreter.memoryimpl;

/*
CellImpl
La celda de memoria en ejecucion del interprete
 */

import wci.backend.interpreter.Cell;

public class CellImpl implements Cell {
    private Object value = null; // valor contenido en la celda de memoria

    /*
    Constructor
    @param value, el valor para la celda
     */
    public CellImpl(Object value) {
        this.value = value;
    }

    /*
    Establece un nuevo valor en la celda
    @param newValue, el nuevo valor
     */
    @Override
    public void setValue(Object newValue) {
        value = newValue;
    }

    /*
    @return el valor en la celda
     */
    @Override
    public Object getValue() {
        return value;
    }
}
