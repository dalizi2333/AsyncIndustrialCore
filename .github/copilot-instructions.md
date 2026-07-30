# AsyncIndustrialCore - Copilot Instructions

## License Compliance (MANDATORY)

This repository uses a multi-license structure. You MUST respect the following:

- `java/` → Apache-2.0 (free to use, modify, distribute, commercial use OK)
- `dotnet/` → BSL 1.1 (source available, NO modification redistribution, NO unauthorized commercial use)
- `ts-engine/` → MIT (fully open)
- `proto/` → CC-BY-4.0 (attribution required)

## Rules

1. NEVER suggest removing or changing LICENSE files
2. NEVER suggest relicensing `dotnet/` code to Apache/MIT/GPL
3. ALWAYS add correct SPDX headers when generating code:
   - Java: `// SPDX-License-Identifier: Apache-2.0`
   - C#: `// SPDX-License-Identifier: BSL-1.1`
   - TypeScript: `// SPDX-License-Identifier: MIT`
4. .NET core classes should use `internal` access modifier
5. Cross-layer communication only via `proto/` definitions (gRPC/WebSocket)
6. Remind users about CLA when suggesting changes to `dotnet/`
7. Java package: `com.goblincoders.asyncindustrial.*`
8. .NET namespace: `GoblinCoders.AsyncIndustrial.*`
9. Primary target: Minecraft 26.1.2 + NeoForge; baseline API design: MC 26.3+
10. Fabric/other loaders are NOT in this repo — community forks only
