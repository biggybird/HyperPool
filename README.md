# HyperPool

HyperPool is an open-source control plane for launching portable jobs across cloud and user-owned compute. Free provider capacity is **best effort**: availability, quotas, session lifetime, and permitted workloads vary by provider and can change. HyperPool does not promise a unified GPU cluster or guaranteed failover.

## Current status

The repo contains a native Android app and a Python CLI for validating job specifications and showing capability-based provider candidates. The Android app has Home, Providers, Terminal, Jobs, Settings, and an MCP tool console. It accepts an HTTPS MCP endpoint and bearer token, performs MCP protocol discovery (with legacy handshake fallback), and lists the server's tools. Provider credentials are session-only by default; users can opt into encrypted on-device storage in Settings. Job history can also be saved locally by opt-in.

The MCP client supports Streamable HTTP. For Google Colab, HyperPool recognizes `execute_code`, lists the user's runtimes, opens and reuses a kernel session, and submits Python code with a unique execution ID. Colab tool calls need an authorized Google OAuth bearer token with the Colab scope; discovery of the tool list does not prove that calls are authorized. HyperPool currently accepts a token manually and does not start Google sign-in itself. A 401 points to an expired or invalid token; a 403 may mean a missing Colab scope, disabled API access, or a required quota project. If there are no listed runtimes, it shows eligible runtime types and requires an explicit choice before asking Colab to create one. Runtime creation is subject to Colab capacity and quota. Other servers can run through a narrowly recognized command tool (`run_command`, `execute_command`, `exec_command`, `run_shell`, `execute_shell`, `shell`, `shell_execute`, or `terminal_run`) only when its schema has one supported string command field and no other required arguments. The terminal hides its command editor for providers without such a tool and routes users to the MCP tool console instead. The MCP tool console builds common inputs from tool schemas and validates required fields and types, while retaining advanced JSON for less common schemas. GPU availability stays unknown until a provider reports it.

Settings includes system/light/dark themes, three accent colors, an opt-in Android Keystore credential vault, opt-in local job history, app information, repository links, and a developer tools section. Saved job output is encrypted with a separate Android Keystore key; provider and command metadata remains in the local SQLite database. Providers can be disconnected and their saved HyperPool credentials forgotten locally, but this does not revoke remote OAuth consent or stop provider runtimes. Connected provider cards show when their MCP tool list was last checked; GPU availability remains unknown unless the provider reports it. English is the only bundled language. The supplied star JPG is the app mark in the launcher, splash screen, and in-app header; the Android 13 themed icon uses a monochrome vector version.

See Google's [Colab MCP reference](https://developers.google.com/colab/api/reference/mcp) and the [MCP Streamable HTTP specification](https://modelcontextprotocol.io/specification/2026-07-28/basic/transports) for protocol details.

## Android app

Open the `android/` directory in Android Studio and run the `app` configuration. The app is written in Kotlin with Jetpack Compose. A debug APK can be built with `gradle -p android :app:assembleDebug` when Android SDK dependencies are available.

## Quick start

Requires Python 3.10 or newer.

```sh
python -m pip install -e .
hp providers
hp validate examples/hello.json
hp plan examples/hello.json
```

You can also run it without installing:

```sh
PYTHONPATH=. python -m hyperpool.cli plan examples/hello.json
```

## Job format

See [`schemas/job_spec.schema.json`](schemas/job_spec.schema.json) and [`examples/hello.json`](examples/hello.json). A job names its command and resource needs; it does not grant the job access to a provider. Provider-specific submission requires a supported integration and user authorization.

## Design principles

- Never claim a free GPU is available until the provider confirms it.
- Keep provider adapters independent so a change in one service does not break the core.
- Make retries safe and outputs durable before promising recovery.
- Keep credentials out of job specifications and source control.
- Only schedule work that fits the provider's published rules and workload model.

## Roadmap

1. Define and validate a portable job spec.
2. Add a local/BYO worker with explicit execution boundaries and durable job state.
3. Add one provider adapter with documented, supported submission and output retrieval.
4. Add chunk-aware retries for a concrete workload.
5. Expand provider support and persist a clear job lifecycle without claiming provider capabilities the integration cannot verify.
6. **Long-term:** Build opt-in community compute sharing. A separate worker on a supported PC or server would let hosts offer capped resources while HyperPool users submit and track jobs. Start with trusted pairing and isolated execution; consider a public pool after access controls and abuse handling are in place.

## Contributing

Issues and pull requests are welcome. Provider adapters should document authentication, supported job types, quota visibility, and failure behavior. See [LICENSE](LICENSE).
