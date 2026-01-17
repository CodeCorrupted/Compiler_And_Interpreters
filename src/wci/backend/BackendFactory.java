package wci.backend;

/*
BackendFactory
Una clase fabrica que crea los componentes del interprete y compilador
 */

import wci.backend.compiler.CodeGenerator;
import wci.backend.interpreter.Debugger;
import wci.backend.interpreter.DebuggerType;
import wci.backend.interpreter.Executor;
import wci.backend.interpreter.RuntimeStack;
import wci.backend.interpreter.debuggerimpl.CommandLineDebugger;
import wci.backend.interpreter.debuggerimpl.GUIDebugger;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;

public class BackendFactory {
    /*
    Crea un componente compilador o interprete back end
    @param operation, ya sea "compile" o "execute"
    @return un componente compilador o interprete back end
    @throws Exception, si un error ocurrio
     */
    public static Backend createBackend(String operation) throws Exception {
        if (operation.equalsIgnoreCase("compile")) {
            return new CodeGenerator();
        } else if (operation.equalsIgnoreCase("execute")) {
            return new Executor();
        } else {
            throw new Exception("Fabrica Backend: Operacion invalida '" + operation + "'");
        }
    }

    /*
    Crea un componente compilador o interprete back end
    @param operation, ya sea "compile" o "execute"
    @param inputPath, la ruta del archivo de datos de entrada
    @return un componente compilador o interprete back end
    @throws Exception, si un error ocurrio
     */
    public static Backend createBackend(String operation, String inputPath) throws Exception {
        if (operation.equalsIgnoreCase("compile")) {
            return new CodeGenerator();
        } else if (operation.equalsIgnoreCase("execute")) {
            return new Executor(inputPath);
        } else {
            throw new Exception("Fabrica Backend: Operacion invalida '" + operation + "'");
        }
    }

    /*
    Retorna el valor por defecto para un tipo de dato
    @param type, el tipo de dato
    @return el desciptor de tipo
     */
    public static Object defaultValue(TypeSpec type) {
        type = type.baseType();

        if (type == Predefined.integerType) {
            return new Integer(0);
        } else if (type == Predefined.realType) {
            return new Float(0.0f);
        } else if (type == Predefined.booleanType) {
            return new Boolean(false);
        } else if (type == Predefined.charType) {
            return new Character('#');
        } else {
            return new String("#");
        }
    }

    /*
    Crea un depurador
    @param type, el tipo de depurador (COMMAND_LINE o GUI)
    @param backend, el backend
    @param runtimeStack, la pila de ejecucion
    @return el depurador
     */
    public static Debugger createDebugger(DebuggerType type, Backend backend, RuntimeStack runtimeStack) {
        switch (type) {
            case COMMAND_LINE: {
                return new CommandLineDebugger(backend, runtimeStack);
            }

            case GUI: {
                return new GUIDebugger(backend, runtimeStack);
            }

            default: return null;
        }
    }
}
