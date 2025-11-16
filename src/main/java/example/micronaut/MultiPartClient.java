package example.micronaut;

import example.micronaut.domain.Contact;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.client.annotation.Client;

@Client(id = "MP")
public interface MultiPartClient {

    @Post(uri = "/contact-only", produces = MediaType.MULTIPART_FORM_DATA)
    HttpResponse<Contact> contactOnly(Contact contact);
}
