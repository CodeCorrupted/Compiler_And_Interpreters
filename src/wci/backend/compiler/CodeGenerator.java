package wci.backend.compiler;

import wci.backend.Backend;
import wci.intermediate.ICode;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabStack;
import wci.message.Message;

import static wci.message.MessageType.COMPILER_SUMMARY;

public class CodeGenerator extends Backend {
    /*
    Procesa el codigo intermedio y la tabla de simbolos generados por el
    parser para generar instrucciones en lenguaje maquina
    @param iCode, el codigo intermedio
    @param symTab, la tabla de simbolos
    @throws Exception, si un error ocurrio
     */
    public void process(ICode iCode, SymTabStack symTabStack) throws Exception {
        long startTime = System.currentTimeMillis();
        float elapsedTime = (System.currentTimeMillis() - startTime) / 1000f;
        int instructionCount = 0;
        // Envia el mensaje resumido del compilador
        sendMessage(new Message(COMPILER_SUMMARY, new Number[] {instructionCount, elapsedTime}));
    }
}
