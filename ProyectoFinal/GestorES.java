import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class GestorES {

    public void ejecutarRedireccion(List<String> args, String archivoSalida, File directorioActual) {

        try {

            ProcessBuilder pb = new ProcessBuilder(adaptarSO(args));
            pb.redirectOutput(new File(archivoSalida));
            pb.redirectErrorStream(true);

            Process p = pb.start();
            p.waitFor();
            System.out.println("Salida redirigida correctamente a: " + archivoSalida);
        } catch (Exception e) {

            System.out.println("Error de redireccion: " + e.getMessage());
        }
    }

    public void ejecutarTuberia(List<String> cmd1, List<String> cmd2) {

        try{

            ProcessBuilder pb1 = new ProcessBuilder(adaptarSO(cmd1));
            ProcessBuilder pb2 = new ProcessBuilder(adaptarSO(cmd2));

            // Conecta la salida normal de pb1 con la entrada normal de pb2
            List<Process> procesos = ProcessBuilder.startPipeline(Arrays.asList(pb1, pb2));
            Process ultimoProceso = procesos.get(procesos.size() - 1);

            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(ultimoProceso.getInputStream()))) {
                String linea;
                while ((linea = reader.readLine()) != null) {
                    System.out.println(linea);
                }
            }

            for (Process p : procesos) {
                p.waitFor();
            }
        } catch (Exception e) {

            System.out.println("Error en la pipe: " + e.getMessage());
        }
    }

    public void ejecutarTuberiaDesdeTexto(String textoEntrada, List<String> cmd2, File directorioActual) {

        try {

            ProcessBuilder pb2 = new ProcessBuilder(adaptarSO(cmd2));
            pb2.directory(directorioActual);
            Process proceso2 = pb2.start();

            try (OutputStream os = proceso2.getOutputStream()) {

                os.write(textoEntrada.getBytes()); 
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(proceso2.getInputStream()))) {

                String linea;
                while ((linea = reader.readLine()) != null) {

                    System.out.println(linea);
                }
            }
            proceso2.waitFor();
        } catch (Exception e) {

            System.out.println("Error en la tuberia... " + e.getMessage());
        }
     }

    private List<String> adaptarSO(List<String> args) {

        List<String> comando = new ArrayList<>();
        if (System.getProperty("os.name").toLowerCase().contains("win")) {

            comando.add("cmd.exe");
            comando.add("/c");
        }
        comando.addAll(args);
        return comando;
    }
}