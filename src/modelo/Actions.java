package modelo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Actions {
    public Set<String> jsonReader(Pattern pattern, BufferedReader buffer) throws IOException {
        Set<String> read = new LinkedHashSet<>();
        String line;
        while ((line = buffer.readLine()) != null) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.find()) {
                String username = matcher.group(1);
                read.add(username);
            }
        }
        return read;
    }

    public Set<String> jsonFollowing() {
        Set<String> following = new LinkedHashSet<>();

        String regex = "\"title\"\\s*:\\s*\"([^\"]+)\"";
        Pattern pattern = Pattern.compile(regex);
        String path = "\\\\wsl.localhost\\Ubuntu\\home\\vinicius\\ProjetoInstagram\\InstagramAnalyser\\src\\modelo\\following.json";

        try (BufferedReader buffer = new BufferedReader(new FileReader(path))) {
            following = jsonReader(pattern, buffer);
        } catch (Exception e) {
            e.printStackTrace();

        }

        return following;
    }

    public Set<String> jsonFollowers() {
        Set<String> followers = new LinkedHashSet<>();

        String regex = "\"value\"\\s*:\\s*\"([^\"]+)\"";
        Pattern pattern = Pattern.compile(regex);
        String path = "\\\\wsl.localhost\\Ubuntu\\home\\vinicius\\ProjetoInstagram\\InstagramAnalyser\\src\\modelo\\followers_1.json";

        try (BufferedReader buffer = new BufferedReader(new FileReader(path))) {
            followers = jsonReader(pattern, buffer);
        } catch (Exception e) {
            e.printStackTrace();

        }

        return followers;
    }

    public Set<String> jsonNotFollower() {
        Set<String> following = jsonFollowing();
        Set<String> followers = jsonFollowers();
        Set<String> notFollower = new LinkedHashSet<>();

        for (String user : following) {
            if (!followers.contains(user)) {
                notFollower.add(user);
                System.out.println(user);
            }
        }
        return notFollower;
    }
}
