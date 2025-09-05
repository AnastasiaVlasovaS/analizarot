import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Main {
    private static final BlockingQueue<String> queueA = new ArrayBlockingQueue<>(100);
    private static final BlockingQueue<String> queueB = new ArrayBlockingQueue<>(100);
    private static final BlockingQueue<String> queueC = new ArrayBlockingQueue<>(100);

    public static void main(String[] args) {
        Thread generatorThread = new Thread(new StringGenerator());
        generatorThread.start();

        Thread analyzerA = new Thread(new Analyzer(queueA, 'a'));
        Thread analyzerB = new Thread(new Analyzer(queueB, 'b'));
        Thread analyzerC = new Thread(new Analyzer(queueC, 'c'));

        analyzerA.start();
        analyzerB.start();
        analyzerC.start();

        try {
            generatorThread.join();
            analyzerA.join();
            analyzerB.join();
            analyzerC.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    static class StringGenerator implements Runnable {
        private static final Random random = new Random();

        @Override
        public void run() {
            for (int i = 0; i < 10000; i++) {
                StringBuilder sb = new StringBuilder(100000);
                for (int j = 0; j < 100000; j++) {
                    char c = (char) ('a' + random.nextInt(3));
                    sb.append(c);
                }
                String generatedString = sb.toString();
                try {
                    queueA.put(generatedString);
                    queueB.put(generatedString);
                    queueC.put(generatedString);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            try {
                queueA.put("КОНЕЦ");
                queueB.put("КОНЕЦ");
                queueC.put("КОНЕЦ");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class Analyzer implements Runnable {
        private final BlockingQueue<String> queue;
        private final char character;

        public Analyzer(BlockingQueue<String> queue, char character) {
            this.queue = queue;
            this.character = character;
        }

        @Override
        public void run() {
            int maxCount = 0;
            String maxString = "";

            try {
                while (true) {
                    String str = queue.take();
                    if ("END".equals(str)) {
                        break;
                    }
                    int count = countCharacter(str, character);
                    if (count > maxCount) {
                        maxCount = count;
                        maxString = str;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("Максимальное число " + character + " в строках: " + maxCount );
            System.out.println("Строки" + maxCount);
        }

        private int countCharacter(String str, char character) {
            int count = 0;
            for (char c : str.toCharArray()) {
                if (c == character) {
                    count++;
                }
            }
            return count;
        }
    }
}