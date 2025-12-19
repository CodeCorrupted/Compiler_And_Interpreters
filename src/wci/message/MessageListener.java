package wci.message;

public interface MessageListener {
    /*
    Llamado para recibir un mensaje enviado por un productor de mensajes
    @param message, el mensaje que fue enviado
     */
    public void messageReceived(Message message);
}
