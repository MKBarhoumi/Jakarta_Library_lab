import org.junit.jupiter.api.Test;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ConcurrencyTest {

    private static final String BASE =
            System.getProperty("api.base", "http://localhost:8080/library");

    private static final String STAFF_USER = "librarian";
    private static final String STAFF_PASSWORD = "CHANGE_ME_STAFF";

    private static final String MEMBER_USER = "student";
    private static final String MEMBER_PASSWORD = "CHANGE_ME_MEMBER";

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private static String basic(String user, String password) {
        String value = user + ":" + password;

        return "Basic " + Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8));
    }

    private static HttpRequest request(String method, String path, String json, String user, String password) {
        var builder = HttpRequest.newBuilder(
                        URI.create(BASE + path))
                .header("Authorization", basic(user, password))
                .header("Content-Type", "application/json");

        var body = json == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json);

        return builder.method(method, body).build();
    }

    private static String send(String method, String path, String json, String user, String password) throws Exception {

        return CLIENT.send(
                request(method, path, json, user, password),
                HttpResponse.BodyHandlers.ofString()).body();
    }

    private static int sendStatus(
            String method, String path, String json, String user, String password) throws Exception {

        return CLIENT.send(
                request(method, path, json, user, password),
                HttpResponse.BodyHandlers.ofString()).statusCode();
    }

    private static long createBook() throws Exception {

        String isbn = "978" + String.format("%010d",
                        Math.floorMod(System.nanoTime(), 10_000_000_000L));

        String json = """
                {
                    "title": "Concurrency Test",
                    "author": "Lab",
                    "isbn": "%s"
                }
                """.formatted(isbn);

        String body = send(
                "POST",
                "/api/books",
                json,
                STAFF_USER,
                STAFF_PASSWORD
        );

        java.util.regex.Matcher matcher =
                java.util.regex.Pattern
                        .compile("\"id\"\\s*:\\s*(\\d+)")
                        .matcher(body);

        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Book ID missing from response: " + body
            );
        }

        return Long.parseLong(matcher.group(1));
    }

    private static long createMember() throws Exception {

        String email = UUID.randomUUID() + "@example.com";

        String json = """
                {
                    "name": "Concurrency Member",
                    "email": "%s"
                }
                """.formatted(email);

        String body = send(
                "POST",
                "/api/members",
                json,
                STAFF_USER,
                STAFF_PASSWORD
        );

        java.util.regex.Matcher matcher = java.util.regex.Pattern
                        .compile("\"id\"\\s*:\\s*(\\d+)").matcher(body);

        if (!matcher.find()) {throw new IllegalStateException(
                    "Member ID missing from response: " + body);
        }

        return Long.parseLong(matcher.group(1));
    }

    @Test
    void onlyOneOfTenParallelBorrowsSucceeds() throws Exception {

        long bookId = createBook();
        long memberId = createMember();

        String json = """
                {
                    "bookId": %d,
                    "memberId": %d
                }
                """.formatted(bookId, memberId);

        List<CompletableFuture<Integer>> futures =
                new ArrayList<>();

        for (int i = 0; i < 10; i++) {

            HttpRequest request = request(
                    "POST",
                    "/api/loans",
                    json,
                    MEMBER_USER,
                    MEMBER_PASSWORD
            );

            futures.add(
                    CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()
                    ).thenApply(HttpResponse::statusCode));
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        List<Integer> statuses = futures.stream()
                .map(CompletableFuture::join).toList();

        long created = statuses.stream()
                .filter(status -> status == 201).count();

        long conflicts = statuses.stream()
                .filter(status -> status == 409).count();

        System.out.println("Statuses: " + statuses);
        System.out.println("201 Created: " + created + ", 409 Conflict: " + conflicts);

        assertEquals(1, created, "Exactly one request should succeed");
        assertEquals(9, conflicts, "Nine requests should conflict");
    }
}
