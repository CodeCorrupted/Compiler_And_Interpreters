import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import wci.frontend.*;
import wci.intermediate.*;
import wci.backend.*;
import wci.message.*;
import wci.util.CrossReferencer;
import wci.util.ParseTreePrinter;

import static wci.frontend.pascal.PascalTokenType.STRING;
import static wci.intermediate.symtabimpl.SymTabKeyImpl.ROUTINE_ICODE;
import static wci.message.MessageType.*;

/*
Pascal
Compila o interpreta un programa fuente Pascal
 */

public class Pascal {
    private Parser parser; // Parser independiente del lenguaje
    private Source source; // Scanner independiente del lenguaje
    private ICode iCode; // codigo intermedio generado
    private SymTabStack symTabStack; // tabla de simbolos generado
    private Backend backend; // backend
    private boolean intermediate; // verdadero para imprimir el codigo intermedio
    private boolean xref; // verdadero para imprimir el listado de referencias cruzadas
    private boolean lines; // verdadero para imprimir el rastreo de lineas fuente
    private boolean assign; // verdadero para imprimir el rastreo de asignaciones
    private boolean fetch; // verdadero para imprimir el rastreo de busquedas
    private boolean call; // verdadero para imprimir el rastreo de llamadas a rutinas
    private boolean returnn; // verdadero para imprimir el rastreo de retornos de rutinas


    /*
    Compila o interpreta un programa fuente Pascal
    @param operation, ya sea "compile" o "execute"
    @param filePath, ruta del archivo fuente
    @param flags, las opciones de la linea de comandos
     */
    public Pascal(String operation, String filepath, String flags) {
        try {
            intermediate = flags.indexOf('i') > -1;
            xref = flags.indexOf('x') > -1;
            lines = flags.indexOf('l') > -1;
            assign = flags.indexOf('a') > -1;
            fetch = flags.indexOf('f') > -1;
            call = flags.indexOf('c') > -1;
            returnn = flags.indexOf('r') > -1;
            source = new Source(new BufferedReader(new FileReader(filepath)));
            source.addMessageListener(new SourceMessageListener());
            parser = FrontendFactory.createParser("Pascal", "top-down", source);
            parser.addMessageListener(new ParserMessageListener());
            backend = BackendFactory.createBackend(operation);
            backend.addMessageListener(new BackendMessageListener());
            parser.parse();
            source.close();
            if (parser.getErrorCount() == 0) {
                symTabStack = parser.getSymTabStack();

                SymTabEntry programId = symTabStack.getProgramId();
                iCode = (ICode) programId.getAttribute(ROUTINE_ICODE);

                if (xref) {
                    CrossReferencer crossReferencer = new CrossReferencer();
                    crossReferencer.print(symTabStack);
                }

                if (intermediate) {
                    ParseTreePrinter treePrinter = new ParseTreePrinter(System.out);
                    treePrinter.print(symTabStack);
                }

                backend.process(iCode, symTabStack);
            }
        } catch (Exception ex) {
            System.out.println("*** Error de traduccion interna ***");
            ex.printStackTrace();
        }
    }

    /*
    Compila o interpreta un programa fuente Pascal
    @param operation, ya sea "compile" o "execute"
    @param filePath, ruta del archivo fuente
    @param inputPath, ruta del archivo de datos de entrada
    @param flags, las opciones de la linea de comandos
     */
    public Pascal(String operation, String filepath, String inputPath, String flags) throws Exception {
        try {
            intermediate = flags.indexOf('i') > -1;
            xref = flags.indexOf('x') > -1;
            lines = flags.indexOf('l') > -1;
            assign = flags.indexOf('a') > -1;
            fetch = flags.indexOf('f') > -1;
            call = flags.indexOf('c') > -1;
            returnn = flags.indexOf('r') > -1;

            source = new Source(new BufferedReader(new FileReader(filepath)));
            source.addMessageListener(new SourceMessageListener());

            parser = FrontendFactory.createParser("Pascal", "top-down", source);
            parser.addMessageListener(new ParserMessageListener());

            backend = BackendFactory.createBackend(operation, inputPath);
            backend.addMessageListener(new BackendMessageListener());

            parser.parse();
            source.close();

            if (parser.getErrorCount() == 0) {
                symTabStack = parser.getSymTabStack();

                SymTabEntry programId = symTabStack.getProgramId();
                iCode = (ICode) programId.getAttribute(ROUTINE_ICODE);

                if (xref) {
                    CrossReferencer crossReferencer = new CrossReferencer();
                    crossReferencer.print(symTabStack);
                }

                if (intermediate) {
                    ParseTreePrinter treePrinter = new ParseTreePrinter(System.out);
                    treePrinter.print(symTabStack);
                }

                backend.process(iCode, symTabStack);
            }
        } catch (Exception ex) {
            System.out.println("*** Error de traduccion interna ***");
            ex.printStackTrace();
        }
    }

