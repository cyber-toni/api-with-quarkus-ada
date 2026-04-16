package util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import tech.ada.model.Jogo;

import java.io.InputStream;
import java.util.List;

public class JsonFileUtil {

    public static List<Jogo> lerJogosDoJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            InputStream inputStream = JsonFileUtil.class
                    .getResourceAsStream("/jogos.json");

            if (inputStream == null) {
                throw new RuntimeException("Arquivo jogos.json não encontrado");
            }

            return mapper.readValue(
                    inputStream,
                    new TypeReference<List<Jogo>>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Erro ao importar jogos do JSON");
        }
    }
}