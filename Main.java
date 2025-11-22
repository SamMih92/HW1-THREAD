import java.util.*;
import java.util.concurrent.*;

public class Main {

    public static void main(String[] args) throws Exception {
        String[] texts = new String[25];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("aab", 30_000);
        }

        long startTs = System.currentTimeMillis(); // start time

        // Создаём пул потоков
        int poolSize = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);

        // Создаем список Future
        List<Future<Integer>> futures = new ArrayList<>();

        for (String text : texts) {
            Callable<Integer> task = () -> {
                int maxSize = 0;
                for (int i = 0; i < text.length(); i++) {
                    for (int j = 0; j < text.length(); j++) {
                        if (i >= j) {
                            continue;
                        }
                        boolean bFound = false;
                        for (int k = i; k < j; k++) {
                            if (text.charAt(k) == 'b') {
                                bFound = true;
                                break;
                            }
                        }
                        if (!bFound && maxSize < j - i) {
                            maxSize = j - i;
                        }
                    }
                }
                return maxSize; // Возвращаем результат
            };
            futures.add(executor.submit(task));
        }

        // Получаем результаты из Future и ищем максимум
        int maxInterval = 0;
        for (int i = 0; i < futures.size(); i++) {
            int value = futures.get(i).get();
            System.out.println(texts[i].substring(0, 100) + " -> " + value);
            if (value > maxInterval) {
                maxInterval = value;
            }
        }

        executor.shutdown(); // завершаем работу пула
        long endTs = System.currentTimeMillis();

        System.out.println("Max interval: " + maxInterval);
        System.out.println("Time: " + (endTs - startTs) + "ms");
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}
