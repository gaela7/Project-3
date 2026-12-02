import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

// This program quizzes the user with true/false animal questions
// from the Open Trivia Database and prints their score at the end.
public class Trivia {

    // The main web address of the trivia API
    private static final String BASE_URL = "https://opentdb.com/api.php";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Animal Trivia!");

        // Ask the user what they want
        String difficulty = userChoices(scanner);
        int amount = getAmount(scanner);
        int category = 27;        // 27 = Animals
        String type = "boolean";  // boolean = true/false questions

        // Make the web address and get the response
        String url = buildUrl(amount, category, difficulty, type);
        String body = fetchResponseText(url);

        // Stop if the request did not work
        if (body == null) {
            System.out.println("Could not get questions.");
            return;
        }

        // Turn the response into a list of questions and a list of answers
        String[] questions = getQuestions(body);
        String[] answers = getAnswers(body);

        
        if (questions.length == 0) {
            System.out.println("No questions were found.");
            return;
        }

        // Ask each question and keep score
        int score = 0;
        for (int i = 0; i < questions.length; i++) {
            System.out.println();
            System.out.println("Question " + (i + 1) + " of " + questions.length);

            boolean correct = askQuestion(scanner, questions[i], answers[i]);

            if (correct) {
                System.out.println("Correct!");
                score++;
            } else {
                System.out.println("Wrong! The answer was " + answers[i] + ".");
            }
        }

        // Show the final score
        printFinalScore(score, questions.length);
    }

    // Puts the user's choices into a web address.
    public static String buildUrl(int amount, int category, String difficulty, String type) {
        return BASE_URL + "?amount=" + amount
                + "&category=" + category
                + "&difficulty=" + difficulty
                + "&type=" + type;
    }

    // Sends the request and returns the response text
    public static String fetchResponseText(String url) {
        // Create the tool that sends web requests
        HttpClient client = HttpClient.newHttpClient();

        // Build a GET request for our web address
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            // Send the request and get the answer back as text
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            // 200 means the request worked
            if (response.statusCode() == 200) {
                return response.body();
            }

            // Any other number means a problem
            System.out.println("Request failed with status code: " + response.statusCode());
        } catch (IOException e) {
            System.out.println("Network error: " + e.getMessage());
        } catch (InterruptedException e) {
            // Happens if the request was stopped early
            Thread.currentThread().interrupt();
            System.out.println("Request was interrupted.");
        }

        // If we get here, something went wrong
        return null;
    }

    //Ask the user to pick a difficulty and return it.
    public static String userChoices(Scanner scanner) {
        while (true) {
            System.out.print("Pick a difficulty (easy, medium, hard): ");
            String choice = scanner.nextLine().trim().toLowerCase();

            if (choice.equals("easy") || choice.equals("medium") || choice.equals("hard")) {
                return choice;
            }
            System.out.println("Please type easy, medium, or hard.");
        }
    }

    // Asks the user how many questions they want (1 to 10).
    // Keeps asking until they type a number in that range.
    public static int getAmount(Scanner scanner) {
        while (true) {
            System.out.print("How many questions do you want (1-10)? ");

            // Check that the user typed a whole number
            if (scanner.hasNextInt()) {
                int amount = scanner.nextInt();
                scanner.nextLine();

                if (amount >= 1 && amount <= 10) {
                    return amount;
                }
            } else {
                scanner.nextLine(); 
            }
            System.out.println("Please type a number from 1 to 10.");
        }
    }

    //Get the JSON from the API and turn it into Java
    public static String[] getQuestions(String json) {
        
        String[] parts = json.split("\"question\":\"");

        
        String[] questions = new String[parts.length - 1];

        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];

            // The question ends at quote mark
            int end = part.indexOf("\"");
            String question = part.substring(0, end);

            
            questions[i - 1] = cleanText(question);
        }

        return questions;
    }

    // Turns the JSON text into a list of correct answers.
    // The answers are in the same order as the questions.
    public static String[] getAnswers(String json) {
        // Every question (and its answer) starts after this piece of text
        String[] parts = json.split("\"question\":\"");

        // The first part is just the start of the JSON, so skip it
        String[] answers = new String[parts.length - 1];

        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];

            // Find where the correct answer starts
            String marker = "\"correct_answer\":\"";
            int start = part.indexOf(marker) + marker.length();

            // The answer ends at the next quote mark
            int end = part.indexOf("\"", start);

            // Save it
            answers[i - 1] = part.substring(start, end);
        }

        return answers;
    }

    // Replaces weird symbols from the API with normal characters.
    public static String cleanText(String text) {
        text = text.replace("&quot;", "\"");
        text = text.replace("&#039;", "'");
        text = text.replace("&amp;", "&");
        text = text.replace("&lt;", "<");
        text = text.replace("&gt;", ">");
        text = text.replace("&eacute;", "e");
        return text;
    }

    // how one question, get the user's answer,
    // and return true if they got it right.
    public static boolean askQuestion(Scanner scanner, String question, String correctAnswer) {
        System.out.println(question);

        while (true) {
            System.out.print("True or False? (t/f): ");
            String input = scanner.nextLine().trim().toLowerCase();

            String answer = "";
            if (input.equals("t") || input.equals("true")) {
                answer = "True";
            } else if (input.equals("f") || input.equals("false")) {
                answer = "False";
            }

            // Only accept a real true/false answer
            if (!answer.equals("")) {
                return answer.equals(correctAnswer);
            }
            System.out.println(" type t or f.");
        }
    }

    //Print how many questions the user got right.
    public static void printFinalScore(int score, int total) {
        System.out.println();
        System.out.println("Game over!");
        System.out.println("Your final score: " + score + " out of " + total);

        if (score == total) {
            System.out.println("Perfect score!");
        } else if (score >= total / 2) {
            System.out.println("Nice job!");
        } else {
            System.out.println("Better luck next time!");
        }
    }
}