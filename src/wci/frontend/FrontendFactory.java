package wci.frontend;

/*
FrontendFactory
Una clase fabrica que crea parsers para lenguajes fuente especificos
 */

import wci.frontend.pascal.PascalParserTD;
import wci.frontend.pascal.PascalScanner;

public class FrontendFactory {
    /*
    Crea un parser
    @param language, el nombre del lenguaje fuente (ej., "Pascal")
    @param type, el tipo del parser (ej., "top-down")
    @param source, el objeto fuente
    @return el parser
    @throws una Exception, si un error ocurrio
     */
    public static Parser createParser(String language, String type, Source source) throws Exception {
        if (language.equalsIgnoreCase("Pascal") && type.equalsIgnoreCase("top-down")) {
            Scanner scanner = new PascalScanner(source);
            return new PascalParserTD(scanner);
        } else if (!language.equalsIgnoreCase("Pascal")) {
            throw new Exception("Parser factory: Invalid language '" + language + "'");
        } else {
            throw new Exception("Parser factory: Invalid type '" + type + "'");
        }
    }
}
