import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

public class WeatherService {

    private HttpClient client = HttpClient.newHttpClient();

    /**
     * Obtiene el pronóstico meteorológico de 5 días para una ciudad.
     *
     * <p>El método realiza dos solicitudes HTTP:
     * primero consulta la API de geocodificación de Open-Meteo para obtener
     * las coordenadas (latitud y longitud) de la ciudad proporcionada.
     * Luego utiliza esas coordenadas para consultar la API de pronóstico del clima
     * y obtener información diaria del clima.</p>
     *
     * <p>El pronóstico incluye temperatura máxima y mínima por día,
     * además de un código de clima que se traduce a un icono descriptivo
     * (por ejemplo: soleado, lluvia, tormenta).</p>
     *
     * @param ciudad Nombre de la ciudad ingresada por el usuario.
     *               Ejemplo: "Ciudad de Mexico", "Madrid", "Bogota".
     *
     * @return Un objeto JsonObject que contiene:
     *         <ul>
     *             <li>city: nombre de la ciudad encontrada</li>
     *             <li>error (opcional): mensaje de error si algo falla</li>
     *         </ul>
     *
     * <p>Además de retornar el JSON, el método imprime en consola una tabla
     * con el pronóstico de 5 días incluyendo:</p>
     * <ul>
     *     <li>Fecha</li>
     *     <li>Condición climática (con iconos)</li>
     *     <li>Temperatura máxima</li>
     *     <li>Temperatura mínima</li>
     * </ul>
     *
     * @example
     * <pre>
     * WeatherService service = new WeatherService();
     * JsonObject resultado = service.obtenerClima("Madrid");
     *
     * if (resultado.has("error")) {
     *     System.out.println(resultado.get("error").getAsString());
     * } else {
     *     System.out.println("Pronóstico generado correctamente.");
     * }
     * </pre>
     */
    public JsonObject obtenerClima(String ciudad) {

        JsonObject resultado = new JsonObject();

        try {
            if (ciudad == null || ciudad.trim().isEmpty()) {
                resultado.addProperty("error", "Ciudad inválida.");
                return resultado;
            }

            // =========================
            // 1. GEOCODIFICACIÓN
            // =========================
            String ciudadCodificada = URLEncoder.encode(ciudad, StandardCharsets.UTF_8);

            String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name="
                    + ciudadCodificada + "&count=1&language=es&format=json";

            HttpRequest geoRequest = HttpRequest.newBuilder()
                    .uri(URI.create(geoUrl))
                    .GET()
                    .build();

            HttpResponse<String> geoResponse = client.send(
                    geoRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (geoResponse.statusCode() != 200) {
                resultado.addProperty("error", "Error en geocodificación.");
                return resultado;
            }

            JsonObject geoJson = JsonParser.parseString(geoResponse.body()).getAsJsonObject();
            JsonArray results = geoJson.getAsJsonArray("results");

            if (results == null || results.isEmpty()) {
                resultado.addProperty("error", "Ciudad no encontrada.");
                return resultado;
            }

            JsonObject location = results.get(0).getAsJsonObject();

            double lat = location.get("latitude").getAsDouble();
            double lon = location.get("longitude").getAsDouble();

            String name = location.has("name") ? location.get("name").getAsString() : ciudad;

            // =========================
            // 2. PRONÓSTICO (5 días)
            // =========================
            String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                    + lat + "&longitude=" + lon
                    + "&daily=temperature_2m_max,temperature_2m_min,weathercode"
                    + "&forecast_days=5&timezone=auto";

            HttpRequest weatherRequest = HttpRequest.newBuilder()
                    .uri(URI.create(weatherUrl))
                    .GET()
                    .build();

            HttpResponse<String> weatherResponse = client.send(
                    weatherRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (weatherResponse.statusCode() != 200) {
                resultado.addProperty("error", "Error al obtener clima.");
                return resultado;
            }

            JsonObject weatherJson = JsonParser.parseString(weatherResponse.body()).getAsJsonObject();
            JsonObject daily = weatherJson.getAsJsonObject("daily");

            JsonArray dates = daily.getAsJsonArray("time");
            JsonArray maxTemps = daily.getAsJsonArray("temperature_2m_max");
            JsonArray minTemps = daily.getAsJsonArray("temperature_2m_min");
            JsonArray codes = daily.getAsJsonArray("weathercode");

            // =========================
            // 3. IMPRIMIR TABLA
            // =========================
            System.out.println("\n📅 Pronóstico de 5 días para " + name + "\n");

            System.out.println("------------------------------------------------------");
            System.out.printf("%-12s %-25s %-10s %-10s%n",
                    "Fecha", "Clima", "Máx", "Mín");
            System.out.println("------------------------------------------------------");

            for (int i = 0; i < dates.size(); i++) {

                String date = dates.get(i).getAsString();
                double max = maxTemps.get(i).getAsDouble();
                double min = minTemps.get(i).getAsDouble();
                int code = codes.get(i).getAsInt();

                String clima = obtenerIconoClima(code);

                System.out.printf("%-12s %-25s %-10.1f %-10.1f%n",
                        date, clima, max, min);
            }

            System.out.println("------------------------------------------------------");

            resultado.addProperty("city", name);
            return resultado;

        } catch (IOException e) {
            resultado.addProperty("error", "Error de red.");
            return resultado;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            resultado.addProperty("error", "Solicitud interrumpida.");
            return resultado;

        } catch (Exception e) {
            resultado.addProperty("error", "Error inesperado.");
            return resultado;
        }
    }

    // =========================
    // ICONOS DE CLIMA
    // =========================
    private String obtenerIconoClima(int code) {

        if (code == 0) return "☀️ Despejado";
        if (code <= 3) return "⛅ Parcial";
        if (code <= 48) return "🌫 Niebla";
        if (code <= 67) return "🌧 Lluvia";
        if (code <= 77) return "❄️ Nieve";
        if (code <= 82) return "🌦 Chubascos";
        if (code <= 99) return "⛈ Tormenta";

        return "🌡 N/A";
    }

    // =========================
    // MOSTRAR BONITO (OPCIONAL)
    // =========================
    public void mostrarClima(String ciudad) {
        JsonObject resultado = obtenerClima(ciudad);

        if (resultado.has("error")) {
            System.out.println(resultado.get("error").getAsString());
        }
    }
}
