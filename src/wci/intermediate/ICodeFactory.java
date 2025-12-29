package wci.intermediate;

import wci.intermediate.icodeimpl.ICodeImpl;
import wci.intermediate.icodeimpl.ICodeNodeImpl;

/*
ICodeFactory
Una fabrica para crear objetos que implementen el codigo intermedio
 */

public class ICodeFactory {
    /*
    Crea y retorna una implementacion de codigo intemedio
    @return la implementacion del codigo intermedio
     */
    public static ICode createICode() {
        return new ICodeImpl();
    }

    /*
    Crea y retorna una implementacion del nodo
    @param type, el tipo de nodo
    @return la implementacion del nodo
     */
    public static ICodeNode createICodeNode(ICodeNodeType type){
        return new ICodeNodeImpl(type);
    }
}
