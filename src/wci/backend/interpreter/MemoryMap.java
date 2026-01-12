package wci.backend.interpreter;

/*
MemoryMap
Interfaz para el mapa de memoria de ejecucion del interprete
 */

import java.util.ArrayList;

public interface MemoryMap {
    /*
    Retorna la celda de memoria con el nombre dado
    @param name, el nombre
    @return la celda
     */
    public Cell getCell(String name);

    /*
    @return la lista de todos los nombres
     */
    public ArrayList<String> getAllNames();
}
