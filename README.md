# Task Overview:

We want to deterministically create groups from a set of data, based on a 64-bit (long) hash of an identifier.
The groups correspond to a portion of the total possible set of hashed identifiers.
For example, the groups could be defined as follows:
    - "A", [0.0, 0.1) // includes 0.0, excludes 0.1; this would be 10% of identifiers
    - "B", [0.1, 0.4) // includes 0.1, excludes 0.4; this would be 30% of identifiers
    - "C", [0.4, 0.65)
    - "D", [0.65, 1.0)
  
Write a function in Java that reliably maps the hashed_identifier (64-bit long) into specific groups based on the defined ranges.

```
  /**
    * @param hashedIdentifier A 64-bit hash (e.g., from MurmurHash3 or MD5)
    * @return The group name ("A","B","C", or "D"), or null if no group matches.
    */
  public String toGroup(long hashedIdentifier) {
    // Your logic here
  }
```

> **_NOTE:_** task description mentions that method can return NULL, but provided sample data suggest it will always return a group because of 100% target range coverage.
> During implementation of this task it was assumed that sample data is correct and that the method will be tested against it.

# AI Usage

During the implementation of this task AI was used:
- as a code completion tool;
- to generate Unit tests for the `toGroup` method based on the provided sample data and edge cases;
- to generate this README file based on the implemented code and the task description.

All AI-generated outputs were reviewed, verified, and edited by me to ensure correctness and clarity.

# HashRouter Algorithm

This project implements a simple deterministic routing algorithm that maps a hashed identifier to one of several named groups (A, B, C, D) according to configured proportions.

## How it works

1. A LinkedHashMap (is used because we need to preserve groups insertion order) defines group names and their proportions (sum = 1.0). Current configuration:
   - A: 0.10 (10%)
   - B: 0.30 (30%)
   - C: 0.25 (25%)
   - D: 0.35 (35%)

2. The input is a 64-bit signed `long` (64 bit input is treated as primitive long value of the same size).

3. Compute a bucket in range 0..99 using the identifier modulo 100 and absolute value:
   - `bucket = Math.abs(hashedIdentifier % 100)`

4. Iterate the groups in insertion order, accumulate proportions, convert the accumulated proportion to an integer boundary with `Math.round(accumulated * 100)`, and return the first group whose boundary is greater than the bucket.

With the current proportions the effective bucket ranges are:
- A: bucket < 10  -> 0..9
- B: bucket < 40  -> 10..39
- C: bucket < 65  -> 40..64
- D: bucket < 100 -> 65..99

## Examples

- `mapToGroup(5)` -> "A"
- `mapToGroup(25)` -> "B"
- `mapToGroup(52)` -> "C"
- `mapToGroup(82)` -> "D"

## Edge cases & caveats

- Negative hashes are handled via `Math.abs(...)` applied to the modulo result. Using `Math.abs` with `Long.MIN_VALUE` can still return a negative number due to two's complement; prefer `Math.floorMod(hashedIdentifier, 100)` for a robust 0..99 bucket.
- Using floating point accumulation and `Math.round` may produce off-by-one boundaries for arbitrary proportion sets. Current proportions sum exactly to 1.0 so boundaries align to integers, but arbitrary proportions may lead to rounding artifacts.
- The algorithm returns `null` only if the group proportions do not cover 0..99 due to misconfiguration. Validate or normalize proportions at construction.

## Complexity

- Time: O(G) where G is number of groups (small LinkedHashMap iteration).
- Space: O(G) for group configuration.

## Suggestions for improvement

- Compute integer thresholds directly from integer weights (e.g., multiply proportions by 100 or use integer weights) to avoid floating-point rounding.
- Use `Math.floorMod(hashedIdentifier, 100)` for a safe 0..99 bucket across all long values.
- Validate and normalize proportions in the constructor so they always sum to 1.0 (or scale them to a common integer base).
- Consider more flexible bucketing (e.g., scale to 10_000) for finer-grained splits.

## Determinism

Mapping is deterministic and stable as long as group insertion order and proportions remain unchanged.
