package example.micronaut;

import example.micronaut.domain.Contact;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.*;
import io.micronaut.http.multipart.CompletedFileUpload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Controller("/")
@RequiredArgsConstructor
@Slf4j
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.MULTIPART_FORM_DATA)
public class MultiPartController {

    @Post("contact-only")
    public Contact contactOnly(@Body Contact contact) {
        return contact.withAvatarAvailable(false);
    }

    @Post("avatar-only")
    public Contact contactOnly(@Part("avatar") CompletedFileUpload avatar) {
        var gotImage = avatar.getContentType()
                .map(t -> t.matchesType("image"))
                .orElse(false);
        return new Contact(avatar.getFilename(), List.of(), gotImage);
    }

    @Post("contact-with-avatar")
    public Contact contactWithAvatar(@Body Contact contact,
                                     @Part("avatar") CompletedFileUpload avatar) {
        var gotImage = avatar.getContentType()
                .map(t -> t.matchesType("image"))
                .orElse(false);
        return contact.withAvatarAvailable(gotImage);
    }

    @Post("pojo-deconstructed")
    public Contact separatePartsInsteadOfPojo(@Part("name") String contactName,
                                              @Part("emailAddresses") List<String> emails,
                                              @Part("avatar") CompletedFileUpload avatar) {
        var gotImage = avatar.getContentType()
                .map(t -> t.matchesType("image"))
                .orElse(false);
        return new Contact(contactName, emails, gotImage);
    }


    /*
     * use case: htmx extension https://github.com/Emtyloc/json-enc-custom
     * it serializes all the "regular" form data into a JSON part named "data"
     * and the files as separate parts named "file"
     */
    @Post("mixed-json")
    public Contact htmxJsonEncCustom(@Part("data") Contact contact,
                                     @Part("file") CompletedFileUpload avatar) {
        var gotImage = avatar.getContentType()
                .map(t -> t.matchesType("image"))
                .orElse(false);
        return contact.withAvatarAvailable(gotImage);
    }
}
