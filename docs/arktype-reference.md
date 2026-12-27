# ArkType feature and syntax references

## Compatibility target

The target for this plugin is ArkType v3. The repository does not declare an ArkType dependency or pin a specific v3 minor/patch release; its Gradle `pluginVersion` is the plugin's version, not ArkType's. Do not infer a more precise target from the plugin's examples or completion tables. When a task concerns a consuming project, resolve its exact installed v3 release (for example, from its lockfile) and check that release. Otherwise, state which exact v3 release your claim covers; do not imply that one release verifies every v3 release.

For a compatibility claim, resolve the exact ArkType v3 version first, then use that release's source and tests. Do not use upstream `main` or current documentation as version-pinned authority. Search within the selected release if paths have changed: keyword implementations are under `ark/type/keywords/`, keyword tests under `ark/type/__tests__/keywords/`, and syntax/parser implementation under `ark/type/parser/` with expression tests under `ark/type/__tests__/`.

## Navigation aids

- [ArkType agent skill](https://github.com/arktypeio/arktype/blob/2264d0d98334360e348ff078c3338be4838a621d/ark/type/skills/arktype/SKILL.md) — pinned to the v3.0.4 lookup commit below.
- [ArkType `llms.txt`](https://arktype.io/llms.txt) — current documentation index; mutable.
- [ArkType cheat sheet](https://arktype.io/docs/cheat-sheet.md) — quick syntax navigation; mutable.
- [ArkType keyword docs](https://arktype.io/docs/keywords.md) and [expression docs](https://arktype.io/docs/expressions.md) — explanatory material; mutable, not release-specific authority.

## Lookup rehearsal (v3.0.4)

To compare reference layouts, I checked these three real lookups against the official [`arktype@3.0.4` tag](https://github.com/arktypeio/arktype/tree/arktype@3.0.4), which resolves to commit [`2264d0d`](https://github.com/arktypeio/arktype/tree/2264d0d98334360e348ff078c3338be4838a621d). These citations are fixed and validate the examples for v3.0.4; check the exact v3 release under consideration before making broader compatibility claims.

| Lookup | Verified behavior in the comparison snapshot | Release-pinned source and test |
| --- | --- | --- |
| `string.email` | A string subtype that validates an email address. | [`string.ts`](https://github.com/arktypeio/arktype/blob/2264d0d98334360e348ff078c3338be4838a621d/ark/type/keywords/string.ts) · [`string.test.ts`](https://github.com/arktypeio/arktype/blob/2264d0d98334360e348ff078c3338be4838a621d/ark/type/__tests__/keywords/string.test.ts) · [keyword docs](https://arktype.io/docs/keywords.md) |
| `number > 0` | A numeric constraint with a strict lower bound. | [`parser/`](https://github.com/arktypeio/arktype/tree/2264d0d98334360e348ff078c3338be4838a621d/ark/type/parser) · [`expressions.test.ts`](https://github.com/arktypeio/arktype/blob/2264d0d98334360e348ff078c3338be4838a621d/ark/type/__tests__/expressions.test.ts) · [expression docs](https://arktype.io/docs/expressions.md) |
| `string.date.parse` | A morph from a parsable date string to a `Date`. | [`string.ts`](https://github.com/arktypeio/arktype/blob/2264d0d98334360e348ff078c3338be4838a621d/ark/type/keywords/string.ts) · [`date.test.ts`](https://github.com/arktypeio/arktype/blob/2264d0d98334360e348ff078c3338be4838a621d/ark/type/__tests__/keywords/date.test.ts) · [keyword docs](https://arktype.io/docs/keywords.md) |

## Reference layout choice and limitations

A root-only instruction with upstream links is the smallest and has one-hop discovery, but leaves each agent to reconstruct which source and test paths answer a feature question. Linking this page from the root instruction adds one local step; the same three lookups were easier to trace here because each has release-pinned source/test links and a version-resolution rule. This is the recommended layout: it keeps syntax catalogs upstream rather than copying them here, at the cost of refreshing the links when the target version changes.

The upstream links require network access. The page does not vendor ArkType source, so whether offline references are required remains a project-owner decision. The exact v3 minor/patch release and preferred documentation placement can be specified by the project owner when needed.