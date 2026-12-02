package modelo;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Actions {
    private static final Pattern PADRAO_FOLLOWING = Pattern.compile("\"title\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern PADRAO_FOLLOWERS = Pattern.compile("\"value\"\\s*:\\s*\"([^\"]+)\"");

    public Set<String> lerComPadrao(Path arquivo, Pattern padrao) throws IOException {
        Set<String> lidos = new LinkedHashSet<>();
        try (BufferedReader buffer = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = buffer.readLine()) != null) {
                Matcher matcher = padrao.matcher(linha);
                if (matcher.find()) {
                    String normalizado = Username.normalizar(matcher.group(1));
                    if (normalizado != null) {
                        lidos.add(normalizado);
                    }
                }
            }
        }
        return lidos;
    }

    public Set<String> jsonFollowing(Path arquivo) throws IOException {
        return lerComPadrao(arquivo, PADRAO_FOLLOWING);
    }

    public Set<String> jsonFollowers(Path arquivo) throws IOException {
        return lerComPadrao(arquivo, PADRAO_FOLLOWERS);
    }

    public Set<String> jsonNotFollower(Path arquivoFollowing, Path arquivoFollowers) throws IOException {
        Set<String> following = jsonFollowing(arquivoFollowing);
        Set<String> followers = jsonFollowers(arquivoFollowers);
        Set<String> notFollower = new LinkedHashSet<>();

        for (String user : following) {
            if (!followers.contains(user)) {
                notFollower.add(user);
            }
        }
        return notFollower;
    }
}