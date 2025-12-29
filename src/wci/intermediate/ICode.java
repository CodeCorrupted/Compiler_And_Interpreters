package wci.intermediate;

/*
ICode
La interfaz del framework que representa el codigo intermedio
 */

public interface ICode {
    /*
    Establece y retorna el nodo root
    @param node, el nodo a establecer como root
    @return el nodo root
     */
    public ICodeNode setRoot(ICodeNode node);

    /*
    Obtiene el nodo root
    @return el nodo root
     */
    public ICodeNode getRoot();
}
