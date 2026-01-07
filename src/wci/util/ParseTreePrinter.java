package wci.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.io.PrintStream;

import wci.intermediate.*;
import wci.intermediate.icodeimpl.*;

import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_ICODE;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_ROUTINES;

/*
ParseTreePrinter
Imprime un arbol de parseo
 */

public class ParseTreePrinter {
    private static final int INDENT_WIDTH = 4;
    private static final int LINE_WIDTH = 80;

    private PrintStream ps; // Stream de la impresion de la salida
    private int length; // largo de linea de la salida
    private String indent; // espacios de identacion
    private String indentation; // identacion de una linea
    private StringBuilder line; // linea de salida

    /*
    Constructor
    @param ps, el stream de impresion de salida
     */
    public ParseTreePrinter(PrintStream ps) {
        this.ps = ps;
        this.length = 0;
        this.indentation = "";
        this.line = new StringBuilder();

        // La identacion es INDENT_WIDTH espacios
        this.indent = "";
        for (int i = 0; i < INDENT_WIDTH; i++) {
            this.indent += " ";
        }
    }

    /*
    Imprime el codigo intermedio como un arbol de parseo
    @param symTabStack, la pila de tablas de simbolos
     */
    public void print(SymTabStack symTabStack) {
        ps.println("\n===== INTERMEDIATE CODE =====");

        SymTabEntry programId = symTabStack.getProgramId();
        printRoutine(programId);
    }

    /*
    Imprime el arbol de parseo para una rutina
    @param routineId, la entrada de tabla de simbolos del identificador de rutina
     */
    private void printRoutine(SymTabEntry routineId) {
        Definition definition = routineId.getDefinition();
        System.out.println("\n*** " + definition.toString() + " " + routineId.getName() + " ***\n");

        // Imprime el codigo intermedio en la entrada de tabla de simbolos de la rutina
        ICode iCode = (ICode) routineId.getAttribute(ROUTINE_ICODE);
        if (iCode.getRoot() != null) {
            printNode((ICodeNodeImpl) iCode.getRoot());
        }

        // Imprime cualquier proceso y función definido en la rutina
        ArrayList<SymTabEntry> routineIds = (ArrayList<SymTabEntry>) routineId.getAttribute(ROUTINE_ROUTINES);
        if (routineIds != null) {
            for (SymTabEntry rtnId : routineIds) {
                printRoutine(rtnId);
            }
        }
    }

    /*
    Imprime un nodo del arbol de parseo
    @param node, el nodo del arbol de parseo
     */
    private void printNode(ICodeNodeImpl node) {
        // Etiqueta de apertura
        append(indentation);
        append("<" + node.toString());

        printAttributes(node);
        printTypeSpec(node);
        ArrayList<ICodeNode> childNodes = node.getChildren();

        // Imprime los hijos del nodo seguido de una etiqueta de cierre
        if ((childNodes != null) && (childNodes.size() > 0)) {
            append(">");
            printLine();

            printChildNodes(childNodes);
            append(indentation);
            append("</" + node.toString() + ">");
        } else { // Sin hijos, cierra la etiqueta
            append(" ");
            append("/>");
        }

        printLine();
    }

    /*
    Imprime los atributos de un nodo del arbol de parseo
    @param node, el nodo del arbol de parseo
     */
    private void printAttributes(ICodeNodeImpl node) {
        String saveIdentation = indentation;
        indentation += indent;

        Set<Map.Entry<ICodeKey, Object>> attributes = node.entrySet();
        Iterator<Map.Entry<ICodeKey, Object>> it = attributes.iterator();

        // itera para imprimir cada atributo
        while (it.hasNext()) {
            Map.Entry<ICodeKey, Object> attribute = it.next();
            printAttribute(attribute.getKey().toString(), attribute.getValue());
        }

        indentation = saveIdentation;
    }

    /*
    Imprime un atributo de nodo como key="value".
    @param keyString, la cadena de texto de la key
    @param value, el valor
     */
    private void printAttribute(String keyString, Object value) {
        // si el valor es una entrada de la tabla de simbolos, usa el nombre del identificador
        // sino, solo usa la cadena de texto del valor
        boolean isSymTabEntry = value instanceof SymTabEntry;
        String valueString =  isSymTabEntry ? ((SymTabEntry) value).getName() : value.toString();

        String text = keyString.toLowerCase() + "=\"" + valueString + "\"";
        append(" ");
        append(text);

        // incluye el nivel de anidacion del identificador
        if (isSymTabEntry) {
            int level = ((SymTabEntry) value).getSymTab().getNestingLevel();
            printAttribute("LEVEL", level);
        }
    }

    /*
    Imrpime los nodos hijos de un nodo del arbol de parseo
    @param childNodes, el ArrayList de los nodos hijos
     */
    private void printChildNodes(ArrayList<ICodeNode> childNodes) {
        String saveIndentation = indentation;
        indentation += indent;

        for (ICodeNode child : childNodes) {
            printNode((ICodeNodeImpl) child);
        }

        indentation = saveIndentation;
    }

    /*
    Imprime la especificacion del tipo de un nodo del arbol de parseo
    @param node, el nodo del arbol de parseo
     */
    private void printTypeSpec(ICodeNodeImpl node) {
        TypeSpec typeSpec = node.getTypeSpec();

        if (typeSpec != null) {
            String saveMargin = indentation;
            indentation += indent;

            String typeName;
            SymTabEntry typeId = typeSpec.getIdentifier();

            // Tipo nombrado: imprime el nombre del identificador de tipo
            if (typeId != null) {
                typeName = typeId.getName();
            }

            // Tipo sin nombre: Imprime un nombre de identificador de tipo artificial
            else {
                int code = typeSpec.hashCode() + typeSpec.getForm().hashCode();
                typeName = "$anon_" + Integer.toHexString(code);
            }

            printAttribute("TYPE_ID", typeName);
            indentation = saveMargin;
        }
    }

    /*
    Agrega texto para la linea de salida
    @param text, el texto a agregar
     */
    private void append(String text) {
        int textLength = text.length();
        boolean lineBreak = false;

        // Separa las lineas que son muy largas
        if (length + textLength > LINE_WIDTH) {
            printLine();
            line.append(indentation);
            length = indentation.length();
            lineBreak = true;
        }

        // Pega el texto
        if (!(lineBreak && text.equals(" "))) {
            line.append(text);
            length += textLength;
        }
    }

    /*
    Imprime la linea de salida
     */
    private void printLine() {
        if (length > 0) {
            ps.println(line);
            line.setLength(0);
            length = 0;
        }
    }
}
