package wci.message;

/*
MessageHandler
Una clase de apoyo en el que la clase productora de mensajes delega las
tareas de mantenimiento y notificacion a listeners
 */

import java.util.ArrayList;

public class MessageHandler {
    private Message message; // mensaje
    private ArrayList<MessageListener> listeners; // lista de listeners

    /*
    Constructor
     */
    public MessageHandler() {
        this.listeners = new ArrayList<MessageListener>();
    }

    /*
    Agrega un listener a la lista de listeners
    @param listener, el listener a agregar
     */
    public void addListener(MessageListener listener) {
        listeners.add(listener);
    }

    /*
    Borrar un listener de la lista de listeners
    @param listener, el listener a borrar
     */
    public void removeListener(MessageListener listener) {
        listeners.remove(listener);
    }

    /*
    Notifica a los listeners luego de definir el mensaje
    @param message, el mensaje a establecer
     */
    public void sendMessage(Message message) {
        this.message = message;
        notifyListeners();
    }

    /*
    Notifica a cada listener en la lista listener al llamar al metodo
    messageReceived() de los listeners.
     */
    private void notifyListeners() {
        for (MessageListener listener : listeners) {
            listener.messageReceived(message);
        }
    }
}
