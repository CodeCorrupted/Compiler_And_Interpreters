package wci.intermediate;

import java.util.ArrayList;

/*
ICodeNode
La interfaz para un nodo del codigo intermedio
 */

public interface ICodeNode {
    /*
    Getter
    @return el tipo de nodo
     */
    public ICodeNodeType getType();

    /*
    Retorna el nodo padre de este nodo
    @return el nodo padre
     */
    public ICodeNode getParent();

    /*
    Agrega un nodo hijo
    @param node, el nodo hijo
    @return el nodo hijo
     */
    public ICodeNode addChild(ICodeNode node);

    /*
    Retorna un ArrayList de los hijos de este nodo
    @return el ArrayList de los hijos
     */
    public ArrayList<ICodeNode> getChildren();

    /*
    Establede un atributo de nodo
    @param key, la key del atributo
    @param value, el valor del atributo
     */
    public void setAttribute(ICodeKey key, Object value);

    /*
    Obtiene el valor de un atributo de nodo
    @param key, la key del atributo
    @return el valor del atributo
     */
    public Object getAttribute(ICodeKey key);

    /*
    Has una copia de este nodo.
    @return la copia
     */
    public ICodeNode copy();

    /*
    Establece el tipo de especificacion de este nodo
    @param typeSpec, el tipo de especificacion a establecer
     */
    public void setTypeSpec(TypeSpec typeSpec);

    /*
    Retorna la especificacion de tipo de este nodo
    @return la especificacion de tipo
     */
    public TypeSpec getTypeSpec();
}
