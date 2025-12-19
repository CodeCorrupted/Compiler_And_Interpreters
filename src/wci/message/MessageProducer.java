package wci.message;

public interface MessageProducer {
    /*
    Agrega un listener (escucha) a la lista listener
    @param listener, el listener a agregar
     */
    public void addMessageListener(MessageListener listener);

    /*
    Borra un listener de la lista listener
    @param listener, el listener a borrar
     */
    public void removeMessageListener(MessageListener listener);

    /*
    Notifica a los listener luego de establecer el mensaje
    @param message, el mensaje a establecer
     */
    public void sendMessage(Message message);
}
