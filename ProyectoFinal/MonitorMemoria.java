import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;

public class MonitorMemoria {

    public void mostrarEstado() {

        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        double mb = 1024.0 * 1024.0;
        double fisicaTotal = osBean.getTotalMemorySize() / mb;
        double fisicaLibre = osBean.getFreeMemorySize() / mb;
        double fisicaUsada = fisicaTotal - fisicaLibre;
        double porcentaje = (fisicaUsada / fisicaTotal) * 100.0;

        double swapTotal = osBean.getTotalSwapSpaceSize() / mb;
        double swapLibre = osBean.getFreeSwapSpaceSize() / mb;
        double swapUsada = swapTotal - swapLibre;

        System.out.println("\n ESTADO DE LA MEMORIA DEL SISTEMA");
        System.out.printf("Memoria Fisica Total:       %.2f MB%n", fisicaTotal);
        System.out.printf("Memoria Fisica Disponible:  %.2f MB%n", fisicaLibre);
        System.out.printf("Memoria Fisica en Uso:      %.2f MB (%.1f%%)%n", fisicaUsada, porcentaje);
        System.out.printf("Memoria Virtual:            %.2f MB usados / %2f MB totales%n", swapUsada, swapTotal);
    }
}