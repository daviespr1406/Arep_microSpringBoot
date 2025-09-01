# Arep_microSpringBoot

## 📌 Descripción

Este proyecto implementa un **servidor HTTP asíncrono en Java** que
permite exponer endpoints similares a los de **Spring Boot**, pero sin
utilizar dicho framework.\
Se utilizan **anotaciones personalizadas** como `@RestController`,
`@GetMapping` y `@RequestParam` para definir controladores y métodos que
responden a peticiones HTTP.

La idea principal es tener un **mini-framework propio** para aprender
sobre: - Servidores HTTP en Java. - Programación concurrente y
asíncrona. - Procesamiento de anotaciones y reflexión. - Manejo de rutas
dinámicas.

------------------------------------------------------------------------

## 🗂️ Estructura del proyecto

    src/
     └── main/java/com/mycompany/httpserver1/
         ├── Httpserverasync.java        # Servidor HTTP asíncrono
         ├── microSpringBoot.java        # Clase principal (main)
         ├── GreetingController.java     # Ejemplo de controlador REST
         ├── RestController.java         # Anotación personalizada
         ├── GetMapping.java             # Anotación personalizada
         ├── RequestParam.java           # Anotación personalizada

------------------------------------------------------------------------

## ⚙️ Funcionamiento

### 1. **Servidor HTTP (`Httpserverasync`)**

-   Escucha en un puerto definido (por defecto `35000`).
-   Procesa peticiones concurrentes usando **hilos** o **NIO** (según
    implementación).
-   Busca rutas registradas y ejecuta el método asociado al endpoint.
-   Devuelve la respuesta HTTP generada por el método.

### 2. **Carga de componentes**

-   La clase `microSpringBoot` recibe como argumento(s) los
    controladores que deben cargarse.
-   El método `Httpserverasync.loadComponents(args)`:
    -   Usa **reflexión** para instanciar las clases.
    -   Detecta anotaciones como `@RestController` y `@GetMapping`.
    -   Registra los endpoints en un mapa de rutas.

### 3. **Controladores**

Ejemplo:

``` java
@RestController
public class GreetingController {

    @GetMapping("/greeting")
    public String greeting(@RequestParam(value = "name", defaultValue = "World") String name) {
        return "Hola " + name;
    }
}
```

-   La clase está anotada con `@RestController`, lo que indica que puede
    exponer endpoints.
-   El método `greeting` está anotado con `@GetMapping("/greeting")`.
-   El parámetro `name` se inyecta desde la query string (`?name=...`).

### 4. **Flujo de ejecución**

1.  Se arranca el servidor con la clase `microSpringBoot`.
2.  Se cargan los controladores pasados como argumento.
3.  Cuando un cliente hace un `GET /greeting?name=David`:
    -   El servidor encuentra el método correspondiente en
        `GreetingController`.
    -   Invoca el método vía reflexión.
    -   Devuelve la respuesta en formato plano.

------------------------------------------------------------------------

## ▶️ Ejecución

### 1. Compilar el proyecto con Maven

``` bash
mvn clean package
```

### 2. Ejecutar el servidor pasando el controlador como argumento

``` bash
java -cp target/classes com.mycompany.httpserver1.microSpringBoot com.mycompany.httpserver1.GreetingController
```

### 3. Probar el endpoint

Abrir en el navegador o con `curl`:

``` bash
http://localhost:35000/greeting
```

Respuesta:

    Hello World

``` bash
http://localhost:35000/greeting?name=David
```

Respuesta:

    Hello David

------------------------------------------------------------------------

## 📖 Ejemplo de salida en consola

Al iniciar el servidor, deberían verse mensajes como:

    Loaded component: com.mycompany.httpserver1.GreetingController
     -> Found @GetMapping: /greeting
    HTTP server started on port 35000

--------------------------------------------------------

## 👤 Autor

Proyecto desarrollado por **David Espinosa**
