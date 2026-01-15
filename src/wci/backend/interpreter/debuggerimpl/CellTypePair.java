package wci.backend.interpreter.debuggerimpl;

/*
CellTypePair
El par de celda de memoria y tipo de dato usado por el depurador
 */

import wci.backend.interpreter.Cell;
import wci.backend.interpreter.Debugger;
import wci.frontend.pascal.PascalTokenType;
import wci.intermediate.SymTab;
import wci.intermediate.SymTabEntry;
import wci.intermediate.TypeForm;
import wci.intermediate.TypeSpec;
import wci.intermediate.symtabimpl.Predefined;
import wci.intermediate.typeimpl.TypeFormImpl;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;

import static wci.frontend.pascal.PascalTokenType.*;
import static wci.intermediate.typeimpl.TypeFormImpl.ENUMERATION;
import static wci.intermediate.typeimpl.TypeFormImpl.SUBRANGE;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

public class CellTypePair {
    private Cell cell; // celda de memoria
    private TypeSpec type; // el tipo de dato
    private Debugger debugger; // el depurador padre

    /*
    Constructor
    @param type, el tipo de dato
    @param cell, la celda de memoria
    @param debugger, el depurador padre
    @throws Exception, si ocurrio un error
     */
    protected CellTypePair(TypeSpec type, Cell cell, Debugger debugger) throws Exception {
        this.type = type;
        this.cell = cell;
        this.debugger = debugger;

        parseVariable();
    }

    // Conjunto de sincronizacion para los modificadores de variable
    protected static final EnumSet<PascalTokenType> MODIFIER_SET = EnumSet.of(LEFT_BRACKET, DOT);

    /*
    Parsea una variable en el comando para obtener su celda de memoria
    @param type, el tipo de dato de la variable
    @param cell, la celda de memoria de la variable
    @throws Exception, si ocurrio un error
     */
    protected void parseVariable() throws Exception {
        TypeForm form = type.getForm();
        Object value = cell.getValue();

        // Cicla para processar sobscripts de arreglos y campos de records
        while (MODIFIER_SET.contains(debugger.currentToken().getType())) {
            if (form == TypeFormImpl.ARRAY) {
                parseArrayVariable((Cell[]) value);
            } else if (form == TypeFormImpl.RECORD) {
                parseRecordVariable((HashMap) value);
            }

            value = cell.getValue();
            form = type.getForm();
        }
    }

    /*
    Parsea una variable de arreglo
    @param array, la variable de arreglo
    @throws Exception si ocurrio un error
     */
    private void parseArrayVariable(Cell[] array) throws Exception {
        debugger.nextToken();

        int index = debugger.getInteger("Integer index expected.");
        int minValue = 0;
        TypeSpec indexType = (TypeSpec) type.getAttribute(ARRAY_INDEX_TYPE);

        rangeCheck(index, indexType, "Index out of range");
        type = (TypeSpec) type.getAttribute(ARRAY_ELEMENT_TYPE);

        if (indexType.getForm() == SUBRANGE) {
            minValue = (Integer) indexType.getAttribute(SUBRANGE_MIN_VALUE);
        }

        cell = array[index - minValue];

        if (debugger.currentToken().getType() == RIGHT_BRACKET) {
            debugger.nextToken();
        } else {
            throw new Exception("] expected");
        }
    }

    /*
    Parsea una variable record
    @param record, la variable record
    @throws Exception si ocurrio un error
     */
    private void parseRecordVariable(HashMap record) throws Exception {
        debugger.nextToken();

        String fieldName = debugger.getWord("Field name expected.");

        if (record.containsKey(fieldName)) {
            cell = (Cell) record.get(fieldName);
        } else {
            throw new Exception("Invalid field name.");
        }

        SymTab symTab = (SymTab) type.getAttribute(RECORD_SYMTAB);
        SymTabEntry id = symTab.lookup(fieldName);
        type = id.getTypeSpec();
    }

    /*
    Hace una revision de rango en un valor entero
    @param value, el valor
    @param type, el tipo de dato
    @param errorMessage, el mensaje de error si una excepcion es lanzada
    @throws Exception si ocurrio un error
     */
    private void rangeCheck(int value, TypeSpec type, String errorMessage) throws Exception {
        TypeForm form = type.getForm();
        Integer minValue = null;
        Integer maxValue = null;

        if (form == SUBRANGE) {
            minValue = (Integer) type.getAttribute(SUBRANGE_MIN_VALUE);
            maxValue = (Integer) type.getAttribute(SUBRANGE_MAX_VALUE);
        } else if (form == ENUMERATION) {
            ArrayList<SymTabEntry> constants = (ArrayList<SymTabEntry>) type.getAttribute(ENUMERATION_CONSTANTS);
            minValue = 0;
            maxValue = constants.size() - 1;
        }

        if ((minValue != null) && ((value < minValue) || (value > maxValue))) {
            throw new Exception(errorMessage);
        }
    }

    /*
    Establece el valor de la celda
    @param value, el valor
    @throws Exception si ocurrio un error
     */
    protected void setValue(Object value) throws Exception {
        if (((type.baseType() == Predefined.integerType) && (value instanceof Integer))
            || ((type.baseType() == Predefined.realType) && (value instanceof Float))
            || ((type.baseType() == Predefined.booleanType) && (value instanceof Boolean))
            || ((type.baseType() == Predefined.charType) && (value instanceof Character))) {
            if (type.baseType() == Predefined.integerType) {
                rangeCheck((Integer) value, type, "Value out of range.");
            }

            cell.setValue(value);
        } else {
            throw new Exception("Type mismatch.");
        }
    }

    public Cell getCell() {
        return cell;
    }

    public TypeSpec getType() {
        return type;
    }

    public Debugger getDebugger() {
        return debugger;
    }
}
