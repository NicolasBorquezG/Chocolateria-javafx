# Chocolatería Dulce Cacao

Aplicación de escritorio desarrollada con JavaFX para gestionar lotes de producción de una chocolatería. Permite registrar lotes con azúcar o sin azúcar, administrar sus clientes, consultar el estado de producción y avanzar cada lote por el flujo de trabajo.

## Funcionalidades

- Crear, editar y eliminar lotes.
- Registrar clientes por RUT y reutilizarlos en nuevos lotes.
- Diferenciar lotes con azúcar y lotes sin azúcar.
- Buscar lotes por código, RUT o nombre del cliente.
- Filtrar lotes por tipo.
- Avanzar el estado de un lote:
  `En preparacion` -> `En reposo` -> `Listo para venta` -> `Vendido`.
- Bloquear la edición y eliminación de lotes vendidos.
- Mostrar cantidad total de lotes, costo acumulado y descuentos aplicados.
- Aplicar un descuento del 10% a los lotes de clientes con tres o más lotes.
- Identificar visualmente el estado de cada lote mediante colores.

## Tecnologías

- Java 17
- JavaFX 21
- Maven
- Oracle Database
- JDBC / Oracle JDBC (`ojdbc11`)
- Oracle Wallet (`oraclepki`)
- Lombok
- FXML y CSS

## Requisitos

- JDK 17 o superior.
- Maven 3.8 o superior.
- Acceso a una base de datos Oracle.
- Wallet de Oracle configurado para la conexión.
- Conexión de red habilitada hacia el servidor Oracle.

Comprueba las herramientas instaladas:

```bash
java -version
mvn -version
```

## Configuración de la base de datos

El script [`scripts/chocolates_oracle.sql`](scripts/chocolates_oracle.sql) crea las tablas `cliente` y `lote`, sus restricciones y datos ficticios de prueba.

Ejecuta el script en tu esquema de Oracle mediante SQL Developer, SQLcl o SQL*Plus. El script elimina las tablas existentes antes de crear las nuevas, por lo que debe ejecutarse únicamente en una base de datos de desarrollo.

La conexión se configura en [`ConexionBD.java`](src/main/java/cl/elprofecarreno/app/conexion/ConexionBD.java):

```java
private static final String RUTA_WALLET = "...";
private static final String URL = "jdbc:oracle:thin:@<alias>?TNS_ADMIN=" + RUTA_WALLET;
private static final String USUARIO = "...";
private static final String CLAVE = "...";
```

Reemplaza los valores por los correspondientes a tu entorno. La ruta del wallet debe apuntar a la carpeta que contiene el archivo `tnsnames.ora`, y el alias de la URL debe coincidir con uno definido en ese archivo.

> **Seguridad:** no publiques credenciales reales ni wallets en el repositorio. Para un entorno compartido, se recomienda mover la conexión a variables de entorno o a un archivo local fuera del control de versiones.

## Ejecución

Desde la raíz del proyecto:

```bash
mvn clean javafx:run
```

También puedes compilar el proyecto con:

```bash
mvn clean compile
```

La clase principal está configurada en el plugin de JavaFX:

```text
cl.elprofecarreno.app/cl.elprofecarreno.app.App
```

## Estructura del proyecto

```text
src/main/java
├── cl/elprofecarreno/app
│   ├── App.java                  # Punto de entrada JavaFX
│   ├── conexion/                 # Conexión JDBC con Oracle
│   ├── controller/               # Controladores de las vistas
│   ├── dao/                      # Interfaces, implementaciones y entidades
│   └── util/                     # Reglas de negocio
└── module-info.java

src/main/resources
├── styles/styles.css             # Estilos de la interfaz
└── views/
    ├── home.fxml                 # Vista principal
    └── form-lote.fxml            # Formulario de lotes

scripts/
└── chocolates_oracle.sql         # Creación de esquema y datos de prueba
```

## Modelo de datos

### `cliente`

- `id_cliente`: identificador generado automáticamente.
- `rut`: RUT único del cliente.
- `nombre_completo`: nombre del cliente.
- `telefono`: teléfono de nueve dígitos.

### `lote`

- `id_lote`: identificador generado automáticamente.
- `codigo`: código único con formato `CH0001`.
- `nombre_producto`, `peso_neto_gramos`, `porcentaje_cacao`, `precio_base`.
- `estado`: preparación, reposo, listo para venta o vendido.
- `tipo`: `Con azucar` o `Sin azucar`.
- `id_cliente`: referencia al cliente.
- Campos específicos:
  - Con azúcar: `cantidad_azucar_gramos` y `tipo_azucar`.
  - Sin azúcar: `edulcorante` y `nivel_dulzor`.

## Validaciones principales

- Código de lote con formato `CH` seguido de cuatro dígitos.
- Peso entre 10 y 5000 gramos.
- Porcentaje de cacao entre 1 y 100.
- Precio base mayor que cero.
- RUT y teléfono con formatos definidos por la base de datos.
- El código de un lote no se modifica después de su creación.
- Un lote vendido no puede editarse, eliminarse ni avanzar de estado.
