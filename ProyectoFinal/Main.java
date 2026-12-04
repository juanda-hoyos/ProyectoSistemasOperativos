import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream; 

public class Main {

    private final GestorProcesos gestorProcesos = new GestorProcesos();
    private final GestorES gestorES = new GestorES();
    private final Buscador buscador = new Buscador();
    private final MonitorMemoria monitorMemoria = new MonitorMemoria();
    private File directorioActual = new File(System.getProperty("user.dir"));
    private boolean ejecutando = true;

    public void iniciar() {

        Scanner scanner = new Scanner (System.in);
        System.out.println("Bienvenido a mi Primera Shell!");
        System.out.println("Comandos Implementados: mem_status, buscar_texto, cd y exit");
        System.out.println("[Ademas tambien soporta comandos del sistema operativo!]");
        System.out.println("Soporta: segundo plano (&), redireccion (>), tuberias (|)\n");

        while(ejecutando) {

            System.out.println(":" + directorioActual.getAbsolutePath() + "> ");
            if (!scanner.hasNextLine()) break;
            procesarLinea(scanner.nextLine().trim());
        }
        scanner.close();
    }

    private void procesarLinea(String entrada) {

        if(entrada.isEmpty()) return;

        //Aqui tuberias (|)
        if (entrada.contains("|")) {
            String[] partes = entrada.split("\\|");
            if (partes.length == 2) {

                List<String> cmd1 = Arrays.asList(partes[0].trim().split("\\s+"));
                List<String> cmd2 = Arrays.asList(partes[1].trim().split("\\s+"));
                if (esComandoInterno(cmd1.get(0))) {

                    String salidaInterna = capturarSalidaInterna(cmd1);
                    gestorES.ejecutarTuberiaDesdeTexto(salidaInterna, cmd2, directorioActual);
                } else {

                    gestorES.ejecutarTuberia(cmd1, cmd2);
                }

        } else  {

            System.out.println("Sintaxis de tuberia invalida usa: cmd1 | cmd2");
        }
        return;
    }

        //Aqui el segundo plano (&)
        boolean segundoPlano = false;
        if (entrada.endsWith("&")) {

            segundoPlano = true;
            entrada = entrada.substring(0, entrada.length() - 1).trim();
        }


        //Aqui las redirecciones (>)
        if (entrada.contains(">")) {
            String[] partes = entrada.split(">");
            if (partes.length == 2) {

                List<String> cmd = Arrays.asList(partes[0].trim().split("\\s+"));
                String archivo = partes[1].trim();
                
                if (esComandoInterno(cmd.get(0))) {

                    String salidaInterna = capturarSalidaInterna(cmd);
                    File destino = new File(archivo);
                    if (!destino.isAbsolute()) {

                        destino = new File(directorioActual, archivo);
                    }
                    try (PrintStream ps = new PrintStream(destino)) {

                        ps.print(salidaInterna);
                        System.out.println("Salida redirigida correctamente a: " + archivo);
                    } catch (IOException e) {

                        System.out.println("Error al guardar el archivo: " + e.getMessage());
                    }
                } else {

                    gestorES.ejecutarRedireccion(cmd, archivo, directorioActual);
                }
        } else {

            System.out.println("Sintaxis de redireccion invalida usa: cmd > archivo");
        }

        return;
    }

        
        List<String> args = Arrays.asList(entrada.split("\\s+"));

        if (!ejecutarComandoInterno(args)) {

            gestorProcesos.ejecutarComando(args, segundoPlano, directorioActual);
        }

    }


    private boolean esComandoInterno(String comando) {

        return Arrays.asList("exit", "cd", "buscar_texto", "mem_status").contains(comando);
    }

    private boolean ejecutarComandoInterno(List<String> args) {
        String comando = args.get(0);
    

        // Comandos internos 
        switch (comando) {

            case "exit":
                ejecutando = false;
                System.out.println("Saliendo...");
                return true;
            case "cd":
                cambiarDirectorio(args);
                return true;
            case "buscar_texto":
                if (args.size() >= 3) {
                    buscador.ejecutarBusqueda(args.get(1), args.subList(2, args.size()));
                } else {
                    System.out.println("Uso: buscar_texto <palabra> <archivo1> [archivo2 ...] ");
                }
                return true;
            case "mem_status":
                monitorMemoria.mostrarEstado();
                return true;
            default:
                return false;
        }
    }

    private String capturarSalidaInterna(List<String> args) {

        PrintStream consolaOriginal = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer));
            ejecutarComandoInterno(args);
        } finally {
            System.setOut(consolaOriginal);
        }
        return buffer.toString();
    }

    private void cambiarDirectorio(List<String> args) {

      if (args.size() < 2) return;
      try {

        File destino = new File(args.get(1));
        if (!destino.isAbsolute()) {

            destino = new File(directorioActual, args.get(1));
        }
        destino = destino.getCanonicalFile();
        if (destino.exists() && destino.isDirectory()) {

            directorioActual = destino;
            System.setProperty("user.dir", directorioActual.getAbsolutePath());
        } else {

            System.out.println("Directorio no encontrado...");
        }
      } catch (java.io.IOException e) {

        System.out.println("Error al resolver la ruta...");
      }
    } 
    
    public static void main(String[] args) {

        new Main().iniciar();
    }
}