import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.concurrent.Semaphore;

public class LogAnalyzer2 {

    static int total200 = 0;
    static int total500 = 0;

    static Semaphore mutex200 = new Semaphore(1);
    static Semaphore mutex500 = new Semaphore(1);

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: java LogAnalyzer <arquivos_de_log>");
            System.exit(1);
        }

        //int total200 = 0;
        //int total500 = 0;

        ArrayList<Thread> threads = new ArrayList<Thread>();

        for (String fileName : args) {
	        Thread thread = new Thread(new CountRunnable(fileName)); 
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("===== RESULTADO FINAL =====");
        System.out.println("Total 200: " + total200);
        System.out.println("Total 500: " + total500);
    }

    static class CountRunnable implements Runnable {

        private String fileName;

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
                            mutex200.acquire();
                            total200++;
                            mutex200.release();
                        } else if (code.equals("500")) {
                            mutex500.acquire();
                            total500++;
                            mutex500.release();
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Erro ao ler arquivo: " + fileName);
                e.printStackTrace();
            }
        }
        
    }
}
