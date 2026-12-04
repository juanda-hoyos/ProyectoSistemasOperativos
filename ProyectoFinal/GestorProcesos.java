import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.File;

public class GestorProcesos {

    public void ejecutarComando(List<String> args, boolean segundoPlano, File directorioActual) {

        if (args.isEmpty()) return;

        try {

            List<String> comandoSO = prepararComandoSistema(args);
            ProcessBuilder pb = new ProcessBuilder(comandoSO);
            pb.directory(directorioActual); // Sirve para ejecutar el comando en la carpeta donde este ubicado

            if (segundoPlano){

                //Esto para que no quite el teclado cuando entre a segundo plano y pueda seguir ejecutando comandos
                pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
                pb.redirectError(ProcessBuilder.Redirect.DISCARD);
            } else {

                pb.inheritIO();
            }
            
            Process proceso = pb.start();

            if (segundoPlano) {

                Thread.sleep(150); //Esto para que espere un momento a que el cmd lance el proceso hijo y pueda tomar su PID
                long pidReal = proceso.descendants().filter(ph -> !ph.info().command().orElse("").toLowerCase().contains("conhost.exe"))
                .reduce((primero, segundo) -> segundo).map(ProcessHandle::pid).orElse(proceso.pid());
                System.out.println("Proceso en segundo plano iniciado | PID: " + pidReal);
            } else {
                int codigoSalida = proceso.waitFor();
                if (codigoSalida != 0) {

                    System.out.println("El proceso termino con exito " + codigoSalida);
                } 
            }
        } catch (IOException e) {

            System.out.println("Comando no encontrado o error de ejecucion: " + args.get(0));
        } catch (InterruptedException e) {

            System.out.println("Ejecucion Interrumpida");
            Thread.currentThread().interrupt();
        }
    }

    private List<String> prepararComandoSistema(List<String> args) {

        List<String> comando = new ArrayList<>();
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            comando.add("cmd.exe");
            comando.add("/c");
        }
        comando.addAll(args);
        return comando;
    }
}