import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Ingresa la ciudad: ");
        String ciudad = scanner.nextLine();

        if (ciudad == null || ciudad.trim().isEmpty()) {
            System.out.println("Ingresa una ciudad válida.");
            return;
        }

        WeatherService service = new WeatherService();
        service.obtenerClima(ciudad);

        scanner.close();
    }
}