# Saldime Tig

Website of the welding group Saldime Tig, built with Vaadin Flow, Spring Boot and Contentful.

## Run it

Requires JDK 21 or newer to start Gradle; the code is compiled with JDK 21.

```sh
./gradlew bootRun
```

Open http://localhost:8080. Without further setup the site shows the bundled content
in `src/main/resources/content.json`, and the contact form reports that the message could not be sent.

## Content from Contentful

1. Create an empty space at contentful.com, with `en-US` as its default locale (the default for new spaces).
   The texts themselves are in Albanian.
2. Copy `.env.example` to `.env` and fill in the three `CONTENTFUL_` values. The file says where to find them.
3. Run `./import-content.sh` once. It creates the content types and uploads the texts and photos.
4. Start the site with `./gradlew bootRun`.

The management token can change everything in the space and is only needed for the import. Remove it from `.env`
and revoke it afterwards; never put it on the server.

Published changes appear within five minutes (`contentful.refresh-interval`). If Contentful cannot be
reached, the site keeps showing the last content it loaded.

### What you can change

The site is built entirely from these entries, no code changes needed:

| Content type   | Used for                                                                          |
|----------------|-----------------------------------------------------------------------------------|
| `siteSettings` | Site name, search description, active theme and the menu (one entry)              |
| `theme`        | Colours, font and corner radius; keep several and pick one in `siteSettings`      |
| `link`         | A menu item or button: a label and a page path, `https://`, `mailto:` or `tel:`   |
| `page`         | A page: its path and an ordered list of sections                                  |
| `...Section`   | Building blocks: hero, welding steps, projects, contact and plain text            |
| `project`      | A project with its photos; shown at `/punet/<slug>`, sorted by `order`            |
| `category`     | Project category and the colour of its pipe                                       |
| `contactInfo`  | Phone numbers, email and address (one entry)                                      |

To add a page, create a `page` with its sections, then a `link` to its path, and add that link to the menu in
`siteSettings`. Labels inside the contact form and photo viewer are part of the code.

## Contact form

Messages are emailed to the address in `contactInfo`. Fill in the `spring.mail` lines in `.env` with an SMTP server
that supports STARTTLS. For Gmail, use an app password. If the sender address differs from the account name, also set
`CONTACT_MAIL_FROM`.

## Tests and production build

```sh
./gradlew test
./gradlew bootJar -Pvaadin.productionMode
java -jar build/libs/tig.jar
```
