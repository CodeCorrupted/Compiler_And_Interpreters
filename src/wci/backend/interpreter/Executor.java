package wci.backend.interpreter;

import wci.backend.Backend;
import wci.backend.interpreter.executors.StatementExecutor;
import wci.intermediate.ICode;
import wci.intermediate.ICodeNode;
import wci.intermediate.SymTabStack;
import wci.message.Message;

import static wci.message.MessageType.INTERPRETER_SUMMARY;

public class Executor extends Backend {
    protected static int executionCount;
    protected static RuntimeErrorHandler errorHandler;

    static {
        executionCount = 0;
        errorHandler = new RuntimeErrorHandler();
    }

    /*
    Constructor para las subclases
    @param parent, el padre del ejecutor
     */
    public Executor(Executor parent) {
        super();
    }

    /*
    Constructor
    Un constructor vacio para que lo use la clase BackendFactory
     */
    public Executor(){}

    /*
    Ejecuta el programa fuente al procesar el codigo intermedio
    y la pila de tablas de simbolos generados por el parser
    @param iCode, el codigo intermedio
    @param symTabStack, la tabla de simbolos
    @throws Exception, si un error ocurrio
     */
    public void process(ICode iCode, SymTabStack symTabStack) throws Exception {
        this.symTabStack = symTabStack;
        this.iCode = iCode;

        long startTime = System.currentTimeMillis();

        // Obten el nodo root del codigo intermedio y ejecuta
        ICodeNode rootNode = iCode.getRoot();
        StatementExecutor statementExecutor = new StatementExecutor(this);
        statementExecutor.execute(rootNode);

        float elapsedTime = (System.currentTimeMillis() - startTime) / 1000f;
        int runtimeErrors = errorHandler.getErrorCount();

        // Envia el mensaje de resumen del interprete
        sendMessage(new Message(INTERPRETER_SUMMARY, new Number[] {executionCount, runtimeErrors, elapsedTime}));
    }

    public static int getExecutionCount() {
        return executionCount;
    }

    public static RuntimeErrorHandler getErrorHandler() {
        return errorHandler;
    }
}
