package pl.edu.vistula;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.util.Scanner;

public class BankSearch {

    private static final String NBP_URL = "https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt";

    public static void main(String[] args) {
        System.out.println(" Polish Bank name  Identifier ");

        // Get user input
        Scanner scanner = new Scanner(System.in);
        String prefix = "";

        while (true) {
            System.out.print("Please enter the first 3 digits of the bank account number: ");
            String input = scanner.nextLine().trim();
            if (input.matches("\\d{3}")) {
                prefix = input;
                break;
            } else {
                System.out.println("Invalid input. Please enter exactly 3 digits.");
            }
        }

        System.out.println("Fetching data from NBP...");

        try {

            String fileContent = fetchFileContent(NBP_URL);


            String[] lines = fileContent.split("\\r?\\n");
            boolean found = false;

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;


                String[] parts = line.split("\\s+", 2);

                if (parts.length >= 2) {
                    String bankNumber = parts[0];
                    String bankName = parts[1];

                    if (bankNumber.startsWith(prefix)) {
                        displayResult(bankNumber, bankName);
                        found = true;
                        break;
                    }
                }
            }

            if (!found) {
                System.out.println("No bank found starting with digits: " + prefix);
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("Error fetching data: " + e.getMessage());
        }

        // Close resources
        scanner.close();
    }

    private static String fetchFileContent(String url) throws IOException, InterruptedException {

        Charset encoding = Charset.forName("Windows-1250");

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();


        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

        return new String(response.body(), encoding);
    }

    private static void displayResult(String abbreviatedNumber, String bankName) {
        System.out.println("\n--- Information Found ---");
        System.out.println("Abbreviated Bank Number: " + abbreviatedNumber);
        System.out.println("Bank Name: " + bankName);
        System.out.println("-------------------------");
        System.out.println("You have an account in: " + bankName);
    }
}