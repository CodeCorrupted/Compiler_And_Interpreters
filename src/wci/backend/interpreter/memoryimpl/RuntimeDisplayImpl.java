package wci.backend.interpreter.memoryimpl;

/*
RuntimeDisplayImpl
El display de ejecucion del interprete
 */

import wci.backend.interpreter.ActivationRecord;
import wci.backend.interpreter.RuntimeDisplay;

import java.util.ArrayList;

public class RuntimeDisplayImpl extends ArrayList<ActivationRecord> implements RuntimeDisplay {
    /*
    Constructor
     */
    public RuntimeDisplayImpl() {
        add(null); // elemento 0 tonto (nunca utilizado)
    }

    /*
    Obtiene el registro de activacion de un nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
    @return el registro de activacion
     */
    @Override
    public ActivationRecord getActivationRecord(int nestingLevel) {
        return get(nestingLevel);
    }

    /*
    Actualiza el display para una llamada a una rutina de un nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
    @param ar, el registro de activacion para la rutina
     */
    @Override
    public void callUpdate(int nestingLevel, ActivationRecord ar) {
        // El proximo nivel de anidacion mas alto: Agrega un nuevo elemento a la cima
        if (nestingLevel >= size()) {
            add(ar);
        }

        // Nivel de anidacion existente: establece el nivel especificado
        else {
            ActivationRecord prevAr = get(nestingLevel);
            set(nestingLevel, ar.makeLinkTo(prevAr));
        }
    }

    /*
    Actualiza el display para un retorno de una rutina al nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
     */
    @Override
    public void returnUpdate(int nestingLevel) {
        int topIndex = size() - 1;
        ActivationRecord ar = get(nestingLevel); // AR a punto de ser retirado
        ActivationRecord prevAr = ar.linkedTo(); // AR previo al que apunta

        // Apunta el elemento de ese nivel de anidacion al
        // registro de activacion previo
        if (prevAr != null) {
            set(nestingLevel, prevAr);
        }

        // El elemento de la cima se vuelve null, asi que lo remueve
        else if (nestingLevel == topIndex) {
            remove(topIndex);
        }
    }
}
