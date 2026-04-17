🌦 Weather App (Java - Open-Meteo)

Aplicación de consola en Java que permite obtener el pronóstico del clima de una ciudad para los próximos 5 días utilizando la API de Open-Meteo.

📌 Descripción

Este proyecto implementa un servicio (WeatherService) que:

Recibe el nombre de una ciudad como entrada
Obtiene sus coordenadas (latitud y longitud) mediante geocodificación
Consulta el pronóstico del clima usando esas coordenadas
Muestra en consola una tabla con:
Fecha
Condición climática (con iconos)
Temperatura máxima
Temperatura mínima
🧱 Tecnologías utilizadas
Java 11+
java.net.http.HttpClient
Librería JSON: Gson
API externa: Open-Meteo
📂 Estructura del proyecto
weather-app/
│
├── src/
│   ├── Main.java
│   └── WeatherService.java
│
├── lib/
│   └── gson-2.10.1.jar
│
└── README.md
⚙️ Requisitos

Antes de ejecutar el proyecto, asegúrate de tener:

Java JDK 11 o superior instalado
Variable de entorno JAVA_HOME configurada
Terminal (PowerShell, CMD o Bash)

Verifica tu instalación con:

java -version
⬇️ Instalación del proyecto
1. Clonar el repositorio
git clone https://github.com/tu-usuario/weather-app.git
2. Entrar al proyecto
cd weather-app
📦 Dependencias

Este proyecto utiliza la librería Gson para manejar JSON.

Si no viene incluida, descárgala desde:

👉 https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/

Y colócala en la carpeta:

/lib/gson-2.10.1.jar
▶️ Compilación

Desde la raíz del proyecto ejecuta:

javac -cp "lib/gson-2.10.1.jar" src/*.java
▶️ Ejecución
En Windows (PowerShell o CMD)
java -cp "src;lib/gson-2.10.1.jar" Main
En Linux / Mac
java -cp "src:lib/gson-2.10.1.jar" Main
🧪 Ejemplo de uso

Al ejecutar el programa:

Ingresa la ciudad: Ciudad de Mexico
📤 Entrada
Ciudad de Mexico
📥 Salida esperada
📅 Pronóstico de 5 días para Ciudad de Mexico

------------------------------------------------------
Fecha        Clima                     Máx       Mín
------------------------------------------------------
2026-04-16   ☀️ Despejado             26.3      12.1
2026-04-17   ⛅ Parcial               25.8      13.0
2026-04-18   🌧 Lluvia               23.4      11.5
2026-04-19   🌦 Chubascos            22.9      10.8
2026-04-20   ⛈ Tormenta             21.7      9.6
------------------------------------------------------
❌ Manejo de errores

El sistema contempla los siguientes casos:

Ciudad vacía o inválida
Ciudad no encontrada
Error en la API
Error de red
Interrupción del hilo
Error inesperado

Ejemplo:

Ciudad no encontrada.
🧠 Funcionamiento interno

El método principal:

public JsonObject obtenerClima(String ciudad)
Flujo:
Validación de entrada
Geocodificación

Endpoint:

https://geocoding-api.open-meteo.com/v1/search
Consulta del clima

Endpoint:

https://api.open-meteo.com/v1/forecast
Procesamiento de datos JSON
Impresión en consola
Retorno de resultado
🎨 Iconos de clima

El sistema traduce códigos meteorológicos a descripciones:

Código	Descripción
0	☀️ Despejado
1–3	⛅ Parcial
45–48	🌫 Niebla
51–67	🌧 Lluvia
71–77	❄️ Nieve
80–82	🌦 Chubascos
95–99	⛈ Tormenta
🧩 Ejemplo de uso en código
WeatherService service = new WeatherService();
JsonObject resultado = service.obtenerClima("Madrid");

if (resultado.has("error")) {
    System.out.println(resultado.get("error").getAsString());
} else {
    System.out.println("Pronóstico generado correctamente.");
}
🚀 Posibles mejoras
Interfaz gráfica (JavaFX o Swing)
Soporte para más días
Cache de consultas
Internacionalización (multi-idioma)
Exportación a CSV o PDF
👩‍💻 Autor

Desarrollado por Esmeralda Muñoz Santos

📄 Licencia

Este proyecto es de uso educativo.