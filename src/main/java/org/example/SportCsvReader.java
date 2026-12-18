package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SportCsvReader {
    private static final Pattern ROW_PATTERN = Pattern.compile(
            "^(\\d+),\"?(.*?)\"?,\"([^\"]*)\",\"?(.*?)\"?,\"?(\\d{2}\\.\\d{2}\\.\\d{4}|)\"?$"
    );

    public List<SportObject> read(Path csvPath) throws IOException {
        List<SportObject> result = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)){
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty()) {
                    continue;
                }

                Matcher matcher = ROW_PATTERN.matcher(line);
                if (!matcher.matches()) {
                    continue;
                }

                int number = Integer.parseInt(matcher.group(1));
                String name = cleanQuotes(matcher.group(2));
                String region = normalizeRegion(cleanQuotes(matcher.group(3)));
                String address = cleanQuotes(matcher.group(4));
                String regDate = cleanQuotes(matcher.group(5));

                if (name.isEmpty() || region.isEmpty()) {
                    continue;
                }

                result.add(new SportObject(number, name, region, address, regDate));

            }
        }

        return result;
    }

    private String cleanQuotes(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replaceAll("^\"|\"$", "")
                .replace("\"\"", "\"")
                .strip();
    }


    private String normalizeRegion(String region) {
        return region
                .replaceFirst("(?i)^г\\.\\s*", "")
                .replaceAll("\\s+", " ")
                .strip();
    }
}
