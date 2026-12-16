# BankStream agent instructions

Read `BANKSTREAM_AGENT_BUILD_GUIDE.md` in full and treat it as the project specification, subject to the override below.

## Build-tool override

Use **Maven**, not Gradle. Adapt all Gradle-specific instructions, module layouts, wrappers, plugins, test commands and CI examples in the guide to their Maven equivalents. Select and document compatible versions using official sources before implementing milestone 01. Do not claim Maven commands exist until they are implemented and verified.

## Progress and approval

Read and update `docs/progress.md` after each completed step, recording actual evidence and any blockers. Keep unfinished, skipped and blocked work clearly marked; do not mark a milestone complete without its acceptance evidence. Work on one milestone at a time, explain its design and test plan before implementation, and stop for review after testing and teaching the results. Do not create a remote, push, deploy, provision cloud resources or commit without explicit permission.
