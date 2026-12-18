# TV Downloads - retry loses progress after a dropped connection

## Reproduction
1. In beta.6.2, queue two movies from a direct source with a known size, strong ETag and support for byte ranges.
2. Let the first complete and cut the connection partway through the second file.
3. Restore connectivity and select Retry.

The old transfer path deletes the staging file, resets the counter and requests the entire movie again. It should retain verified progress and request only the missing bytes when the source still matches.

## Regression coverage
The local HTTP test server in VodDownloadRecoveryTest cuts a six-byte response after three bytes. After loading the saved validator, the client requests bytes 3 through 5. The result matches the original six bytes. The storage test in VodDownloadAppFolderTest verifies that reopening a partial file preserves its prefix and rejects an incorrect offset.

The focused test suite at 88f9b440e passed all 30 tests. Actual server and storage support varies.
