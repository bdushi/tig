# Saldime Tig

Website of the welding group Saldime Tig, built with Spring Boot, Thymeleaf and Contentful.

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
`siteSettings`. Labels inside the contact form and photo viewer are part of the templates.

## Contact form

Messages are emailed to the address in `contactInfo`. Fill in the `spring.mail` lines in `.env` with an SMTP server
that supports STARTTLS. For Gmail, use an app password. If the sender address differs from the account name, also set
`CONTACT_MAIL_FROM`.

One visitor can send five messages in ten minutes. Behind a reverse proxy, make sure it passes the visitor's address in
`X-Forwarded-For` and `X-Forwarded-Proto`; otherwise all visitors share that limit.

## Code

| Location                         | Content                                                        |
|----------------------------------|----------------------------------------------------------------|
| `content`                        | Loads the content from Contentful or `content.json`            |
| `web`                            | Chooses the page for an address and receives the contact form  |
| `contact`                        | Checks and emails contact messages                             |
| `resources/templates`            | The HTML, with one file per section type in `sections`         |
| `resources/static/assets`        | Styles, font, icon and script; there is no frontend build      |
| `resources/content.json`         | Content for the import, and shown when Contentful is not used  |
| `resources/static/photos`        | The photos that belong to `content.json`                       |

## Tests and production build

```sh
./gradlew test
./gradlew bootJar
java -jar build/libs/tig.jar
```

Every pull request runs the tests, builds the container image and starts it. Changes on `main` are published as
`ghcr.io/bdushi/tig`, tagged with the commit id and `latest`.

## Deploy

```sh
docker run --publish 8080:8080 --env-file settings.env ghcr.io/bdushi/tig:latest
```

All settings are optional; without them the site shows the bundled content.

| Variable                                       | Meaning                                                  |
|------------------------------------------------|----------------------------------------------------------|
| `CONTENTFUL_SPACE_ID`, `CONTENTFUL_DELIVERY_TOKEN` | Read the content from this Contentful space          |
| `CONTENTFUL_ENVIRONMENT`                       | Contentful environment, `master` by default              |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | Mail server for the contact form     |
| `SPRING_MAIL_PORT`                             | Port of the mail server, 587 by default                  |
| `CONTACT_MAIL_FROM`                            | Sender address, if it differs from the mail account      |
| `PORT`                                         | Port of the website, 8080 by default                     |

`/actuator/health` answers `{"status":"UP"}` while the website is running.
