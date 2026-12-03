# Instagram Unfollower Tracker (MVP)

Build an Android application that allows users to monitor their Instagram followers and identify non-mutual followers (people the user follows who do not follow them back) and potential unfollowers using exported Instagram data files.

## User Review Required

* **Data Import Method**: The app will rely on the user manually exporting their data from Instagram (via "Download Your Information") and providing the exported files to the app. This bypasses API restrictions but requires manual user action for each snapshot.

## Open Questions

* **File Format**: Instagram provides data in JSON or HTML format. We should focus on the **JSON format** for reliable parsing. Should we support both?
* **File Versioning**: As Instagram updates their export format, the parser might break. How should we handle unsupported formats?

## Proposed Changes

### Data Layer
#### [NEW] File Parser & Storage
- Implement a parser to process exported Instagram JSON files.
- Implement Room database to store snapshots of follower and following lists extracted from the files.
- Use DataStore for storing user preferences and settings.

### Core Logic
#### [NEW] Comparison Engine
- Logic to compare snapshots to detect unfollowers.
- Logic to identify non-mutual connections.

### UI
#### [NEW] Compose UI
- Implement Jetpack Compose with Material Adaptive for responsive design.
- Implement a file picker to allow users to select the exported Instagram data file.
- Use Jetpack Navigation 3 for state-driven navigation.

## Verification Plan

### Automated Tests
- Unit tests for the JSON parser.
- Unit tests for the comparison logic.
- Integration tests for Room database.

### Manual Verification
- Verify UI responsiveness on different screen sizes.
- Verify correctness of the non-mutual follower list.
- Verify the file import process and parsing accuracy.
