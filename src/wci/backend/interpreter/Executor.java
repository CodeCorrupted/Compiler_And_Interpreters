package wci.backend.interpreter;

import wci.backend.Backend;
import wci.intermediate.ICode;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabStack;
import wci.message.Message;

import static wci.message.MessageType.INTERPRETER_SUMMARY;

public class Executor extends Backend {
    /*
    Procesa el codigo intermedio y la tabla de simbolos generados por el
    parser para ejecutar el programa fuente
    @param iCode, el codigo intermedio
    @param symTab, la tabla de simbolos
    @throws Exception, si un error ocurrio
     */
    public void process(ICode iCode, SymTabStack symTabStack) throws Exception {
        long startTime = System.currentTimeMillis();
        float elapsedTime = (System.currentTimeMillis() - startTime) / 1000f;
        int executionCount = 0;
        int runtimeErrors = 0;

        // Envia el mensaje resumido del interprete
        sendMessage(new Message(INTERPRETER_SUMMARY, new Number[] {executionCount, runtimeErrors, elapsedTime}));
    }
}
