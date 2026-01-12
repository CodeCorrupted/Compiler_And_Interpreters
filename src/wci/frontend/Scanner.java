package wci.frontend;

/*
Scanner
Una clase del framework independiente del lenguaje. Esta es la clase
abstracta de scanner
sera implementada por subclases especificas de lenguaje
 */

public abstract class Scanner {
    protected Source source;  // La fuente
    private Token currentToken;  // El token actual

    /*
    Constructor
    @param source, la fuente a ser usada con este scanner
     */
    public Scanner(Source source) {
        this.source = source;
    }

    /*
    @return el token actual
     */
    public Token currentToken(){
        return currentToken;
    }

    /*
    Retorna el siguiente token de la fuente.
    @return el siguiente token.
    @throws una Exception si un error ocurrio
     */
    public Token nextToken() throws Exception {
        currentToken = extractToken();
        return  currentToken;
    }

    /*
    Hace el trabajo de extraer y devolver el siguiente token de la fuente
    Implementado por las subclases de scanner
    @return el siguiente token
    @throws una Exception si un error ocurrio
     */
    protected abstract Token extractToken() throws Exception;

    /*
    Llama al metodo currentChar() de la fuente
    @return el caracter actual de la fuente.
    @throws una Exception si un error ocurrio
     */
    public char currentChar() throws Exception {
        return source.currentChar();
    }

    /*
    Llama al metodo nextChar() de la fuente
    @return el siguiente caracter de la fuente
    @throws una Exception si un error ocurrio
     */
    public char nextChar() throws Exception {
        return source.nextChar();
    }

    /*
    Salta a la siguiente linea
     */
    public void skipToNextLine() throws Exception {
        char ch = currentChar();

        while ((ch != Source.EOL) && (ch != Source.EOF)) {
            ch = nextChar();
        }

        // Consumir el EOL si corresponde
        if (ch == Source.EOL) {
            nextChar();
        }
    }

    /*
    Al final del archivo?
     */
    public boolean atEof() throws Exception {
        return currentChar() == Source.EOF;
    }

    /*
    Al final de la linea?
     */
    public boolean atEol() throws Exception {
        char ch = currentChar();
        return (ch == Source.EOF) || (ch == Source.EOL);
    }
}
