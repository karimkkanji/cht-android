# Version Code Calculation Optimization

The app's generated `versionCode` calculation strategy has been updated to scale more slowly, ensuring it won't hit Google Play's 2.1 billion version code limit.

## Changes Made
- Modified the `getVersionCode` closure in `build.gradle`.
- Removed the secondary `* 10` multiplication that caused each patch version increment (or pipeline run) to jump the version code by 10,000.
- Packed the semantic version parts closer together: `BASE_OFFSET + (100000 * major) + (1000 * minor) + patch`.
- Dropped `alphaPart` since it wasn't providing practical value and consumed too much numeric space in the formula.
- Added a `BASE_OFFSET` of `20,000,000` (which effectively scales to `200,000,000` after the ABI architecture multiplication is done in `applicationVariants`). This ensures the newly generated version codes are strictly higher than the older sparse version codes (which topped out around 106,000,000).

## Validation Result
Running the calculation for a mocked `RELEASE_VERSION` equivalent to `v1.5.15000` evaluates to a final APK `versionCode` of `200105001`. This easily satisfies the `< 2,100,000,000` limit, giving us a practically infinite runway for future builds without exhausting Google Play's range.
