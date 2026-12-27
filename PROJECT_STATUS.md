# HyperPool: Project Overview and Progress

**Status snapshot:** 2026-12-27  
**Current Android build:** GitHub Actions run [52104391451](https://github.com/biggybird/HyperPool/actions/runs/52104391451) passed.

## What HyperPool is

HyperPool is an Android-first control app for finding and using compute services from one mobile interface. It aims to make provider status, connection setup, code execution, and job output easier to manage on a phone.

The product is designed around free and user-provided compute, so access is best effort. A provider may change its quota, stop a runtime, or offer no GPU at a given time. HyperPool should report a GPU as unknown until the provider confirms availability.

HyperPool connects to MCP servers. The provider names shown in the app are a catalog; they do not mean HyperPool already has a built-in, fully tested integration for each provider.

## Progress: 9 implemented feature groups

| # | Feature group | Current state |
|---|---|---|
| 1 | Android app and navigation | Home, Providers, Terminal, Jobs, Settings, and MCP Tools screens are implemented in Kotlin and Jetpack Compose. The main four screens use bottom navigation; Settings is available from the header. |
| 2 | Provider catalog and identity | The app lists Kaggle, Google Colab, Hugging Face, Lightning AI, GitHub Actions, and a user-owned worker. Vector brand marks are included where available. |
| 3 | MCP connection and discovery | Users can enter an HTTPS MCP endpoint and bearer token. HyperPool negotiates MCP, discovers tools, and reads their descriptions and input schemas. Connections and tokens currently stay in memory for the app session. |
| 4 | MCP tool console | Users can search discovered tools, inspect their input schema, enter JSON arguments, call a tool, and view its response or error. This supports provider-specific tools without pretending they are shell commands. |
| 5 | Command terminal | The terminal can call a narrow set of recognized command tools when their schemas match the supported command input. Providers without such a tool cannot run arbitrary terminal commands through this screen. |
| 6 | Google Colab code workflow | HyperPool recognizes Colab's `execute_code`, can list existing runtimes and eligible runtime types, create a runtime after an explicit choice, open or reuse a kernel session, and submit Python code with an execution ID. |
| 7 | Honest provider and authorization status | The app separates tool discovery from confirmed tool access. HTTP 401 and 403 errors explain that credentials need attention and provide a route to manage the connection. GPU availability stays unknown unless a provider reports it. |
| 8 | Session activity | Completed and failed tool calls appear in the Jobs screen. This history is currently in memory and is cleared when the app session ends. |
| 9 | Python job-spec CLI | The repository includes a Python CLI that validates job specifications and displays capability-based provider candidates. It does not submit these jobs to cloud providers. |

## What is partial or not implemented

- **Colab sign-in:** Colab tool execution needs a current Google OAuth access token with the Colab scope. HyperPool currently lets the user provide a bearer token but does not launch Google sign-in or refresh expired tokens. Tool discovery can succeed while runtime calls still return HTTP 401.
- **Provider-specific integrations:** The catalog is broader than the current adapters. Kaggle, Hugging Face, Lightning AI, GitHub Actions, and the user-owned worker do not yet have complete built-in connection and execution flows. They can only be used through an MCP endpoint the user supplies, and their tools determine what actions are possible.
- **Availability and quotas:** There is no unified live GPU inventory or quota monitor. Providers that do not report live status remain unknown.
- **Persistent data:** Connections, credentials, and job history are not persisted across app restarts. Settings currently manages session connections and explains the auth state; it does not yet store general user preferences.
- **Job lifecycle:** HyperPool does not yet persist jobs, reconnect to them after restart, stream logs continuously, or provide a general cancel/resume workflow.
- **Project files:** There is no general project upload, dataset browser, or artifact download workflow yet.

## Recommended roadmap

### Priority 0: Make the first real run dependable

1. Add a Google OAuth sign-in flow for Android using a registered OAuth client, the Colab scope, and safe token refresh. Keep client secrets out of the app and repository.
2. Verify the complete Colab path on a real account: sign in, list runtimes, reuse a runtime, run Python, display output, and recover from expired credentials and quota errors.
3. Make the first-run state clear: explain the difference between an endpoint being reachable, tools being listed, authorization succeeding, and code actually running.

### Priority 1: Turn the provider list into working integrations

4. Define a provider adapter contract for authentication, supported operations, capability reporting, errors, and quota status.
5. Implement and document one provider at a time, starting with the provider flow that can be tested end to end. Do not label a provider as executable until its real tool call succeeds.
6. Add provider capability and availability timestamps, while keeping unsupported or stale values marked unknown.

### Priority 2: Improve project and job workflows

7. Add secure persistence for provider configuration and durable job history, with credentials held in Android-secure storage and a clear disconnect/revoke action.
8. Add job details with streamed output, cancellation where the provider supports it, and safe retries that do not accidentally submit duplicate work.
9. Add project file and dataset transfer for providers that expose documented upload and download APIs.
10. Build the user-owned worker as a separate, explicitly paired agent with clear permissions and a secure transport.

### Priority 3: Expand coverage and release quality

11. Add more provider adapters only after their terms, auth, free-tier limits, and execution APIs are documented and tested.
12. Validate the UI on small screens, large text settings, and common failure states; refine accessibility labels and long tool-schema layouts.
13. Add automated coverage for MCP protocol negotiation, auth errors, tool schemas, runtime selection, and job-state transitions before promising reliable execution.

## Product boundaries

- HyperPool is a mobile control interface, not a source of free GPU capacity itself.
- A provider being listed or connected does not mean that a GPU is currently available.
- A tool appearing in an MCP list does not prove that the user is authorized to call it.
- Arbitrary command execution is available only when an integration exposes a compatible command tool; otherwise, use the MCP tool console for that provider's actual tools.
- The Python job planner describes and validates jobs but does not yet schedule or submit them.

## Current build

The Android debug APK is produced by the repository's GitHub Actions workflow. The latest recorded run for the current status snapshot passed: [Android build 52104391451](https://github.com/biggybird/HyperPool/actions/runs/52104391451).
