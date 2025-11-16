# Demonstration the inability to handle a multipart POST with both a POJO and a file.

## this works:
`curl -F "name=Peter" -F "emailAddresses=aa@example.org" -F "emailAddresses=bb@example.org" http://localhost:8080/contact-only`

## this works too:
`curl -F "avatar=@src/main/resources/monk.jpg" http://localhost:8080/avatar-only`

## This does not work:
`curl -F "name=Peter" -F "emailAddresses=aa@example.org" -F "emailAddresses=bb@example.org" -F "avatar=@src/main/resources/monk.jpg" http://localhost:8080/contact-with-avatar`

The Contact record gets created without any data (`name` and`emailAddresses` are null).

## This almost works:
`curl -F "name=Peter" -F "emailAddresses=aa@example.org" -F "emailAddresses=bb@example.org" -F "avatar=@src/main/resources/monk.jpg" http://localhost:8080/pojo-deconstructed`

Only one of the emailAddresses gets picked up.