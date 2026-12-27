# j8583

![Build Status](https://github.com/thibaudledent/j8583/actions/workflows/build.yml/badge.svg) [![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=thibaudledent_j85832&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=thibaudledent_j85832) [![javadoc](https://javadoc.io/badge2/io.github.thibaudledent.j8583/j8583/javadoc.svg)](https://javadoc.io/doc/io.github.thibaudledent.j8583/j8583)

j8583 is a Java implementation of the ISO8583 protocol.

This repository is a **fork** of [https://bitbucket.org/chochos/j8583](https://bitbucket.org/chochos/j8583).

## Documentation

- [Documentation guides](docs/README.md) — what ISO 8583 is, how to configure and use the
  library (programmatically, via XML, or with Spring), custom field encoders, Groovy/Scala
  shorthand, and the bundled command-line message parser.
- [Javadoc](https://javadoc.io/doc/io.github.thibaudledent.j8583/j8583) — full API reference.

## Download

[![Maven Central](https://img.shields.io/maven-central/v/io.github.thibaudledent.j8583/j8583.svg?label=Maven%20Central)](https://central.sonatype.com/search?smo=true&namespace=io.github.thibaudledent.j8583&name=j8583)

Maven:
```xml
<dependency>
  <groupId>io.github.thibaudledent.j8583</groupId>
  <artifactId>j8583</artifactId>
  <version>1.26.10</version>
</dependency>
```

Gradle:
```gradle
dependencies {
  implementation 'io.github.thibaudledent.j8583:j8583:1.26.10'
}
```

## How to release

Releases are made on demand: run the [release](https://github.com/thibaudledent/j8583/actions/workflows/release.yaml) workflow on the main branch. Your new version will appear after some time in [repo1.maven.org/.../j8583/](https://repo1.maven.org/maven2/io/github/thibaudledent/j8583/j8583/) (and a bit later in: [search.maven.org/artifact/.../j8583](https://search.maven.org/artifact/io.github.thibaudledent.j8583/j8583)).

More info about the release [here](https://github.com/thibaudledent/j8583/blob/main/RELEASE.md).

## How to contribute

To contribute to this repository:
* fork this repository
* do your changes and propose a merge request from your fork to this repository

More info: ["GitHub Standard Fork & Pull Request Workflow"](https://gist.github.com/Chaser324/ce0505fbed06b947d962)
