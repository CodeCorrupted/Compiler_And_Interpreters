package wci.backend.interpreter;

/*
RuntimeErrorHandler
Manejador de errores en tiempo de ejecucion para el interprete backend
 */

import wci.backend.Backend;
import wci.intermediate.ICodeNode;
import wci.message.Message;

import static wci.intermediate.icodeimpl.ICodeKeyImpl.LINE;
import static wci.message.MessageType.RUNTIME_ERROR;

public class RuntimeErrorHandler {
    private static final int MAX_ERRORS = 5;

    private static int errorCount = 0; // conteo de errores en tiempo de ejecucion

    /*
    Señala un error en tiempo de ejecucion
    @param node, el nodo root de la sentencia o expresion ofensiva
    @param errorCode, el codigo de error en tiempo de ejecucion
    @param backend, el procesador backend
     */
    public void flag(ICodeNode node, RuntimeErrorCode errorCode, Backend backend) {
        String lineNumber = null;

        // Busca el nodo de sentencia antecesora con un atributo de numero de linea
        while ((node != null) && (node.getAttribute(LINE) == null)) {
            node = node.getParent();
        }

        // Notifica a los listeners del interprete
        backend.sendMessage(new Message(RUNTIME_ERROR, new Object[] {errorCode.toString(), (Integer) node.getAttribute(LINE)}));

        if (++errorCount > MAX_ERRORS) {
            System.out.println("*** ABORTED AFTER TOO MANY ERRORS. ");
            System.exit(-1);
        }
    }

    public static int getErrorCount() {
        return errorCount;
    }
}
