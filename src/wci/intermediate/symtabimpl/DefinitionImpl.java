package wci.intermediate.symtabimpl;

import wci.intermediate.Definition;

/*
DefinitionImpl
Como una entrada de tabla de simbolos de Pascal esta definida
 */

public enum DefinitionImpl implements Definition {
    CONSTANT, ENUMERATION_CONSTANT("enumeration constant"),
    TYPE, VARIABLE, FIELD("record field"),
    VALUE_PARM("value parameter"), VAR_PARM("VAR parameter"),
    PROGRAM_PARM("program parameter"),
    PROGRAM, PROCEDURE, FUNCTION,
    UNDEFINED;

    private String text;

    /*
    Constructor
     */
    DefinitionImpl() {
        this.text = this.toString().toLowerCase();
    }

    /*
        Constructor
        @param text, el texto del codigo de definicion
         */
    DefinitionImpl(String text) {
        this.text = text;
    }

    /*
    Getter
    @return la cadena de texto del codigo de definicion
     */
    @Override
    public String getText() {
        return text;
    }
}
