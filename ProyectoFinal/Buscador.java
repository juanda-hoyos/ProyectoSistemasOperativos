import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class Buscador {

    private final ReentrantLock mutexConsola = new ReentrantLock();

    public void ejecutarBusqueda(String palabra, List<String> archivos) {

        List<Thread> hilos = new ArrayList<>();
        System.out.println("Iniciando busqueda de " + palabra + "...");

        for(int i = 0; i < archivos.size(); i++) {

            String ruta = archivos.get(i);
            File archivo = new File(ruta);

            if (archivo.exists() && archivo.isFile()) {

                Thread hilo = new Thread(() -> buscarEnArchivo(archivo, palabra), "Hilo " + (i + 1));
                hilos.add(hilo);
                hilo.start();
            } else {

                System.out.println("Archivo no encontrado: " + ruta);
            }
        }

        for (Thread hilo : hilos) {

            try {

                hilo.join();
            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }
        }
        System.out.println("Busqueda finalizada");
    }

    private void buscarEnArchivo(File archivo, String palabra) {

        String nombreHilo = Thread.currentThread().getName();
        String palabraMinuscula = palabra.toLowerCase(); // Pra buscar la palabra sin necesidad de saber si tienen mayuscula o no
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {

            String linea;
            int numLinea = 1;
            while ((linea = br.readLine()) != null) {

                if(linea.toLowerCase().contains(palabraMinuscula)) {

                    //Seccion critica protegida por el Mutex
                    mutexConsola.lock();
                    try {
                        System.out.println("(" + nombreHilo + ") " +archivo.getName() + " Linea " + numLinea + ": " + linea.trim());
                    } finally {

                        mutexConsola.unlock();
                    }
                }
                numLinea++;
            }  
        } catch (IOException e) {

            mutexConsola.lock();
            try {

                System.out.println("(" + nombreHilo + ") Error leyendo " + archivo.getName());
            } finally {

                mutexConsola.unlock();
            }
        }
    }
}