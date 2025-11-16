package example.micronaut.domain;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import lombok.With;

import java.util.List;

@Introspected
@Serdeable
@With
public record Contact(
        String name,
        List<String> emailAddresses,
        Boolean avatarAvailable
) { }
