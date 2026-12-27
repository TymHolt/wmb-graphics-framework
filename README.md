# wmb-graphics-framework
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](https://github.com/the-shop/mitnc/blob/main/LICENSE)

The graphics framework for the [World Map Builder](https://github.com/TymHolt/world-map-builder) Project.

## Install

To use this library for other projects, use **Maven**. Run
> mvn install

to have it built and installed as a usable dependency. This library ships a fat JAR, thus you do not need any other
dependencies to use it in your own application.

```XML
<dependencies>
    <dependency>
        <groupId>org.wmbgf</groupId>
        <artifactId>wmb-graphics-framework</artifactId>
        <version>0.1.0-SNAPSHOT</version>
    </dependency>
</dependencies>
```

## Build

**Manual Dependencies**
- [wmb-obj-loader v0.1.1-SNAPSHOT](https://github.com/TymHolt/wmb-obj-loader/pull/2)
- [bitmap-font-generator v0.3.0-SNAPSHOT](https://github.com/TymHolt/bitmap-font-generator)

Install the manual dependencies into your local Maven repository before building this project. For the Bitmap Font
Generator, run the following command from its repository root to install the AWT backend and its required modules:
> mvn install -pl backend-awt -am

The Studio module is not required.

**Build**

This project can be built using **Maven**. Run
> mvn clean package

## Third-Party Licenses
This project uses [LWJGL](https://www.lwjgl.org/), [JOML](https://github.com/JOML-CI/JOML/tree/main),
[wmb-obj-loader](https://github.com/TymHolt/wmb-obj-loader/) and
[bitmap-font-generator](https://github.com/TymHolt/bitmap-font-generator).
**LWJGL** is licensed under the *BSD 3-Clause License*, **JOML** under the *MIT License*, and **wmb-obj-loader** and
**bitmap-font-generator** under the *MITNC 1.0 License*. The project also includes third-party components distributed
with these dependencies. Their respective license texts are included in the `licenses/` directory.

