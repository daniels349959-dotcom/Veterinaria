# Veterinaria

Práctica de Acceso a Datos de segundo de DAM. Una clínica lee sus mascotas desde un JSON, genera agendas y gestiona las visitas y su facturación en MySQL.

## Tecnologías y estructura

El proyecto usa Java 27, Jackson 2.21.9, MySQL Connector/J 26.10.0 e Hibernate ORM 7.4.18.Final. La práctica se ha comprobado con Maven 3.9.16 y MySQL Server 8.4.13.

- `src/main/java/veterinaria/Main.java` ejecuta la demostración.
- `model/` contiene las entidades `Mascota` y `Visita`. En el mismo paquete base, `service/` contiene las operaciones de ficheros, JDBC e Hibernate y `util/` configura las conexiones.
- `src/main/resources/` contiene `mascotas.json` y `hibernate.cfg.xml`.
- `veterinaria.sql` crea la base y las tablas de la práctica.

## Configuración y ejecución

1. Abre el proyecto Maven en IntelliJ IDEA con un JDK 27. Compila desde la raíz con `mvn package` o con el objetivo `package` de la ventana Maven.
2. En un MySQL local de pruebas, ejecuta `veterinaria.sql` una vez para crear las tablas. Hibernate valida el esquema al abrir la fábrica de sesiones.
3. En la configuración de ejecución de `veterinaria.Main`, define `VETERINARIA_DB_USER` y `VETERINARIA_DB_PASSWORD`. Ambas tecnologías usan la base `veterinaria` en localhost. El puerto predeterminado es 3306 y se puede cambiar con `VETERINARIA_DB_PORT`.
4. Ejecuta `Main` sin argumentos con la raíz del proyecto como directorio de trabajo. Parte de tablas vacías para reproducir los resultados de la demostración. Cada ejecución registra una visita para Luna y crea una nueva ficha de Toby con dos visitas.

El JSON suministrado incluye identificadores. También se admiten mascotas y visitas sin id, como en el anexo B. MySQL genera sus propios identificadores al guardar los datos.

## Historias de usuario

| Historia | Operación | Resultado observable |
|---|---|---|
| H1 | `leerMascotas` | Muestra las cuatro mascotas y las diez visitas del JSON. |
| H2 | `generarAgenda` | Escribe en UTF-8 las visitas del día por nombre de mascota. La agenda del 10 de noviembre de 2025 contiene una visita y la del 10 de enero indica que no hay visitas. Los ficheros se llaman `agenda-AAAA-MM-DD.txt`. |
| H3 | `importarMascotas` | Importa las mascotas por nombre y dueño. Al repetir la importación inserta cero. |
| H4 | `registrarVisita` | Actualiza la última visita y registra 35,50 €. Un segundo intento con importe nulo provoca un rollback. Se comprueban la fecha y el número de visitas. |
| H5 | `facturacionPorMascota` | Muestra los totales por id e incluye las mascotas sin visitas con importe cero. |
| H6 | `guardarMascotaConVisitas` | Persiste a Toby y sus dos visitas en una transacción mediante cascada. |
| H7 | `buscarFichaCompleta` | Recupera la ficha por id y muestra sus visitas con la sesión cerrada. Devuelve `null` si la mascota no existe. |
| H8 | `moverVisita` | Traslada una visita de Toby a Luna. Muestra ambas fichas tras el cambio. |
| H9 | `visitasCaras` | Lista las visitas que superan 26 €, de mayor a menor importe, con mascota y dueño. |
