package wci.intermediate.icodeimpl;

import wci.intermediate.ICode;
import wci.intermediate.ICodeNode;

/*
ICodeImpl
Una implementacion del codigo intermedio como un arbol de parseo
 */

public class ICodeImpl implements ICode{
    private ICodeNode root; // el nodo root

    /*
    Establece y retorna el nodo root
    @param node, el nodo a establecer como root
    @return el nodo root
     */
    public ICodeNode setRoot(ICodeNode node) {
        root = node;
        return root;
    }

    @Override
    public ICodeNode getRoot() {
        return this.root;
    }
}
