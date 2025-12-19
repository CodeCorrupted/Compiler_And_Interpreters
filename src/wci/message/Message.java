package wci.message;

/*
Mensaje
Formato del mensaje
 */

public class Message {
    private MessageType type;
    private Object body;

    /*
    Constructor
    @param type, el tipo del mensaje
    @param body, el cuerpo del mensaje
     */
    public Message(MessageType type, Object body) {
        this.type = type;
        this.body = body;
    }

    public MessageType getType() {
        return type;
    }

    public Object getBody() {
        return body;
    }
}
