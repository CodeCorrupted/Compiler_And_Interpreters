package wci.backend;

import wci.intermediate.ICode;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabStack;
import wci.message.Message;
import wci.message.MessageHandler;
import wci.message.MessageListener;
import wci.message.MessageProducer;

/*
Backend
La clase framework que representa el componente back end.
 */

public abstract class Backend implements MessageProducer {
    protected static MessageHandler messageHandler;

    static {
        messageHandler = new MessageHandler();
    }
    protected SymTab symTab; // tabla de simbolos
    protected ICode iCode; // codigo intermedio

    /*
    Procesa el codigo intermedio y la tabla de simbolos generada por el
    parser. Sera implementada por una subclase compilador o interprete
    @param iCode, el codigo intermedio
    @param symTab, la tabla de simbolos
    @throws una Exception, si un error ocurrio
     */
    public abstract void process(ICode iCode, SymTabStack symTabStack) throws Exception;

    public void addMessageListener(MessageListener listener) {
        messageHandler.addListener(listener);
    }

    public void removeMessageListener(MessageListener listener) {
        messageHandler.removeListener(listener);
    }

    public void sendMessage(Message message) {
        messageHandler.sendMessage(message);
    }

    public SymTab getSymTab() {
        return symTab;
    }

    public ICode getiCode() {
        return iCode;
    }
}
