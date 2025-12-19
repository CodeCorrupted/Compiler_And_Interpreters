package wci.frontend;

/*
EofToken
El token generico de fin de archivo
 */

public class EofToken extends Token{
    /*
    Constructor
    @param source, la fuente de donde buscara los caracteres subsecuentes
    @throws una Exception si un error ocurrio
     */
    public EofToken(Source source) throws Exception {
        super(source);
    }

    /*
    No hace nada. No consume caracteres fuente
    @param source, la fuente de donde buscara los caracteres del token
    @throws una Exception si un error ocurrio
     */
    protected void extract(Source source) throws Exception {

    }
}
