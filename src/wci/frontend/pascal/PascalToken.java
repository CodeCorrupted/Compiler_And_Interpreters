package wci.frontend.pascal;

import wci.frontend.*;

/*
PascalToken
Clase base para las clases de token de Pascal
 */

public class PascalToken extends Token{
    /*
    Constructor
    @param source, la fuente de donde buscar los caracteres del token
    @throws Exception, si un error ocurrio
     */
    protected PascalToken(Source source) throws Exception {
        super(source);
    }
}
