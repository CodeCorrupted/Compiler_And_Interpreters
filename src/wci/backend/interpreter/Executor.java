package wci.backend.interpreter;

import wci.backend.Backend;
import wci.backend.BackendFactory;
import wci.backend.interpreter.executors.CallDeclaredExecutor;
import wci.backend.interpreter.memoryimpl.MemoryFactory;
import wci.frontend.Scanner;
import wci.frontend.Source;
import wci.frontend.pascal.PascalScanner;
import wci.intermediate.*;
import wci.message.Message;

import java.io.*;

import static wci.backend.interpreter.DebuggerType.COMMAND_LINE;
import static wci.backend.interpreter.DebuggerType.GUI;
import static wci.intermediate.icodeimpl.ICodeKeyImpl.ID;
import static wci.intermediate.icodeimpl.ICodeNodeTypeImpl.CALL;
import static wci.message.MessageType.INTERPRETER_SUMMARY;
/*
Executor
El ejecutor para un interprete back end
 */

public class Executor extends Backend {
    protected static int executionCount;
    protected static RuntimeStack runtimeStack;
    protected static RuntimeErrorHandler errorHandler;

    protected static Scanner standardIn; // entrada entandar
    protected static PrintWriter standardOut; // salida entandar

    protected Debugger debugger; // depurador a nivel de codigo fuente interactivo

    static {
        executionCount = 0;
        runtimeStack = MemoryFactory.createRuntimeStack();
        errorHandler = new RuntimeErrorHandler();
        standardOut = new PrintWriter(new PrintStream(System.out));
    }

    /*
    Constructor
     */
    public Executor(String inputPath) {
        try {
            standardIn = inputPath != null ?
                        new PascalScanner(new Source(new BufferedReader(new FileReader(inputPath)))) :
                        new PascalScanner(new Source(new BufferedReader(new InputStreamReader(System.in))));
        } catch (IOException ignored) {}

        //debugger = BackendFactory.createDebugger(COMMAND_LINE, this, runtimeStack);
        debugger = BackendFactory.createDebugger(GUI, this, runtimeStack);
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
        long startTime = System.currentTimeMillis();

        SymTabEntry programId = symTabStack.getProgramId();

        // Construye un nodo CALL artificial para el programa principal
        ICodeNode callNode = ICodeFactory.createICodeNode(CALL);
        callNode.setAttribute(ID, programId);

        // Ejecuta el programa principal
        CallDeclaredExecutor callExecutor = new CallDeclaredExecutor(this);
        callExecutor.execute(callNode);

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
