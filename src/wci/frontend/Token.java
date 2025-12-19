package wci.frontend;

/*
Token
La clase del framework que representa un token devuelto por el scanner
 */

public class Token {
    protected TokenType token;  // Tipo de token especifico del lenguaje
    protected String text; // texto del token
    protected Object value; // valor del token
    protected Source source; // fuente
    protected int lineNum; // numero de linea de la linea fuente del token
    protected int position; // posicion del primer caracter del token

    /*
    Constructor
    @param source, la fuente de donde se buscaran los caracteres del token
    @throws una Exception si un error ocurrio
     */
    public Token(Source source) throws Exception {
        this.source = source;
        this.lineNum = source.getLineNum();
        this.position = source.getPosition();
        extract();
    }

    /*
    Metodo predefinido para extraer solo tokens de un caracter de la fuente
    Las subclases pueden sobrescribir este metodo para construir tokens
    especificos del lenguaje. Luego de extraer los tokens, la posicion de line
    de la fuente actual sera una mas adelante de la del caracter del ultimo token
    @throws una Exception si un error ocurrio
     */
    protected void extract() throws Exception {
        text = Character.toString(currentChar());
        value = null;
        nextChar(); // consume el caracter actual
    }

    /*
    Llama al metodo currentChar() de la fuente
    @return el caracter actual de la fuente
    @throws una Exception si un error ocurrio
     */
    protected char currentChar() throws Exception {
        return source.currentChar();
    }

    /*
    Llama al metodo nextChar() de la fuente
    @return el siguiente caracter de la fuente luego de avanzar
    @throws una Exception si un error ocurrio
     */
    protected char nextChar() throws Exception {
        return source.nextChar();
    }

    /*
    Llama al metodo peekChar() de la fuente
    @return el siguiente caracter de la fuente sin consumir el caracter actual
    @throws un Exception si un error ocurrio
     */
    protected char peekChar() throws Exception {
        return source.peekChar();
    }

    public String getText() {
        return text;
    }

    public Object getValue() {
        return value;
    }

    public Source getSource() {
        return source;
    }

    public int getLineNumber() {
        return lineNum;
    }

    public int getPosition() {
        return position;
    }

    public TokenType getToken() {
        return token;
    }
}
