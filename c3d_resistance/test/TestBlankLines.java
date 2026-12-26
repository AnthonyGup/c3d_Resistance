import java.nio.file.*;
import cunoc.compi2.c3d_resistance.compilador.*;
public class TestBlankLines {
  public static void main(String[] args) throws Exception {
    ServicioCompilacion servicio = new ServicioCompilacion();
    Path base = Paths.get("C:\\Users\\Anthony\\Desktop\\Universidad\\6to semestre\\Compiladores 2\\Vaqueras\\c3d_Resistance\\c3d_resistance");
    Path archivo = base.resolve("TestBlankLines.y");
    String codigo = Files.readString(archivo);
    ResultadoCompilacion resultado = servicio.compilar(archivo, codigo);
    System.out.println("=== TestBlankLines.y ===");
    System.out.println("ERRORES: " + resultado.getErrores().size());
    for (var e : resultado.getErrores()) {
      System.out.println("  " + e.getTipo() + "|" + e.getLinea() + "|" + e.getColumna() + "|" + e.getMensaje() + " (archivo: " + e.getArchivo() + ")");
    }
    System.out.println("CUADRUPLAS: " + resultado.getCuadruplas().size());
    if (resultado.getErrores().size() == 0) {
      System.out.println("EXITO: Archivo con líneas en blanco entre bloques se compila correctamente");
    } else {
      System.out.println("FALLO: El archivo con líneas en blanco entre bloques produjo errores");
    }
  }
}
