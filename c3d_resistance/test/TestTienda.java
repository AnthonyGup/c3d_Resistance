import java.nio.file.*;
import cunoc.compi2.c3d_resistance.compilador.*;
public class TestTienda {
  public static void main(String[] args) throws Exception {
    ServicioCompilacion servicio = new ServicioCompilacion();
    Path base = Paths.get("C:\\Users\\Anthony\\Downloads\\Telegram Desktop\\entrada_1_tienda");
    Path tienda = base.resolve("tienda.pig");
    String codigo = Files.readString(tienda);
    ResultadoCompilacion resultado = servicio.compilar(tienda, codigo);
    System.out.println("=== tienda.pig ===");
    System.out.println("ERRORES: " + resultado.getErrores().size());
    for (var e : resultado.getErrores()) {
      System.out.println("  " + e.getTipo() + "|" + e.getLinea() + "|" + e.getColumna() + "|" + e.getMensaje() + " (archivo: " + e.getArchivo() + ")");
    }
    System.out.println("CUADRUPLAS: " + resultado.getCuadruplas().size());
    System.out.println();
    
    Path producto = base.resolve("modulos\\Producto.z");
    String codigoProducto = Files.readString(producto);
    ResultadoCompilacion resultadoProducto = servicio.compilar(producto, codigoProducto);
    System.out.println("=== modulos/Producto.z ===");
    System.out.println("ERRORES: " + resultadoProducto.getErrores().size());
    System.out.println("CUADRUPLAS: " + resultadoProducto.getCuadruplas().size());
    System.out.println();
    
    Path calculos = base.resolve("modulos\\CalculosTienda.y");
    String codigoCalculos = Files.readString(calculos);
    ResultadoCompilacion resultadoCalculos = servicio.compilar(calculos, codigoCalculos);
    System.out.println("=== modulos/CalculosTienda.y ===");
    System.out.println("ERRORES: " + resultadoCalculos.getErrores().size());
    System.out.println("CUADRUPLAS: " + resultadoCalculos.getCuadruplas().size());
  }
}
