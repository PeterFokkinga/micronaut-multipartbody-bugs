package example.micronaut;

import example.micronaut.domain.Contact;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.MediaType;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.multipart.MultipartBody;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static example.micronaut.MultiPartDataTests.Scenario.*;
import static org.junit.jupiter.api.Assertions.*;

@MicronautTest
public class MultiPartDataTests {
    enum Scenario {
        CONTACT_ONLY("/contact-only"), AVATAR_ONLY("/avatar-only"),
        BOTH("contact-with-avatar"), DECONSTRUCTED("pojo-deconstructed");
        final String url;

        Scenario(String url) {
            this.url = url;
        }
    }

    @Inject
    @Client("/")
    HttpClient client;



    @Test
    public void contactOnlyTest() throws IOException {
        var req = requestBuilder(CONTACT_ONLY);
        var response = client.toBlocking().exchange(req, Contact.class);
        assertEquals(200, response.code());
        var result = (Contact) response.body();
        assertEquals("Peter", result.name());
        assertFalse(result.avatarAvailable());
        assertEquals(2, result.emailAddresses().size());
    }

    @Test
    public void avatarOnlyTest() throws IOException {
        var req = requestBuilder(AVATAR_ONLY);
        var response = client.toBlocking().exchange(req, Contact.class);
        assertEquals(200, response.code());
        var result = (Contact) response.body();
        assertEquals("monk.jpg", result.name());
        assertTrue(result.avatarAvailable());
        assertNull(result.emailAddresses());
    }

    @Test
    /*
     * interestingly, this succeeds even though it fails using Firefox or Curl
     * the Micronaut sends Content-length for every part, whereas browsers don't
     */
    public void contactWithAvatarTest() throws IOException {
        var req = requestBuilder(BOTH);
        var response = client.toBlocking().exchange(req, Contact.class);
        assertEquals(200, response.code());
        var result = (Contact) response.body();
        assertEquals("Peter", result.name());
        assertTrue(result.avatarAvailable());
        assertEquals(2, result.emailAddresses().size());
    }

    @Test
    public void deconstructedTest() throws IOException {
        var req = requestBuilder(DECONSTRUCTED);
        var response = client.toBlocking().exchange(req, Contact.class);
        assertEquals(200, response.code());
        var result = (Contact) response.body();
        assertEquals("Peter", result.name());
        assertTrue(result.avatarAvailable());
        // the following currently fails, list contains only 1 element
        assertEquals(2, result.emailAddresses().size());
    }

    @Test
    public void htmxJsonEncCustomTest() throws IOException {
        var req = mixedRequestBuilder();
        var response = client.toBlocking().exchange(req, Contact.class);
        // never reaches this, Bad Request exception with "Required Part [data] not specified"

        assertEquals(200, response.code());
        var result = (Contact) response.body();
        assertEquals("Peter", result.name());
        assertTrue(result.avatarAvailable());
        // the following currently fails, list contains only 1 element
        assertEquals(2, result.emailAddresses().size());
    }

    private HttpRequest<MultipartBody> requestBuilder(Scenario scenario) throws IOException {
        var bodyBuilder = MultipartBody.builder();
        if (Set.of(CONTACT_ONLY, BOTH, DECONSTRUCTED).contains(scenario)) {
            bodyBuilder.addPart("name", "Peter")
                    .addPart("emailAddresses", "aa@example.org")
                    .addPart("emailAddresses", "bb@example.org");
        }
        if (Set.of(AVATAR_ONLY, BOTH, DECONSTRUCTED).contains(scenario)) {
            var avatar = getClass().getClassLoader().getResource("monk.jpg");
            var bytes = Files.readAllBytes(Path.of(avatar.getFile()));
            bodyBuilder.addPart("avatar", "monk.jpg", MediaType.IMAGE_JPEG_TYPE, bytes);
        }
        return HttpRequest.POST(scenario.url, bodyBuilder.build()).contentType(MediaType.MULTIPART_FORM_DATA_TYPE);
    }

    private HttpRequest<MultipartBody> mixedRequestBuilder() throws IOException {
        var json = "{name: \"Peter\", emailAddresses: [\"\"aa@example.org\", \"\"bb@example.org\"]}";
        var avatar = getClass().getClassLoader().getResource("monk.jpg");
        var bytes = Files.readAllBytes(Path.of(avatar.getFile()));
        return HttpRequest.POST("/mixed-json", MultipartBody.builder()
                        .addPart("data", "", MediaType.APPLICATION_JSON_TYPE, json.getBytes())
                        .addPart("file", "monk.jpg", MediaType.IMAGE_JPEG_TYPE, bytes)
                        .build())
                .contentType(MediaType.MULTIPART_FORM_DATA_TYPE);
    }
}
