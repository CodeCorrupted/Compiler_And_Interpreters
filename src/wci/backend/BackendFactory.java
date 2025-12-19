package wci.backend;

/*
BackendFactory
Una clase fabrica que crea los componentes del interprete y compilador
 */

import wci.backend.compiler.CodeGenerator;
import wci.backend.interpreter.Executor;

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
}
