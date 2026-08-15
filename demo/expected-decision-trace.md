# Fixture decision trace

The fixture is submitted in the listed order. Every unique submission creates a state snapshot; the seventh is an idempotent replay and creates none.

| Event | Expected HTTP result | Reason |
|---|---:|---|
| `late-30` | 200 | Initially accepted. |
| `early-00` | 200 | Earlier start wins and displaces `late-30` after deterministic recomputation. |
| `room-clash` | 409 | Overlaps accepted `early-00` in room `r-1`. |
| `boundary-45` | 200 | Starts exactly when `early-00` ends; boundary is not an overlap. |
| `same-start-z` | 200 | Initially accepted. |
| `same-start-a` | 200 | Same start, lexicographically earlier id wins and displaces `same-start-z`. |
| replay `early-00` | 200 | Skipped; no snapshot or audit rows are added. |

At state version 6, accepted event IDs are `early-00`, `boundary-45`, and `same-start-a`. Audit records are stored in MySQL's `audit_records` table; each unique ingestion writes a complete decision trace for all known events at that version.