    private static final String FLAGS = "[-ix]";
    private static final String USAGE = "Uso: Pascal execute|compile " + FLAGS + " <ruta del archivo fuente>";

    /*
    El metodo main.
    @param args, argumentos de la linea de comandos: "compile" o "execute", seguido
    por las flags opcionales, seguido por la ruta opcional del archivo fuente, seguido de
    la ruta opcional de un archivo de datos de entrada de ejecucion
     */

    public static void main(String[] args) {
        try {
            String operation = args[0];

            // Operacion
            if (!(operation.equalsIgnoreCase("compile") || operation.equalsIgnoreCase("execute"))) {
                throw new Exception();
            }

            int i = 0;
            String flags = "";

            //Flags
            while ((++i < args.length) && (args[i].charAt(0) == '-')) {
                flags += args[i].substring(1);
            }

            String sourcePath = null;
            String inputPath = null;

            // ruta de la fuente
            if (i < args.length) {
                sourcePath = args[i];
            } else {
                throw new Exception();
            }

            // Ruta del archivo de datos de entrada de ejecucion
            if (++i < args.length) {
                inputPath = args[i];

                File inputFile = new File(inputPath);
                if (! inputFile.exists()) {
                    System.out.println("Input file '" + inputFile + "' does not exist.");
                    throw new Exception();
                }
            }

            new Pascal(operation, sourcePath, inputPath, flags);
        } catch (Exception ex) {
            System.out.println(USAGE);
        }
    }

    private static final String SOURCE_LINE_FORMAT = "%03d %s";

    /*
    Listener para los mensajes de la fuente
     */
    private class SourceMessageListener implements MessageListener {
        /*
        Llamado por la fuente cuando produce un mensaje
        @param message, el mensaje
         */
        public void messageReceived(Message message) {
            MessageType type = message.getType();
            Object body[] = (Object[]) message.getBody();
            switch (type) {
                case SOURCE_LINE: {
                    int lineNumber = (Integer) body[0];
                    String lineText = (String) body[1];
                    System.out.println(String.format(SOURCE_LINE_FORMAT, lineNumber, lineText));
                    break;
                }
            }
        }
    }

    private static final String PARSER_SUMMARY_FORMAT = "\n%,20d lineas fuente." + "\n%,20d errores de sintaxis." + "\n%,20.2f segundos de tiempo total de parseo\n";
    private static final String TOKEN_FORMAT = ">>> %-15s line=%03d, pos=%2d, text=\"%s\"";
    private static final String VALUE_FORMAT = ">>>              value=%s";
    private static final int PREFIX_WIDTH = 5;

    /*
    Listener para los mensajes de parseo
     */
    private class ParserMessageListener implements MessageListener {
        /*
        Llamado por el parser cuando produce un mensaje
        @param message, el mensaje
         */
        public void messageReceived(Message message) {
            MessageType type = message.getType();
            switch (type) {
                case TOKEN: {
                    Object body[] = (Object[]) message.getBody();
                    int line = (Integer) body[0];
                    int position = (Integer) body[1];
                    TokenType tokenType = (TokenType) body[2];
                    String tokenText = (String) body[3];
                    Object tokenValue = body[4];

                    System.out.println(String.format(TOKEN_FORMAT, tokenType, line, position, tokenText));
                    if (tokenValue != null) {
                        if (tokenType == STRING) {
                            tokenValue = "\"" + tokenValue + "\"";
                        }
                        System.out.println(String.format(VALUE_FORMAT, tokenValue));
                    }
                    break;
                }
                case SYNTAX_ERROR: {
                    Object body[] = (Object[]) message.getBody();
                    int lineNumber = (Integer) body[0];
                    int position = (Integer) body[1];
                    String tokenText = (String) body[2];
                    String errorMessage = (String) body[3];

                    int spaceCount = PREFIX_WIDTH + position;
                    StringBuilder flagBuffer = new StringBuilder();
                    // Agrega espacios hasta la posicion del error
                    for (int i = 1; i < spaceCount ; i++) {
                        flagBuffer.append(' ');
                    }

                    // Un puntero al error seguido del mensaje de error
                    flagBuffer.append("^\n*** ").append(errorMessage);

                    // Si hay, texto del token erroneo
                    if (tokenText != null) {
                        flagBuffer.append(" [at \"").append(tokenText).append("\"]");
                    }
                    System.out.println(flagBuffer.toString());
                    break;
                }
                case PARSER_SUMMARY: {
                    Number body[] = (Number[]) message.getBody();
                    int statementCount = (Integer) body[0];
                    int syntaxErrors = (Integer) body[1];
                    float elapsedTime = (Float) body[2];
                    System.out.printf(PARSER_SUMMARY_FORMAT, statementCount, syntaxErrors, elapsedTime);
                    break;
                }
            }
        }
    }

