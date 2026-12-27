# About the release

Releases are made on demand. Run the [release](https://github.com/thibaudledent/j8583/actions/workflows/release.yaml) workflow on the main branch:

* leave `version` empty to release the current `pom.xml` version (a patch release)
* set `version` for a minor or major release, e.g. `1.27.0`

Then merge the pull request it opens, which updates the snapshot version and the README.

Once the workflow is green, the new version will appear after some time in [repo1.maven.org/.../j8583/](https://repo1.maven.org/maven2/io/github/thibaudledent/j8583/j8583/) (and a bit later in: [search.maven.org/artifact/.../j8583](https://search.maven.org/artifact/io.github.thibaudledent.j8583/j8583)).

## Secrets Repository Variables

See [Secret Actions](https://github.com/thibaudledent/j8583/settings/secrets/actions) in the settings of the repository. The following variables should be set:

* `GPG_PASSPHRASE`: secret gpg key passphrase
* `GPG_KEYNAME`: gpg key keyname
* `CENTRAL_TOKEN_USERNAME`: the `XXX` part of `<username>XXX</username>` from https://central.sonatype.com/account (Generate User Token)
* `CENTRAL_TOKEN_PASSWORD`: the `XXX` part of `<password>XXX</password>` from https://central.sonatype.com/account (Generate User Token)
* `GPG_OWNERTRUST`: `gpg --export-ownertrust | base64 | tr -d '\n'`
* `GPG_SECRET_KEY`: `gpg -a --export-secret-keys thibaudledent@gmail.com | base64 | tr -d '\n'`
* `RELEASE_TOKEN`: a Personal Access Token to create a pull request when performing the release (see https://github.com/settings/tokens)
* `NVD_API_KEY`: NVD API Key from https://nvd.nist.gov/developers/request-an-api-key for OWASP vulnerability check

## Distribute the key

List of available servers: https://www.duinsoft.nl/keyservers.php.

To distribute the key `gpg --keyserver pgp.surfnet.nl --send-keys DB85FB2159287141`.

Then it should be available here: https://pgp.surfnet.nl/pks/lookup?search=0xDB85FB2159287141&fingerprint=on&op=index.

## Key expiration

The `mvn deploy` might fail on:

```
gpg: signing failed: No secret key
gpg: no default secret key: No secret key
```

It is possible that the reason for this error is simply that the gpg key has expired.

## More info about automating a Maven release

Article *"Creating a Bitbucket pipeline to automate a Maven release"*, see this [link](https://thibaudledent.github.io/2019/03/01/bitbucket-pipeline/).
