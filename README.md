# McAIssist

McAIssist is a client-side Fabric mod for Minecraft 26.2. It provides one in-game chat UI for multiple AI providers.

## Features

- Open the transparent chat screen with `/mcai`.
- Provider adapters for OpenAI, Google Gemini, Anthropic Claude, and custom OpenAI-compatible endpoints.
- Per-provider endpoint, model ID, and API key settings.
- Connection test from the Provider Manager.
- Asynchronous HTTP requests so the game thread is not blocked.
- Local conversation context (last 40 messages).
- Semi-transparent dark-purple UI with cyan accents; the Minecraft world remains visible behind it.

## Build

Requirements: Java 25 and Gradle 9.7.0.

```bash
gradle clean build
```

The mod JAR is generated in `build/libs/`.

## In game

1. Install Fabric Loader 0.19.5+ for Minecraft 26.2 and Fabric API.
2. Put the McAIssist JAR in the `mods` folder.
3. Start the game and run `/mcai`.
4. Open **Settings**, choose a provider, enter its API endpoint, model ID and API key, then save.
5. Return to chat and send a message.

## Provider notes

- OpenAI and Custom use the OpenAI Chat Completions-compatible request format.
- Gemini uses the Google Generative Language API format.
- Claude uses the Anthropic Messages API format.
- A website homepage URL is not an API endpoint. Use the provider's documented API endpoint.
- Provider usage may incur charges or have separate account limits.

## Security

API keys are stored in the local Minecraft config file at `config/mcassist.json`. This is local configuration, not encrypted secret storage. Do not share that file, upload it to GitHub, or include it in screenshots. Never hardcode API keys in source code.

## Current limitations

- Streaming/token-by-token output is not implemented yet.
- The custom provider currently expects an OpenAI Chat Completions-compatible API.
- Chat history is kept in memory for the current game session and is cleared with **Clear chat**.

## License

MIT
