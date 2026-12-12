# Solver tables provenance

app/src/main/assets/solver-tables-v1.acb is generated entirely from AutoCube's original core:solver and core:cube implementations. No third-party source code or precomputed tables are included. There is no additional third-party table license. Distribution follows the project's own licensing decisions, this note does not grant a new license for project code.

Generation uses the JDK gzip and SHA-256 implementations. Reproduce with ./gradlew :core:solver:generateTables. The deterministic uncompressed payload SHA-256 is 3527b98c41808f8731ebeae512da1ea60acccdb6e04968926ed5a67eb0e98606. The parser pins this digest and version 1. The equivalence test compares every generated transition and pruning byte with the asset.
