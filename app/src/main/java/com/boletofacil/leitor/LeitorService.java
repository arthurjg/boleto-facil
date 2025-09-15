package com.boletofacil.leitor;

import java.io.IOException;
import java.util.List;

public class LeitorService {

    private final String REGEX = "\\d{5}\\.\\d{5}\\s\\d{5}\\.\\d{6}\\s\\d{5}\\.\\d{6}\\s\\d\\s\\d{14}";

    public String getCodigoBarras(List<String> fileContentLines) throws IOException {

        String codigoDeBarras = "";

        for(String line : fileContentLines){

            if(line.matches(REGEX)){
                codigoDeBarras = line;
                break;
            }
        }

        return codigoDeBarras;
    }

}
