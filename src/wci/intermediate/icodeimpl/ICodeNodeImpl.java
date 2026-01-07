package wci.intermediate.icodeimpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import wci.intermediate.*;

/*
ICodeNodeImpl
Una implementacion de un nodo del codigo intermedio
 */

public class ICodeNodeImpl extends HashMap<ICodeKey, Object> implements ICodeNode {
    private ICodeNodeType type; // tipo de nodo
    private ICodeNode parent; // nodo padre
    private ArrayList<ICodeNode> children; // ArrayList de los hijos
    private TypeSpec typeSpec; // especificacion de tipo de dato

    /*
    Constructor
    @param type, el tipo de nodo cuyo nombre sera el nombre de este nodo
     */
    public ICodeNodeImpl(ICodeNodeType type) {
        this.type = type;
        this.parent = null;
        this.children = new ArrayList<ICodeNode>();
    }

    /*
        Agrega un nodo hijo
        @param node, el nodo hijo. No se agrega si es null
        @return el nodo hijo
         */
    public ICodeNode addChild(ICodeNode node) {
        if (node != null) {
            children.add(node);
            ((ICodeNodeImpl) node).parent = this;
        }

        return node;
    }

    /*
    Establece un atributo de nodo
    @param key, la key del atributo
    @param value, el valor del atributo
     */
    public void setAttribute(ICodeKey key, Object value) {
        put(key, value);
    }

    /*
    Obten el valor de un atributo de nodo
    @param key, la key del atributo
    @return el valor del atributo
     */
    public Object getAttribute(ICodeKey key) {
        return get(key);
    }

    /*
    Has una copia de este nodo
    @return la copia
     */
    public ICodeNode copy() {
        // Crea una copia con el mismo tipo
        ICodeNodeImpl copy = (ICodeNodeImpl) ICodeFactory.createICodeNode(type);

        Set<Map.Entry<ICodeKey, Object>> attributes = entrySet();
        Iterator<Map.Entry<ICodeKey, Object>> it = attributes.iterator();

        // Copia los atributos
        while(it.hasNext()) {
            Map.Entry<ICodeKey, Object> attribute = it.next();
            copy.put(attribute.getKey(), attribute.getValue());
        }

        return copy;
    }

    @Override
    public void setTypeSpec(TypeSpec typeSpec) {
        this.typeSpec = typeSpec;
    }

    @Override
    public TypeSpec getTypeSpec() {
        return typeSpec;
    }

    @Override
    public String toString() {
        return type.toString();
    }

    @Override
    public ICodeNodeType getType() {
        return this.type;
    }

    @Override
    public ICodeNode getParent() {
        return this.parent;
    }

    @Override
    public ArrayList<ICodeNode> getChildren() {
        return this.children;
    }
}
