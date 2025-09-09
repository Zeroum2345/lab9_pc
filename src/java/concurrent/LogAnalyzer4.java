import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class LogAnalyzer4 {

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

        ArrayList<Future<int[]>> results = new ArrayList<Future<int[]>>();

        for (String fileName : args) {
	        Future<int[]> ret = executor.submit(new CountCallable(fileName));
            results.add(ret);
        }

        for (Future<int[]> result : results) {
            int[] val;
            try {
                val = result.get();
                total200 += val[0];
                total500 += val[1];
            } catch (InterruptedException e) {
                e.printStackTrace();
            } catch (ExecutionException e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();

        try {
            executor.awaitTermination(100, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("===== RESULTADO FINAL =====");
        System.out.println("===== ETAPA 4 =====");
        System.out.println("Total 200: " + total200);
        System.out.println("Total 500: " + total500);
    }

    static class CountCallable implements Callable<int[]> {

        private String fileName;
        private int totalLocal200;
        private int totalLocal500;

        public CountCallable(String fileName){
            this.fileName = fileName;
        }

        @Override
        public int[] call() throws Exception {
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

            } catch (Exception e) {
                System.err.println("Erro ao ler arquivo: " + fileName);
                e.printStackTrace();
            }

            int[] ret = new int[2];
            ret[0] = totalLocal200;
            ret[1] = totalLocal500;

            return ret;
        }
        
    }
}
