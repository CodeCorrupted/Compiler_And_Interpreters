package wci.backend.interpreter;

/*
RuntimeStack
Interfaz para la pila de ejecucion del interprete
 */

import java.util.ArrayList;

public interface RuntimeStack {
    /*
    @return un ArrayList de los registros de activacion en la pila
     */
    public ArrayList<ActivationRecord> records();

    /*
    Obtiene el registro de activacion de mas arriba de la pila a un nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
    @return el registro de activacion
     */
    public ActivationRecord getTopMost(int nestingLevel);

    /*
    @return el nivel de anidacion actual
     */
    public int currentNestingLevel();

    /*
    Retira un registro de activacion de la pila
     */
    public void pop();

    /*
    Empuja un registro de activacion en la pila
    @param ar, el registro de activacion a empujar
     */
    public void push(ActivationRecord ar);
}
