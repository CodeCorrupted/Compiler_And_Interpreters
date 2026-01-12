package wci.backend.interpreter;

/*
Cell
Interfaz para la celda de memoria de ejecucion del interprete
 */

public interface Cell {
    /*
    Establece un nuevo valor en la celda
    @param newValue, el nuevo valor
     */
    public void setValue(Object newValue);

    /*
    @return el valor en la celda
     */
    public Object getValue();
}
