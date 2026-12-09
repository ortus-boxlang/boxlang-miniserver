# ⚡︎ BoxLang MiniServer Runtime

```
|:------------------------------------------------------:|
| ⚡︎ B o x L a n g ⚡︎
| Dynamic : Modular : Productive
|:------------------------------------------------------:|
```

<blockquote>
	Copyright Since 2023 by Ortus Solutions, Corp
	<br>
	<a href="https://www.boxlang.io">www.boxlang.io</a> |
	<a href="https://www.ortussolutions.com">www.ortussolutions.com</a>
</blockquote>

<p>&nbsp;</p>

## Welcome to the BoxLang MiniServer Runtime

This BoxLang web server runtime is a minimal server powered by JBoss Undertow and the BoxLang language. It is designed to be a lightweight and fast server. It is perfect for serverless applications, microservices, and APIs.  If you want a more robust server, then you can use the [BoxLang CommandBox Server](https://boxlang.ortusbooks.com/getting-started/running-boxlang/commandbox).  You can find the full documentation here https://boxlang.ortusbooks.com/getting-started/running-boxlang/miniserver

### JSON Configuration Support

The MiniServer now supports loading configuration from a `miniserver.json` file, making it easier to manage server settings without typing long command-line arguments every time.

- **Automatic Loading**: Place a `miniserver.json` in your current directory and run `boxlang-miniserver` with no arguments
- **Explicit Path**: Run `boxlang-miniserver /path/to/config.json` to use a specific configuration file
- **CLI Override**: Command-line arguments always override JSON configuration
- **Documentation**: See [MINISERVER_JSON.md](MINISERVER_JSON.md) for complete details and examples

Example `miniserver.json`:

```json
{
  "port": 8080,
  "host": "0.0.0.0",
  "webRoot": "./www",
  "debug": true,
  "configPath": null,
  "serverHome": null,
  "rewrites": true,
  "rewriteFileName": "index.bxm",
  "healthCheck": true,
  "healthCheckSecure": false,
  "useProxyHeaders": false,
  "directoryListing": false,
  "envFile": null,
  "passPredicate": null,
  "undertowOptions": {
    "MAX_ENTITY_SIZE": 26214400,
    "MULTIPART_MAX_ENTITY_SIZE": 104857600
  }
}
```

**Available Configuration Options:**

- `port` (number) - Server port (default: 8080)
- `host` (string) - Host to bind to (default: "0.0.0.0")
- `webRoot` (string) - Web root directory path
- `debug` (boolean) - Enable debug mode
- `configPath` (string) - Path to BoxLang configuration file
- `serverHome` (string) - BoxLang server home directory
- `rewrites` (boolean) - Enable URL rewrites
- `rewriteFileName` (string) - Rewrite target file (default: "index.bxm")
- `healthCheck` (boolean) - Enable health check endpoints
- `healthCheckSecure` (boolean) - Restrict detailed health info to localhost only
- `useProxyHeaders` (boolean) - Use `X-Forwarded-*` headers from a trusted reverse proxy
- `directoryListing` (boolean) - Serve a browsable directory listing when a directory is requested with no welcome file (default: false)
- `envFile` (string) - Path to custom environment file
- `passPredicate` (string) - Undertow predicate expression for BoxLang request routing (default: matches `.bxm`, `.bxs`, `.bx`, `.cfm`, `.cfc`, `.cfs`, `.cfml` extensions)
- `warmupUrl` (string) - Single URL to call after server starts
- `warmupUrls` (array) - Multiple URLs to call after server starts
- `undertowOptions` (object) - Undertow server-level tuning (e.g. upload size limits). Defaults: `MAX_ENTITY_SIZE` = 25 MB, `MULTIPART_MAX_ENTITY_SIZE` = 100 MB
- `workerOptions` (object) - XNIO worker thread pool tuning
- `socketOptions` (object) - XNIO socket-level tuning (e.g. TCP settings)

For detailed descriptions, usage examples, and best practices, see [MINISERVER_JSON.md](MINISERVER_JSON.md).

### BoxLang Configuration Convention (`.boxlang.json`)

The MiniServer supports a **convention-based BoxLang configuration** lookup. On startup, if no `configPath` has been set (via environment variable, `miniserver.json`, or `--configPath` CLI argument), the server will automatically check for a `.boxlang.json` file in the directory where the server is started.

If found, it is used as the BoxLang runtime configuration file — no extra flags required.

**Priority order (highest to lowest):**

1. `--configPath` / `-c` CLI argument
2. `configPath` key in `miniserver.json`
3. `BOXLANG_CONFIG` environment variable
4. `.boxlang.json` in the server startup directory *(convention/fallback)*

**Example:**

```
/my-app
├── .boxlang.json       ← auto-detected as BoxLang config
├── miniserver.json
└── www/
    └── index.bxm
```

Just run `boxlang-miniserver` from `/my-app` and `.boxlang.json` will be picked up automatically.

## What is BoxLang?

**BoxLang** is a modern dynamic JVM language that can be deployed on multiple runtimes: operating system (Windows/Mac/*nix/Embedded), web server, lambda, iOS, android, web assembly, and more. **BoxLang** combines many features from different programming languages, including Java, ColdFusion, Python, Ruby, Go, and PHP, to provide developers with a modern and expressive syntax.

**BoxLang** has been designed to be a highly adaptable and dynamic language to take advantage of all the modern features of the JVM and was designed with several goals in mind:

- Be a rapid application development (RAD) scripting language and middleware.
- Unstagnate the dynamic language ecosystem in Java.
- Be dynamic, modular, lightweight, and fast.
- Be 100% interoperable with Java.
- Be modern, functional, and fluent (Think mixing CFML, Node, Kotlin, Java, and Clojure)
- Be able to support multiple runtimes and deployment targets:
  - Native OS Binaries (CLI Tooling, compilers, etc.)
  - MiniServer
  - Servlet Containers - CommandBox/Tomcat/Jetty/JBoss
  - JSR223 Scripting Engines
  - AWS Lambda
  - Microsoft Azure Functions (Coming Soon)
  - Android/iOS Devices (Coming Soon)
  - Web assembly (Coming Soon)
- Compile down to Java ByteCode
- Allow backward compatibility with the existing ColdFusion/CFML language.
- Great IDE, Debugger and Tooling: https://boxlang.ortusbooks.com/getting-started/ide-tooling
- Scripting (Any OS and Shebang) and REPL capabilities

You can find our docs here: https://boxlang.ortusbooks.com/

## Software Bill of Materials (SBOM)

Every release publishes a [CycloneDX](https://cyclonedx.org/) SBOM that lists the runtime dependencies of this artifact.

- **Files:** `boxlang-miniserver-<version>.cdx.json` and `boxlang-miniserver-<version>.cdx.json.sha256`
- **Where:** next to the other release artifacts at `https://downloads.ortussolutions.com/ortussolutions/boxlang-runtimes/boxlang-miniserver/<version>/`, and attached to the GitHub release.
- **Verify:** `sha256sum -c boxlang-miniserver-<version>.cdx.json.sha256`
- **Scan:** `grype sbom:boxlang-miniserver-<version>.cdx.json`
- **Scope:** runtime dependencies only (no test dependencies), generated from the resolved dependency graph and not from the shaded jar. The bundled BoxLang jar is not listed, so audit this artifact together with the BoxLang SBOM for the matching release.

See the [SBOM documentation](https://boxlang.ortusbooks.com/getting-started/configuration/security#software-bill-of-materials-sbom) for details.

## License

Apache License, Version 2.0.

## Open-Source & Professional Support

This project is a professional open source project and is available as FREE and open source to use.  Ortus Solutions, Corp provides commercial support, training and commercial subscriptions which include the following:

- Professional Support and Priority Queuing
- Remote Assistance and Troubleshooting
- New Feature Requests and Custom Development
- Custom SLAs
- Application Modernization and Migration Services
- Performance Audits
- Enterprise Modules and Integrations
- Much More

Visit us at [BoxLang.io Plans](https://boxlang.io/plans) for more information.

## Ortus Sponsors

BoxLang is a professional open-source project and it is completely funded by the [community](https://patreon.com/ortussolutions) and [Ortus Solutions, Corp](https://www.ortussolutions.com). Ortus Patreons get many benefits like a cfcasts account, a FORGEBOX Pro account and so much more. If you are interested in becoming a sponsor, please visit our patronage page: [https://patreon.com/ortussolutions](https://patreon.com/ortussolutions)

### THE DAILY BREAD

> "I am the way, and the truth, and the life; no one comes to the Father, but by me (JESUS)" Jn 14:1-12
