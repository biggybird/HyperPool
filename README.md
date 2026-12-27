# HyperPool

HyperPool is an open-source control plane for launching portable jobs across cloud and user-owned compute. Free provider capacity is **best effort**: availability, quotas, session lifetime, and permitted workloads vary by provider and can change. HyperPool does not promise a unified GPU cluster or guaranteed failover.

## Current status

The repo contains a native Android app and a Python CLI for validating job specifications and showing capability-based provider candidates. The Android screen lists providers, lets the user select one, accepts an HTTPS MCP endpoint and optional bearer token, performs MCP protocol discovery (with legacy handshake fallback), and displays the server's tools. The command editor can invoke a narrowly recognized MCP command tool when its name and input schema match; it does not guess how to call arbitrary tools. Until a provider actually reports status, GPU availability is shown as unknown.

The MCP client currently supports Streamable HTTP. The bearer token is held in memory only and is not persisted. Command execution sends the entered command to a server tool named `run_command`, `execute_command`, `exec_command`, `run_shell`, `execute_shell`, `shell`, `shell_execute`, or `terminal_run` only when its schema has one supported string command field and no other required arguments. See the [MCP Streamable HTTP specification](https://modelcontextprotocol.io/specification/2026-07-28/basic/transports) for protocol details.

## Android app

Open the `android/` directory in Android Studio and run the `app` configuration. The app is written in Kotlin with Jetpack Compose. This workspace does not currently have a usable Java runtime for Gradle builds, so an APK has not been produced here.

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
5. Add a mobile-friendly dashboard after the job lifecycle is stable.

## Contributing

Issues and pull requests are welcome. Provider adapters should document authentication, supported job types, quota visibility, and failure behavior. See [LICENSE](LICENSE).
