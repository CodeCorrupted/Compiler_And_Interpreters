package wci.backend.interpreter;

/*
RuntimeDisplay
Interfaz para el display de ejecucion del interprete
 */

public interface RuntimeDisplay {
    /*
    Obtiene el registro de activacion a un nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
    @return el registro de activacion
     */
    public ActivationRecord getActivationRecord(int nestingLevel);

    /*
    Actualiza el display por una llamada a una rutina a un nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
    @param ar, el registro de activacion para la rutina
     */
    public void callUpdate(int nestingLevel, ActivationRecord ar);

    /*
    Actualiza el display para un retorno de una rutina a un nivel de anidacion dado
    @param nestingLevel, el nivel de anidacion
     */
    public void returnUpdate(int nestingLevel);
}
