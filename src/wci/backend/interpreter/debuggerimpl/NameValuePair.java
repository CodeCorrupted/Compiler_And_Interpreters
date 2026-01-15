package wci.backend.interpreter.debuggerimpl;

import wci.backend.interpreter.Cell;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/*
NameValuePair
El par de nombre de variable y su cadena de texto de valor usado por el depurador
 */

public class NameValuePair {
    private String variableName; // nombre de la variable
    private String valueString; // cadena de texto del valor de la variable

    /*
    Constructor
    @param variableName, el nombre de la variable
    @param value, el valor actual de la variable
     */
    protected NameValuePair(String variableName, Object value) {
        this.variableName = variableName;
        this.valueString = valueString(value);
    }

    private static final int MAX_DISPLAYED_ELEMENTS = 10;

    /*
    Convierte un valor a una cadena de texto del valor
    @param value, el valor
    @return la cadena de texto del valor
     */
    protected static String valueString(Object value) {
        StringBuilder buffer = new StringBuilder();

        // Valor indefinido
        if (value == null) {
            buffer.append("?");
        }

        // Desreferenciar un parametro VAR
        else if (value instanceof Cell) {
            buffer.append(valueString(((Cell) value).getValue()));
        }

        // Valor de arreglo
        else if (value instanceof Cell[]) {
            arrayValueString((Cell[]) value, buffer);
        }

        // Valor de record
        else if (value instanceof HashMap<?,?>) {
            recordValueString((HashMap) value, buffer);
        }

        // Valor de caracter
        else if (value instanceof Character) {
            buffer.append("'").append((Character) value).append("'");
        }

        // Valor numerico o booleano
        else {
            buffer.append(value.toString());
        }
        return buffer.toString();
    }

    /*
    Convertir un valor de arreglo a una cadena de texto del valor
    @param array, el arreglo
    @param buffer, el StringBuilder a usar
     */
    private static void arrayValueString(Cell array[], StringBuilder buffer) {
        int elementCount = 0;
        boolean first = true;
        buffer.append("[");

        // Cicla sobre cada elemento del arreglo hasta MAX_DISPLAYED_ELEMENTS veces
        for (Cell cell : array) {
            if (first) {
                first = false;
            } else {
                buffer.append(", ");
            }

            if (++elementCount <= MAX_DISPLAYED_ELEMENTS) {
                buffer.append(valueString(cell.getValue()));
            } else {
                buffer.append("...");
                break;
            }
        }

        buffer.append("]");
    }

    /*
    Convierte un record de valor a una cadena de texto de valor
    @param record, el record
    @param buffer, el StringBuilder a usar
     */
    private static void recordValueString(HashMap<String, Cell> record, StringBuilder buffer) {
        boolean first = true;
        buffer.append("{");

        Set<Map.Entry<String, Cell>> entries = record.entrySet();
        Iterator<Map.Entry<String, Cell>> it = entries.iterator();

        // Cicla sobre cada campo del record
        while(it.hasNext()) {
            Map.Entry<String, Cell> entry = it.next();

            if (first) {
                first = false;
            } else {
                buffer.append(", ");
            }

            buffer.append(entry.getKey()).append(": ").append(valueString(entry.getValue()));
        }

        buffer.append("}");
    }

    public String getVariableName() {
        return variableName;
    }

    public String getValueString() {
        return valueString;
    }
}
