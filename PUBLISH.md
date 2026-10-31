# Publishing to Maven Central

The package is `ai.looot:looot`. Nothing is published yet. These are the steps Walid does once,
then the steps for every release.

Maven Central has no OIDC trusted publishing. The release workflow uses a Central Portal user
token and a GPG key stored as GitHub secrets, in a `maven-central` environment.

## One time

1. Sign in at https://central.sonatype.com with the looot GitHub or Google account.
2. Namespaces, Add namespace, enter `ai.looot`. The portal shows a verification key.
3. In Cloudflare DNS for `looot.ai`, add a TXT record on `@` with that key as the value. Keep it
   DNS only. Click Verify in the portal. It turns Verified within minutes.
4. Account, Generate user token. Copy the username and password it shows once.
5. Make a signing key on your machine:

   ```sh
   gpg --quick-gen-key "looot releases <your release email>" ed25519 sign 2y
   gpg --list-secret-keys --keyid-format long        # note the key id
   gpg --keyserver keys.openpgp.org --send-keys <KEY_ID>
   gpg --armor --export-secret-keys <KEY_ID>          # paste into GPG_PRIVATE_KEY
   ```

   keys.openpgp.org emails a link to confirm the address. Click it, or Central cannot find the
   key.
6. GitHub, loootai/looot-java, Settings, Environments, New environment `maven-central`. Limit it to
   tags `v*` and add yourself as a required reviewer. Add these environment secrets:

   | Secret | Value |
   | --- | --- |
   | `CENTRAL_TOKEN_USERNAME` | user token username from step 4 |
   | `CENTRAL_TOKEN_PASSWORD` | user token password from step 4 |
   | `GPG_PRIVATE_KEY` | the armored private key from step 5 |
   | `GPG_PASSPHRASE` | its passphrase |

## Every release

1. Set the same version in `pom.xml` (`<version>`) and `src/main/java/ai/looot/Looot.java`
   (`VERSION`). Move the `Unreleased` notes in `CHANGELOG.md` under the new version.
2. Commit, then tag and push:

   ```sh
   git tag v0.1.0
   git push origin v0.1.0
   ```

3. Approve the `maven-central` deployment in the Actions tab. The workflow checks that the tag,
   the pom and `VERSION` agree, runs the tests, signs, and uploads with `autoPublish` off.
4. On https://central.sonatype.com, Deployments, check the `ai.looot:looot` deployment is
   Validated, then click Publish. It shows on https://central.sonatype.com/artifact/ai.looot/looot
   after a short delay.

To check a release locally without uploading:

```sh
./mvnw -B -Prelease -Dgpg.skip verify
```
