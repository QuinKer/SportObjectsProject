package org.example;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception{
        SportCsvReader reader = new SportCsvReader();
        List<SportObject> objects = reader.read(Path.of("sports.csv"));
        System.out.println("Успешно прочитано объектов спорта: " + objects.size());

        SportRepository repository = new SportRepository("sports.db");
        repository.initAndSave(objects);
        System.out.println("Данные сохранены в базу данных sports.db (3НФ).\n");

        Map<String, Integer> byRegionMerged = repository.getCountByRegionMergedMoscow();
        System.out.println("--- 1. Количество объектов по регионам (Москва и МО объединены) ---");
        byRegionMerged.forEach((region, count) -> System.out.printf("%-45s : %d%n", region, count));

        SportChart chart = new SportChart();
        chart.saveBarChart(byRegionMerged, "chart");
        System.out.println("\nГистограмма сохранена в файл chart.png");

        double avg = repository.getAverageObjectsPerRegion();
        System.out.printf(Locale.US, "%n--- 2. Среднее количество объектов спорта в регионах ---%n%.2f%n", avg);

        Map<String, Integer> top3 = repository.getTop3Regions();
        System.out.println("\n--- 3. Топ-3 региона по количеству объектов спорта ---");
        int rank = 1;
        for (Map.Entry<String, Integer> entry : top3.entrySet()) {
            System.out.printf("%d. %s - %d%n", rank++, entry.getKey(), entry.getValue());
        }
    }
}