    private static final String INTERPRETER_SUMMARY_FORMAT = "\n%,20d sentencias ejecutadas." + "\n%,20d errores en tiempo de ejecucion." + "\n%,20.2f segundos de tiempo de ejecucion total.\n";
    private static final String COMPILER_SUMMARY_FORMAT = "\n%,20d instrucciones generadas." + "\n%,20.2f segundos en total de tiempo de generacion del codigo.\n";
    private static final String LINE_FORMAT = ">>> AT LINE %03d\n";
    private static final String ASSIGN_FORMAT = ">>> AT LINE %03d: %s = %s\n";
    private static final String FETCH_FORMAT = ">>> AT LINE %03d: %s : %s\n";
    private static final String CALL_FORMAT = ">>> AT LINE %03d: CALL %s\n";
    private static final String RETURN_FORMAT = ">>> AT LINE %03d: RETURN FROM %s\n";

    /*
    Listener para los mensajes del backend
     */
    private class BackendMessageListener implements MessageListener {
        public boolean firstOutputMessage;

        public BackendMessageListener() {
            this.firstOutputMessage = true;
        }

        /*
        Llamado por el backend cuando sea que produce un mensaje.
        @param message, el mensaje
         */
        public void messageReceived(Message message) {
            MessageType type = message.getType();
            switch (type) {
                case INTERPRETER_SUMMARY: {
                    Number body[] = (Number[]) message.getBody();
                    int executionCount = (Integer) body[0];
                    int runtimeErrors = (Integer) body[1];
                    float elapsedTime = (Float) body[2];
                    System.out.printf(INTERPRETER_SUMMARY_FORMAT, executionCount, runtimeErrors, elapsedTime);
                    break;
                }
                case COMPILER_SUMMARY: {
                    Number body[] = (Number[]) message.getBody();
                    int instructionCount = (Integer) body[0];
                    float elapsedTime = (Float) body[1];
                    System.out.printf(COMPILER_SUMMARY_FORMAT, instructionCount, elapsedTime);
                    break;
                }

                case SOURCE_LINE: {
                    if (lines) {
                        int lineNumber = (Integer) message.getBody();

                        System.out.printf(LINE_FORMAT, lineNumber);
                    }
                    break;
                }

                case ASSIGN: {
                    if (assign) {
                        Object body[] = (Object[]) message.getBody();
                        int lineNumber = (Integer) body[0];
                        String variableName = (String) body[1];
                        Object value = body[2];

                        System.out.printf(ASSIGN_FORMAT, lineNumber, variableName, value);
                    }
                    break;
                }

                case FETCH: {
                    if (fetch) {
                        Object body[] = (Object[]) message.getBody();
                        int lineNumber = (Integer) body[0];
                        String variableName = (String) body[1];
                        Object value = body[2];

                        System.out.printf(FETCH_FORMAT, lineNumber, variableName, value);
                    }
                    break;
                }

                case CALL: {
                    if (call) {
                        Object body[] = (Object[]) message.getBody();
                        int lineNumber = (Integer) body[0];
                        String routineName = (String) body[1];

                        System.out.printf(CALL_FORMAT, lineNumber, routineName);
                    }
                    break;
                }

                case RETURN: {
                    if (returnn) {
                        Object body[] = (Object[]) message.getBody();
                        int lineNumber = (Integer) body[0];
                        String routineName = (String) body[1];

                        System.out.printf(RETURN_FORMAT, lineNumber, routineName);
                    }
                    break;
                }

                case RUNTIME_ERROR: {
                    Object body[] = (Object[]) message.getBody();
                    String errorMessage = (String) body[0];
                    Integer lineNumber = (Integer) body[1];

                    System.out.print("*** RUNTIME ERROR");
                    if (lineNumber != null) {
                        System.out.print(" AT LINE " + String.format("%03d", lineNumber));
                    }
                    System.out.println(": " + errorMessage);
                    break;
                }
            }
        }
    }
}