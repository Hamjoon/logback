package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

class ResilientFileOutputStream_toString_Test {

    private static File tempDir;

    private File tempFile;

    private ResilientFileOutputStream resilientStream;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that will hold the test files.
        tempDir = File.createTempFile("resilient-test-", ".dir");
        // The temporary file created above is a regular file; delete it and make a directory.
        if (!tempDir.delete() || !tempDir.mkdir()) {
            throw new IOException("Unable to create temporary directory for tests");
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh temporary file for each test.
        tempFile = File.createTempFile("resilient-output-", ".log", tempDir);
        // Instantiate the class under test. Use a small buffer size; the exact value is irrelevant for toString().
        resilientStream = new ResilientFileOutputStream(tempFile, false, 1024);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream if it was opened.
        if (resilientStream != null) {
            resilientStream.close();
        }
        // Delete the temporary file.
        if (tempFile != null && tempFile.exists()) {
            assertTrue(tempFile.delete(), "Failed to delete temporary file");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Delete the temporary directory and any leftover files.
        if (tempDir != null && tempDir.exists()) {
            // In case some files were not removed, attempt a recursive delete.
            deleteRecursively(tempDir);
        }
    }

    /**
     * Recursively delete a file or directory.
     */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    @Test
    void toString_ShouldReturnClassNameAndIdentityHashCode() {
        // GIVEN – the ResilientFileOutputStream instance has been created in @BeforeEach
        // WHEN
        String actual = resilientStream.toString();
        // THEN
        String expectedPrefix = "c.q.l.c.recovery.ResilientFileOutputStream@";
        assertTrue(actual.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        // Extract the hash part and compare it with System.identityHashCode(this)
        String hashPart = actual.substring(expectedPrefix.length());
        int reportedHash = Integer.parseInt(hashPart);
        int actualHash = System.identityHashCode(resilientStream);
        assertEquals(actualHash, reportedHash, "The hash code reported by toString() must match System.identityHashCode(this)");
    }

    @Test
    void toString_UniquenessAcrossInstances() throws IOException {
        // GIVEN two distinct ResilientFileOutputStream instances
        File anotherTempFile = File.createTempFile("resilient-output-2-", ".log", tempDir);
        ResilientFileOutputStream anotherStream = new ResilientFileOutputStream(anotherTempFile, false, 1024);
        try {
            // WHEN we obtain their toString() representations
            String first = resilientStream.toString();
            String second = anotherStream.toString();
            // THEN the numeric parts must differ
            String prefix = "c.q.l.c.recovery.ResilientFileOutputStream@";
            int hash1 = Integer.parseInt(first.substring(prefix.length()));
            int hash2 = Integer.parseInt(second.substring(prefix.length()));
            assertNotEquals(hash1, hash2, "Two distinct instances should have different identity hash codes");
        } finally {
            anotherStream.close();
            anotherTempFile.delete();
        }
    }

    @Test
    void toString_ConsistencyOnSameInstance() {
        // GIVEN a single ResilientFileOutputStream instance
        // WHEN toString() is called multiple times
        String first = resilientStream.toString();
        String second = resilientStream.toString();
        // THEN the results must be identical
        assertEquals(first, second, "Multiple invocations on the same instance must return identical strings");
    }

    @Test
    void toString_RemainsUnchangedAfterOpenNewOutputStream() throws IOException {
        // GIVEN a captured toString() value before opening a new output stream
        String before = resilientStream.toString();
        // WHEN we open a new underlying output stream
        OutputStream os = resilientStream.openNewOutputStream();
        // Ensure the stream is closed to avoid resource leaks
        os.close();
        // THEN the toString() representation must stay the same
        String after = resilientStream.toString();
        assertEquals(before, after, "toString() must remain unchanged after openNewOutputStream()");
    }

    @Test
    void toString_RemainsUnchangedAfterClose() throws IOException {
        // GIVEN a captured toString() value before closing
        String before = resilientStream.toString();
        // WHEN we explicitly close the ResilientFileOutputStream
        resilientStream.close();
        // THEN the string representation must stay the same
        String after = resilientStream.toString();
        assertEquals(before, after, "toString() must remain unchanged after close()");
    }

    @Test
    void toString_ThreadSafety() throws InterruptedException, ExecutionException {
        // GIVEN a shared ResilientFileOutputStream instance
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            // WHEN each thread calls toString()
            List<Callable<String>> callables = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                callables.add(resilientStream::toString);
            }
            List<Future<String>> futures = executor.invokeAll(callables);
            // Collect results
            List<String> results = new ArrayList<>();
            for (Future<String> f : futures) {
                results.add(f.get());
            }
            // THEN all results must be equal and contain the correct hash code
            String expected = resilientStream.toString();
            for (String s : results) {
                assertEquals(expected, s, "All concurrent toString() calls must return the same value");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void toString_LengthVerification() {
        // GIVEN the expected prefix
        String prefix = "c.q.l.c.recovery.ResilientFileOutputStream@";
        // WHEN we obtain the string representation
        String actual = resilientStream.toString();
        // THEN its length must equal prefix length + length of decimal hash code
        int expectedLength = prefix.length() + Integer.toString(System.identityHashCode(resilientStream)).length();
        assertEquals(expectedLength, actual.length(), "String length should match prefix length plus decimal hash code length");
    }

    @Test
    void toString_DoesNotExposeInternalFilePath() {
        // GIVEN a temporary file used to construct the stream
        String filePath = tempFile.getAbsolutePath();
        // WHEN we call toString()
        String representation = resilientStream.toString();
        // THEN the file path must not appear in the string
        assertFalse(representation.contains(filePath), "toString() must not expose the internal file path");
    }
}