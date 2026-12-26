%estructuras

estructura Persona:
    entero edad
    cadena nombre

estructura Direccion:
    cadena calle
    entero numero

%funciones

definir saludar(cadena nombre):
    imprimir("Hola " + nombre)

definir sumar(entero a, entero b) -> entero:
    entero resultado = a + b
    retornar resultado
