package wci.frontend.pascal.parsers;

import wci.frontend.Token;
import wci.frontend.pascal.PascalParserTD;
import wci.intermediate.ICodeFactory;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabEntry;

import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.CALL;

public class CallDeclaredParser extends CallParser{
    public CallDeclaredParser(PascalParserTD parent) {
        super(parent);
    }

    /*
    Parsea una llamada a una funcion o proceso declarado
    @param token, el token inicial
    @return el nodo root del arbol de parseo generado
    @throws Exception si ocurrio un error
     */

    @Override
    public ICodeNode parse(Token token) throws Exception {
        // Crea el nodo CALL
        ICodeNode callNode = ICodeFactory.createICodeNode(CALL);
        SymTabEntry pfId = symTabStack.lookup(token.getText().toLowerCase());
        callNode.setAttribute(ID, pfId);
        callNode.setTypeSpec(pfId.getTypeSpec());

        token = nextToken(); // consume el identificador de la funcion o proceso

        ICodeNode parmsNode = parseActualParameters(token, pfId, true, false, false);
        callNode.addChild(parmsNode);
        return callNode;
    }
}
