import clases.Cuenta.z;
import funciones.Calculos.y;

VARIABILES>
esto nombre : textum "";
esto monto : numerus 0;
esto cuenta : novus Cuenta(100) : Cuenta;

MAIOR>
>> "Nombre: ";
nombre <<;
>> "Monto a depositar: ";
monto <<;
cuenta.depositar(monto);
>> "Hola " + nombre + ", tu saldo es " + cuenta.consultar();
>> "Pasa de 500: " + esMayor(cuenta.consultar(), 500);

per (esto i : numerus 1; i <= 3; i++) {
    >> "Doble de " + i + " = " + doble(i);
}
FINIS;
