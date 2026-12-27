# HyperPool: Project Overview and Progress

**Status snapshot:** 2026-12-27  
**Current Android build:** GitHub Actions run [52128587386](https://github.com/biggybird/HyperPool/actions/runs/52128587386) passed with Android edge-to-edge safe areas, compact status labels, single-line job filters, and Home quick connects.

## What HyperPool is

HyperPool is an Android-first control app for finding and using compute services from one mobile interface. It aims to make provider status, connection setup, code execution, and job output easier to manage on a phone.

The product is designed around free and user-provided compute, so access is best effort. A provider may change its quota, stop a runtime, or offer no GPU at a given time. HyperPool should report a GPU as unknown until the provider confirms availability.

HyperPool connects to MCP servers. The provider names shown in the app are a catalog; they do not mean HyperPool already has a built-in, fully tested integration for each provider.

## Progress: 10 implemented feature groups

| # | Feature group | Current state |
|---|---|---|
| 1 | Android app, navigation, and brand | Home, Providers, Run, Jobs, Settings, MCP Tools, Help, About, and Job Details are implemented in Kotlin and Jetpack Compose. Frequent screens use bottom navigation; secondary screens live in a drawer and have back navigation. The top bar respects the Android status area and uses short provider status labels. The supplied star JPG is used in-app, on the adaptive launcher icon, and on the Android splash screen; Android 13 themed icons use a matching monochrome star. |
| 2 | Provider catalog | The app lists Kaggle, Google Colab, Hugging Face, Lightning AI, GitHub Actions, and a user-owned worker. Providers are split into Connected and Available; cards show logos, MCP connection state, last tool discovery, and whether an MCP endpoint is needed. |
| 3 | MCP connection and discovery | Users can enter an HTTPS MCP endpoint and bearer token. HyperPool negotiates MCP, discovers tools, and reads their descriptions and input schemas. Saved endpoints and tokens are optional and encrypted with an Android Keystore AES-GCM key. |
| 4 | MCP tool console | Common schema types render as text, numeric, boolean, and enum controls. Required fields and types are checked before calls; advanced JSON remains available for nested values and unusual schemas. |
| 5 | Context-aware terminal | A command editor appears only when a connected provider exposes a supported execution tool. Other providers route straight to their MCP tool console, and a disconnected provider gets a connect prompt instead of an inactive command box. Drafts are separate per provider. |
| 6 | Google Colab code workflow | HyperPool recognizes Colab's `execute_code`, lists runtimes and eligible runtime types, creates a runtime after explicit choice, opens or reuses a kernel session, and submits Python with an execution ID. |
| 7 | Connection and authorization status | Screens use common connection labels. Colab access is checked on provider selection, app resume, and connection setup. Missing or rejected credentials lead to an inline recovery path; saved credentials from runtime recovery retry runtime listing. Connected providers show when their MCP tool list was last checked; GPU availability stays unknown unless a provider reports it. |
| 8 | Application settings | Settings owns appearance (System, Light, Dark, and Lime/Blue/Violet accents), privacy choices, local data removal, About, and collapsed developer tools. Language selection is hidden until translations exist. |
| 9 | Job history | Jobs can be filtered by status and opened for readable input/output details, output copying, and loading a stored command back into Run. Records include a local timestamp. Users can opt in to storing up to 100 records in SQLite; output is encrypted with an Android Keystore AES-GCM key. Provider and command metadata remains plaintext. MCP arguments are not stored, and provider sessions are not resumed after restart. |
| 10 | Python job-spec CLI | The repository includes a Python CLI that validates job specifications and displays capability-based provider candidates. It does not submit these jobs to cloud providers. |

## What is partial or not implemented

- **Colab sign-in:** Colab tool execution needs a current Google OAuth access token with the Colab scope. HyperPool still accepts the token manually and does not launch Google sign-in or refresh expired tokens. HTTP 401 guidance calls out expired or invalid tokens; HTTP 403 guidance covers the Colab scope, API access, and a quota project if required. Native sign-in is deferred at the user's request.
- **Google setup cost and access:** Registering an OAuth client does not itself incur a fee. Google’s Colab MCP setup currently asks for a Cloud project with billing enabled, so the full setup is not guaranteed to be charge-free. Native sign-in is deferred per the user's preference to avoid that setup for now.
- **Provider-specific integrations:** The catalog is broader than the current adapters. Kaggle, Hugging Face, Lightning AI, GitHub Actions, and the user-owned worker do not yet have complete built-in connection and execution flows. They can only be used through an MCP endpoint the user supplies, and their tools determine what actions are possible.
- **Availability and quotas:** There is no unified live GPU inventory or quota monitor. Providers that do not report live status remain unknown.
- **Language support:** English is the only bundled language. A language selector should wait until translated resources exist.
- **Provider auth abstraction:** Provider metadata now supplies labels, help, and documentation links, but native OAuth, API-key, custom-header, SSH, and local-worker strategies still need real provider adapters.
- **Job lifecycle:** HyperPool can preserve a local history of calls, but does not reconnect to provider jobs after restart, stream logs continuously, or provide a general cancel/resume workflow.
- **Credential removal:** Providers now have a confirmed “Disconnect and forget” action that removes HyperPool’s local connection and saved credential. This does not revoke the provider’s OAuth grant or terminate a remote runtime.
- **Project files:** There is no general project upload, dataset browser, or artifact download workflow yet.

## Recommended roadmap

### Priority 0: Make the first real run dependable

1. Verify the manually authorized Colab path on a real account, including runtime listing, code output, and quota errors. Keep native sign-in out of scope until the user chooses to revisit its Cloud-project setup.
2. Confirm each provider's advertised capability against a real MCP tool call before presenting it as executable.
3. Add translated string resources before exposing a real app-language selector.

### Priority 1: Turn the provider list into working integrations

4. Define a provider adapter contract for authentication, supported operations, capability reporting, errors, and quota status.
5. Implement and document one provider at a time, starting with the provider flow that can be tested end to end. Do not label a provider as executable until its real tool call succeeds.
6. Add provider capability and availability timestamps, while keeping unsupported or stale values marked unknown.

### Priority 2: Improve project and job workflows

7. Add provider-specific remote credential revocation where the provider exposes a documented endpoint; local disconnect/forget and output encryption are implemented.
8. Add remote job lifecycle support, including streamed output and cancellation where a provider supports it. Job details and staged command reuse are implemented; automatic retry stays out until duplicate submissions can be prevented.
9. Add project file and dataset transfer for providers that expose documented upload and download APIs.
10. Build the user-owned worker as a separate, explicitly paired agent with clear permissions and a secure transport.

### Priority 3: Expand coverage and release quality

11. Add more provider adapters only after their terms, auth, free-tier limits, and execution APIs are documented and tested.
12. Validate the UI on small screens, large text settings, and common failure states; refine accessibility labels and long tool-schema layouts.
13. Add automated coverage for MCP protocol negotiation, auth errors, tool schemas, runtime selection, and job-state transitions before promising reliable execution.

### Long-term goal: Community compute sharing

- Let people opt in to offer spare CPU/GPU compute to other HyperPool users. A separate worker would run on a supported PC or server; the Android app would help hosts configure their limits and let requesters submit and follow jobs.
- Build on explicit pairing, host-defined resource and runtime limits, isolated job execution, and a durable job/result lifecycle. Begin with trusted or invited sharing; consider a public pool only after access control, worker security, and abuse handling are designed.
- This is a future product direction, not an implemented capability. The current “user-owned worker” catalog entry does not contribute compute to a shared pool.

## Product boundaries

- HyperPool is a mobile control interface, not a source of free GPU capacity itself.
- A provider being listed or connected does not mean that a GPU is currently available.
- A tool appearing in an MCP list does not prove that the user is authorized to call it.
- Arbitrary command execution is available only when an integration exposes a compatible command tool; otherwise, use the MCP tool console for that provider's actual tools.
- The Python job planner describes and validates jobs but does not yet schedule or submit them.

## Current build

The Android debug APK is produced by the repository's GitHub Actions workflow. The latest run passed: [Android build 52128587386](https://github.com/biggybird/HyperPool/actions/runs/52128587386). The APK artifact is available in `dist/v7/app-debug.apk`.
