package wci.util;

import java.util.ArrayList;

import wci.intermediate.*;
import wci.intermediate.symtabimpl.DefinitionImpl;
import wci.intermediate.typeimpl.TypeFormImpl;

import static wci.intermediate.symtabimpl.SymTabKeyImpl.*;
import static wci.intermediate.typeimpl.TypeKeyImpl.*;

/*
CrossReferencer
Genera una lista de referencia cruzada
 */

public class CrossReferencer {
    private static final int NAME_WIDTH = 16;

    private static final String NAME_FORMAT = "%-" + NAME_WIDTH + "s";
    private static final String NUMBERS_LABEL = " Line numbers   ";
    private static final String NUMBERS_UNDERLINE = " ------------   ";
    private static final String NUMBER_FORMAT = " %03d";

    private static final int LABEL_WIDTH = NUMBERS_LABEL.length();
    private static final int INDENT_WIDTH = NAME_WIDTH + LABEL_WIDTH;

    private static final StringBuilder INDENT = new StringBuilder(INDENT_WIDTH);
    static {
        for (int i = 0; i < INDENT_WIDTH; i++) {
            INDENT.append(" ");
        }
    }

    /*
    Imprime la tabla de referencia cruzada
    @param symTabStack, la pila de tablas de simbolos
     */
    public void print(SymTabStack symTabStack) {
        System.out.println("\n===== CROSS-REFERENCE TABLE =====");

        SymTabEntry programId = symTabStack.getProgramId();
        printRoutine(programId);
    }

    /*
    Imprime una tabla de referencia cruzada para una rutina
    @param routineId, la entrada de tabla de simbolos del identificador de rutina
     */
    private void printRoutine(SymTabEntry routineId) {
        Definition definition = routineId.getDefinition();
        System.out.println("\n*** " + definition.toString() + " " + routineId.getName() + " ***");
        printColumnHeadings();

        // Imprime las entradas en la tabla de simbolos de la rutina
        SymTab symTab = (SymTab) routineId.getAttribute(ROUTINE_SYMTAB);
        ArrayList<TypeSpec> newRecordTypes = new ArrayList<TypeSpec>();
        printSymTab(symTab, newRecordTypes);

        // Imprime tablas de referencia cruzada para cualquier record definido en la rutina
        if (newRecordTypes.size() > 0) {
            printRecords(newRecordTypes);
        }

        // Imprime cualquier procedimiento y funciones definidas en la rutina
        ArrayList<SymTabEntry> routineIds = (ArrayList<SymTabEntry>) routineId.getAttribute(ROUTINE_ROUTINES);
        if (routineIds != null) {
            for (SymTabEntry rtnId : routineIds) {
                printRoutine(rtnId);
            }
        }
    }

    /*
    Imprime las cabeceras de las columnas
     */
    private void printColumnHeadings() {
        System.out.println();
        System.out.println(String.format(NAME_FORMAT, "Identifier" + NUMBERS_LABEL + "Type specification"));
        System.out.println(String.format(NAME_FORMAT, "----------" + NUMBERS_UNDERLINE + "------------------"));
    }

    /*
    Imprime las entradas en una tabla de simbolos
    @param symTab, la tabla de simbolos
    @param recordTypes, la lista para llenar con especificaciones de tipo RECORD
     */
    private void printSymTab(SymTab symTab, ArrayList<TypeSpec> recordTypes) {
        // Cicla sobre la lista ordenada de entradas de tabla de simbolos
        ArrayList<SymTabEntry> sorted = symTab.sortedEntries();
        for (SymTabEntry entry : sorted) {
            ArrayList<Integer> lineNumbers = entry.getLineNumbers();

            // Por cada entrada, imprime el nombre del identificador
            // seguido de los numeros de linea
            System.out.print(String.format(NAME_FORMAT, entry.getName()));
            if (lineNumbers != null) {
                for (Integer lineNumber : lineNumbers) {
                    System.out.print(String.format(NUMBER_FORMAT, lineNumber));
                }
            }

            // Imprime la entrada de tabla de simbolos
            System.out.println();
            printEntry(entry, recordTypes);
        }
    }

    /*
    Imprime una entrada de tabla de simbolos
    @param entry, la entrada de tabla de simbolos
    @param recordTypes, la lista a llenar con especificaciones de tipo RECORD
     */
    private void printEntry(SymTabEntry entry, ArrayList<TypeSpec> recordTypes) {
        Definition definition = entry.getDefinition();
        int nestingLevel = entry.getSymTab().getNestingLevel();
        System.out.println(INDENT + "Defined as: " + definition.getText());
        System.out.println(INDENT + "Scope nesting level: " + nestingLevel);

        // Imprime la especificacion de tipo
        TypeSpec type = entry.getTypeSpec();
        printType(type);

        switch ((DefinitionImpl) definition) {

            case CONSTANT: {
                Object value = entry.getAttribute(CONSTANT_VALUE);
                System.out.println(INDENT + "Value = " + toString(value));

                // Imprime los detalles de tipo solo si el tipo es sin nombre
                if (type.getIdentifier() == null) {
                    printTypeDetail(type, recordTypes);
                }

                break;
            }

            case ENUMERATION_CONSTANT: {
                Object value = entry.getAttribute(CONSTANT_VALUE);
                System.out.println(INDENT + "Value = " + toString(value));

                break;
            }

            case TYPE: {
                // Imprime los detalles de tipo solo cuando el tipo esta primero definido
                if (entry == type.getIdentifier()) {
                    printTypeDetail(type, recordTypes);
                }

                break;
            }

            case VARIABLE: {
                // Imprime los detalles de tipo solo si el tipo es sin nombre
                if (type.getIdentifier() == null) {
                    printTypeDetail(type, recordTypes);
                }

                break;
            }
        }
    }

