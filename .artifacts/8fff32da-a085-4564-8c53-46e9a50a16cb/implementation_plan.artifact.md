# Implementation Plan

To prevent the `versionCode` from rapidly approaching the Google Play limit of 2,100,000,000, we need to adjust how the version code is calculated in `build.gradle`.

## Current Strategy & Problem
Currently, the formula is roughly:
`versionCode = (1,000,000 * major) + (10,000 * minor) + (100 * patch) + alphaPart`
This is then multiplied by `10` in `getVersionCode()`, and multiplied by `10` **again** in `applicationVariants`.
Because of these dual multipliers, a single pipeline increment (where `patch` increases by 1) causes the final `versionCode` to increase by **10,000**. This rapid consumption skips 9,999 version codes per build and will exhaust the limit too quickly.

## Proposed Changes
We will adjust the multipliers in `build.gradle` so that the `patch` (which is mapped to the Pipeline ID) increments the final `versionCode` by **10** instead of **10,000**. (The multiplier of 10 is needed to reserve the last digit for ABI architectures like `arm64-v8a`).

To ensure the new version codes are strictly greater than the currently published ones (so Google Play doesn't reject them), we will add a constant "epoch" offset to the new formula.

1. Remove the unnecessary `return versionCode * 10` multiplier from `getVersionCode()`.
2. Redefine the `versionCode` calculation to pack the digits more densely:
   ```groovy
   // Provide a base offset to ensure it's higher than any previously published APKs
   // Note: Since this will be multiplied by 10 later for the ABI, the final base will be 200,000,000
   int BASE_OFFSET = 20000000
   versionCode = BASE_OFFSET + (100000 * versionParts[0]) + (1000 * versionParts[1]) + versionParts[2]
   ```
3. The final `versionCodeOverride` will be `variant.versionCode * 10 + versionAugmentation`.
   - A single pipeline increment will now only increase the final APK version code by 10.
   - We will easily stay under the 2,100,000,000 limit for hundreds of thousands of pipeline builds.

## User Review Required
> [!IMPORTANT]
> The final base offset is configured to `200,000,000` (200 million), assuming your currently published `versionCode` on the Play Store is less than that. (The highest generated in this project recently was likely around 106,000,000). Please confirm if this is acceptable, or let me know the highest published `versionCode` so I can adjust the offset perfectly.
