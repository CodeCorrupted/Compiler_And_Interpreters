package wci.frontend;

import wci.message.Message;
import wci.message.MessageHandler;
import wci.message.MessageListener;
import wci.message.MessageProducer;

import java.io.BufferedReader;
import java.io.IOException;

import static wci.message.MessageType.SOURCE_LINE;

/*
Source
La clase del framework que representa el programa fuente
 */
public class Source implements MessageProducer {
    public static final char EOL = '\n'; // caracter de fin de linea
    public static final char EOF = (char) 0; // caracter de fin de archivo
    private BufferedReader reader; // lector para el programa fuente
    private String line; // linea de la fuente
    private int lineNum; // numero de linea actual de la fuente
    private int currentPos; // posicion actual en la linea de la fuente
    protected static MessageHandler messageHandler;

    static {
        messageHandler = new MessageHandler();
    }

    /*
        Constructor
        @param reader, el lector para el programa fuente
        @throws IOException si un error de E/S ocurrio
         */
    public Source(BufferedReader reader) throws IOException {
        this.lineNum = 0;
        this.currentPos = -2; // iniciar con -2 para leer la primera linea de la fuente
        this.reader = reader;
    }

    /*
    @return el caracter fuente a la posicion actual.
    @throws Exception si ocurrio un error
     */
    public char currentChar() throws Exception {
        // Primera vez?
        if (currentPos == -2) {
            readLine();
            return nextChar();
        } else if (line == null) { // Al final del archivo?
            return EOF;
        } else if ((currentPos == -1) || (currentPos == line.length())) { // Al final de la linea?
            return EOL;
        } else if (currentPos > line.length()) { // Necesita leer la siguiente linea?
            readLine();
            return nextChar();
        } else { // Retorna el caracter en la posicion actual
            return line.charAt(currentPos);
        }
    }

    /*
    Consume el caracter fuente actual y retorna el siguiente caracter
    @return el siguiente caracter fuente
    @throws una Exception si un error ocurrio
     */
    public char nextChar() throws Exception {
        ++currentPos;
        return currentChar();
    }

    /*
    Retorna el caracter fuente seguido del caracter actual sin consumir el
    caracter actual
    @return el siguiente caracter
    @throws una Exception si ocurrio un error
     */
    public char peekChar() throws Exception {
        currentChar();
        if (line == null) {
            return EOF;
        }
        int nextPos = currentPos + 1;
        return nextPos < line.length() ? line.charAt(nextPos) : EOL;
    }

    /*
    Lee la siguiente linea fuente.
    @throws una IOException si ocurrio un error de E/S
     */
    private void readLine() throws IOException {
        line = reader.readLine(); // null cuando es el final de la fuente
        currentPos = -1;
        if (line != null) {
            ++lineNum;
        }

        // Envia un mensaje de linea de la fuente conteniendo el numero
        // de linea y el texto de la linea a todos los listeners
        if (line != null) {
            sendMessage(new Message(SOURCE_LINE, new Object[]{lineNum, line}));
        }
    }

    /*
        Cierra la fuente
        @throws una Exception si un error ocurrio
         */
    public void close() throws Exception {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException ex) {
                ex.printStackTrace();
                throw ex;
            }
        }
    }

    public String getLine() {
        return line;
    }

    public int getLineNum() {
        return lineNum;
    }

    public int getPosition() {
        return currentPos;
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

    /*
    Salta a la siguiente linea
     */
    public void skipToNextLine() throws Exception {
        if (line != null) {
            currentPos = line.length() + 1;
        }
    }

    /*
    @return verdadero si esta al final de la linea, sino retorna falso
    @throws Exception si ocurrio un error
     */
    public boolean atEol() throws Exception{
        return (line != null) && (currentPos == line.length());
    }

    /*
    @return verdadero si esta al final del archivo, sino retorna falso
    @throws Exception si ocurrio un error
     */
    public boolean atEof() throws Exception {
        // Primera vez?
        if (currentPos == -2) {
            readLine();
        }

        return line == null;
    }
}
