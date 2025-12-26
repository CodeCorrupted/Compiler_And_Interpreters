package wci.frontend;

import wci.intermediate.ICode;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabFactory;
import wci.intermediate.SymTabStack;
import wci.message.Message;
import wci.message.MessageHandler;
import wci.message.MessageListener;
import wci.message.MessageProducer;

/*
Parser
Una clase del framework independiente del lenguaje. Esta clase abstracta del parser
será implementada por subclases de lenguajes especidficos
 */
public abstract class Parser implements MessageProducer {
    protected static SymTabStack symTabStack; // pila de tabla de simbolos
    protected static MessageHandler messageHandler; // delega el manejo de mensajes
    static {
        symTabStack = SymTabFactory.createSymTabStack();
        messageHandler = new MessageHandler();
    }
    protected Scanner scanner; // Scanner usado por el parser
    protected ICode iCode; // codigo intermedio generado por este parser

    /*
    Constructor
    @param scanner, el scanner a ser usado por este parser
     */
    protected Parser(Scanner scanner) {
        this.scanner = scanner;
        this.iCode = null;
    }

    /*
    Parsea un programa fuente y genera el codigo intermedio y la
    tabla de simbolos. Sera implementado por una subclase parser de
    lenguaje especifico
    @throws una Exception si ocurre un error.
     */
    public abstract void parse() throws Exception;

    /*
    Retorna el numero de errores de sintaxis encontrados por el parser.
    Sera implementado por una subclase parser de un lenguaje especifico
    @return el conteo de errores.
     */
    public abstract int getErrorCount();

    /*
    Llama al metodo currentToken() del scanner
    @return el token actual
     */
    public Token currentToken() {
        return scanner.currentToken();
    }

    /*
    Llama al metodo nextToken() del scanner
    @throw una Exception si un error ocurrio
     */
    public Token nextToken() throws Exception {
        return scanner.nextToken();
    }

    /*
    Agrega un listener de mensajes del parser
    @param listener, el listener a agergar
     */
    public void addMessageListener(MessageListener listener) {
        messageHandler.addListener(listener);
    }

    /*
    Borra un listener de mensajes del parser
    @param listener, el listener a borrar
     */
    public void removeMessageListener(MessageListener listener) {
        messageHandler.removeListener(listener);
    }

    /*
    Notifica a los listeners luego de establecer el mensaje.
    @param message, el mensaje establecido
     */
    public void sendMessage(Message message) {
        messageHandler.sendMessage(message);
    }

    public static MessageHandler getMessageHandler() {
        return messageHandler;
    }

    public Scanner getScanner() {
        return scanner;
    }

    public ICode getiCode() {
        return iCode;
    }

    public SymTabStack getSymTabStack() {
        return symTabStack;
    }
}
