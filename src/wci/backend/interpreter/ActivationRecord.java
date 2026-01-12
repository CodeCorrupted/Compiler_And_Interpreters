package wci.backend.interpreter;

/*
ActivationRecord
Interfaz para el registro de activacion de ejecucion del interprete
 */

import wci.intermediate.SymTabEntry;

import java.util.ArrayList;

public interface ActivationRecord {
    /*
    Getter
    @return la entrada de tabla de simbolos del nombre de la rutina
     */
    public SymTabEntry getRoutineId();

    /*
    Retorna la celda de memoria para el nombre dado del mapa de memoria
    @param name, el nombre
    @return la celda
     */
    public Cell getCell(String name);

    /*
    @return la lista de todos los nombres en el mapa de memoria
     */
    public ArrayList<String> getAllNames();

    /*
    Getter
    @return el ambito de nivel de anidacion
     */
    public int getNestingLevel();

    /*
    @return el registro de activacion al que este registro esta enlazado dinamicamente
     */
    public ActivationRecord linkedTo();

    /*
    Crea un enlace dinamico de este registro de activacion a otro
    @param ar, el registro de activacion a enlazar
    @return este registro de activacion
     */
    public ActivationRecord makeLinkTo(ActivationRecord ar);
}
