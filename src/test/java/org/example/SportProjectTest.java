package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SportProjectTest {

    @TempDir
    Path tempDir;

    @Test
    void testCsvReaderParsingAndNormalization() throws Exception {
        Path csv = tempDir.resolve("test_sports.csv");
        List<String> lines = List.of(
                "\"Номер\",\"Наименование\",\"Субъект РФ\",\"Полный адрес\",\"Дата занесения в реестр\"",
                "1,\"СК \"\"Крылатское\"\"\",\"г. Москва\",\"Крылатская ул, 16, Москва, Россия, 121609\",\"17.11.2011\"",
                "2,,,\"Россия\",",
                "3,\"Стадион \"\"Звезда\"\"\",\"Московская область\",\"Кирова, 24, Химки, Россия, 141400\",\"26.11.2012\""
        );
        Files.write(csv, lines, StandardCharsets.UTF_8);

        SportCsvReader reader = new SportCsvReader();
        List<SportObject> objects = reader.read(csv);

        assertEquals(2, objects.size(), "Пустая строка должна быть пропущена");
        assertEquals("СК \"Крылатское\"", objects.get(0).getName());
        assertEquals("Москва", objects.get(0).getRegion(), "г. Москва должна нормализоваться в Москва");
        assertEquals("Московская область", objects.get(1).getRegion());
    }

    @Test
    void testRepositoryQueries3NF() throws Exception {
        Path dbFile = tempDir.resolve("test.db");
        SportRepository repo = getSportRepository(dbFile);

        assertEquals(3, repo.getCountByRegionMergedMoscow().get("Москва и Московская область"));
        assertEquals(4.0 / 3.0, repo.getAverageObjectsPerRegion(), 0.01);

        Map<String, Integer> top3 = repo.getTop3Regions();
        assertEquals(3, top3.size());
        assertEquals("Москва", top3.keySet().iterator().next());
    }

    private static SportRepository getSportRepository(Path dbFile) throws SQLException {
        SportRepository repo = new SportRepository(dbFile.toString());

        List<SportObject> sample = List.of(
                new SportObject(1, "Объект 1", "Москва", "Адрес 1", "01.01.2020"),
                new SportObject(2, "Объект 2", "Москва", "Адрес 2", "01.01.2020"),
                new SportObject(3, "Объект 3", "Московская область", "Адрес 3", "02.01.2020"),
                new SportObject(4, "Объект 4", "Свердловская область", "Адрес 4", "03.01.2020")
        );

        repo.initAndSave(sample);
        return repo;
    }
}
