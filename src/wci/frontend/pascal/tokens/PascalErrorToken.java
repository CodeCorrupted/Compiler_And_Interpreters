package wci.frontend.pascal.tokens;

import wci.frontend.*;
import wci.frontend.pascal.*;

import static wci.frontend.pascal.PascalTokenType.*;

/*
PascalErrorToken
token de error de Pascal
 */

public class PascalErrorToken extends PascalToken{
    /*
    Constructor
    @param source, la fuente de donde buscar los subsecuentes caracteres
    @param errorCode, el codigo de error
    @param tokenText, el texto del token erroneo
    @throws Exception, si un error ocurrio
     */
    public PascalErrorToken(Source source, PascalErrorCode errorCode, String tokenText) throws Exception {
        super(source);
        this.text = tokenText;
        this.type = ERROR;
        this.value = errorCode;

    }

    /*
        No hace nada. No consume ningun caracter fuente.
        @throws Exception si un error ocurrio
         */
    protected void extract() throws Exception {}
}
