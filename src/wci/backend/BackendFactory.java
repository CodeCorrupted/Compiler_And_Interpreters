package wci.backend;

/*
BackendFactory
Una clase fabrica que crea los componentes del interprete y compilador
 */

import wci.backend.compiler.CodeGenerator;
import wci.backend.interpreter.Executor;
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
}
