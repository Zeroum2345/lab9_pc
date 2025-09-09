import java.io.BufferedReader;
import java.io.FileReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class LogAnalyzer3c {

    static int total200 = 0;
    static int total500 = 0;

    static Semaphore mutex = new Semaphore(1);

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: java LogAnalyzer <arquivos_de_log>");
            System.exit(1);
        }

        //int total200 = 0;
        //int total500 = 0;

        ExecutorService executor = Executors.newCachedThreadPool();

        for (String fileName : args) {
	        executor.execute(new CountRunnable(fileName));
        }

        executor.shutdown();

        try {
            executor.awaitTermination(600, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("===== RESULTADO FINAL =====");
        System.out.println("======== ETAPA 3c =========");
        System.out.println("Total 200: " + total200);
        System.out.println("Total 500: " + total500);
    }

    static class CountRunnable implements Runnable {

        private String fileName;
        private int totalLocal200;
        private int totalLocal500;

        public CountRunnable(String fileName){
            this.fileName = fileName;
        }

        @Override
        public void run() {
            System.out.println("Processando arquivo: " + fileName);
            try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(" ");
                    if (parts.length == 3) {
                        String code = parts[2];
                        if (code.equals("200")) {
                            this.totalLocal200++;
                        } else if (code.equals("500")) {
                            this.totalLocal500++;
                        }
                    }
                }
                
                mutex.acquire();
                total200 += this.totalLocal200;
                total500 += this.totalLocal500;
                mutex.release();
            } catch (Exception e) {
                System.err.println("Erro ao ler arquivo: " + fileName);
                e.printStackTrace();
            }
        }
        
    }
}