    /*
    Convierte un valor a cadena de texto
    @param value, el valor
    @return la cadena de texto
     */
    private String toString(Object value) {
        return value instanceof String ? "'" + (String) value + "'" : value.toString();
    }

    /*
    Imprime una especificacion de tipo
    @param type, la especificacion de tipo
     */
    private void printType(TypeSpec type) {
        if (type != null) {
            TypeForm form = type.getForm();
            SymTabEntry typeId = type.getIdentifier();
            String typeName = typeId != null ? typeId.getName() : "<unnamed>";

            System.out.println(INDENT + "Type form = " + form + ", Type id = " + typeName);
        }
    }

    private static final String ENUM_CONST_FORMAT = "%" + NAME_WIDTH + "s = %s";

    /*
    Imprime los detalles de una especificacion de tipo
    @param type, la especificacion de tipo
    @param recordTypes, la lista a llenar con especificaciones de tipo RECORD
     */
    private void printTypeDetail(TypeSpec type, ArrayList<TypeSpec> recordTypes) {
        TypeForm form = type.getForm();

        switch ((TypeFormImpl) form) {

            case ENUMERATION: {
                ArrayList<SymTabEntry> constantIds = (ArrayList<SymTabEntry>) type.getAttribute(ENUMERATION_CONSTANTS);

                System.out.println(INDENT + "--- Enumeration constants ---");

                // Imprime cada constante de enumeracion y su valor
                for (SymTabEntry constantId : constantIds) {
                    String name = constantId.getName();
                    Object value = constantId.getAttribute(CONSTANT_VALUE);

                    System.out.println(INDENT + String.format(ENUM_CONST_FORMAT, name, value));
                }

                break;
            }

            case SUBRANGE: {
                Object minValue = type.getAttribute(SUBRANGE_MIN_VALUE);
                Object maxValue = type.getAttribute(SUBRANGE_MAX_VALUE);
                TypeSpec baseTypeSpec = (TypeSpec) type.getAttribute(SUBRANGE_BASE_TYPE);

                System.out.println(INDENT + "--- Base Type ---");
                printType(baseTypeSpec);

                // Imprime los detalles de tipo base solo si el tipo es sin nombre
                if (baseTypeSpec.getIdentifier() == null) {
                    printTypeDetail(baseTypeSpec, recordTypes);
                }

                System.out.print(INDENT + "Range = ");
                System.out.println(toString(minValue) + ".." + toString(maxValue));

                break;
            }

            case ARRAY: {
                TypeSpec indexType = (TypeSpec) type.getAttribute(ARRAY_INDEX_TYPE);
                TypeSpec elementType = (TypeSpec) type.getAttribute(ARRAY_ELEMENT_TYPE);
                int count = (Integer) type.getAttribute(ARRAY_ELEMENT_COUNT);

                System.out.println(INDENT + "--- INDEX TYPE ---");
                printType(indexType);

                // Imprime los detalles de tipo indice solo si el tipo es sin nombre
                if (indexType.getIdentifier() == null) {
                    printTypeDetail(indexType, recordTypes);
                }

                System.out.println(INDENT + "--- ELEMENT TYPE ---");
                printType(elementType);
                System.out.println(INDENT.toString() + count + " elements");

                // Imprime los detales de tipo elemento solo si el tipo es sin nombre
                if (elementType.getIdentifier() == null) {
                    printTypeDetail(elementType, recordTypes);
                }

                break;
            }

            case RECORD: {
                recordTypes.add(type);
                break;
            }
        }
    }

    /*
    Imprime tablas de referencia cruzada para records definidos en la rutina
    @param recordTypes, la lista para llenar con especificaciones de tipo RECORD
     */
    private void printRecords(ArrayList<TypeSpec> recordTypes) {
        for (TypeSpec recordType : recordTypes) {
            SymTabEntry recordId = recordType.getIdentifier();
            String name = recordId != null ? recordId.getName() : "<unnamed>";

            System.out.println("\n--- RECORD " + name + " ---");
            printColumnHeadings();

            // Imprime las entradas en la tabla de simbolos del record
            SymTab symTab = (SymTab) recordType.getAttribute(RECORD_SYMTAB);
            ArrayList<TypeSpec> newRecordTypes = new ArrayList<TypeSpec>();
            printSymTab(symTab, newRecordTypes);

            // Imprime tablas de referencia cruzada para cualquier record anidado
            if (newRecordTypes.size() > 0) {
                printRecords(newRecordTypes);
            }
        }
    }
}
