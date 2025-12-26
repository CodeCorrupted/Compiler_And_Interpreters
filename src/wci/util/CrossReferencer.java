package wci.util;

import java.util.ArrayList;

import wci.intermediate.*;

import static wci.intermediate.symtabimpl.SymTabKeyImpl.*;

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
        printColumnHeadings();

        printSymTab(symTabStack.getLocalSymTab());
    }

    /*
    Imprime las cabeceras de las columnas
     */
    private void printColumnHeadings() {
        System.out.println();
        System.out.println(String.format(NAME_FORMAT, "Identifier" + NUMBERS_LABEL));
        System.out.println(String.format(NAME_FORMAT, "----------" + NUMBERS_UNDERLINE));
    }

    /*
    Imprime las entradas en una tabla de simbolos
    @param symTab, la tabla de simbolos
     */
    public void printSymTab(SymTab symTab) {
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
            System.out.println();
        }
    }
}
