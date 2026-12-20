package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ResilientFileOutputStream_getDescription_Test {

    /**
     * Temporary directory supplied by JUnit5
     */
    @TempDir
    static Path tempDir;

    /**
     * Instance under test
     */
    private ResilientFileOutputStream resilientFileOutputStream;

    /**
     * The temporary file used for the test
     */
    private File tempFile;

    /**
     * The temporary file used for the default construction in {@code @BeforeEach}.
     */
    private File defaultTempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file – this file is only needed to be able to construct the
        // ResilientFileOutputStream instance. Individual test cases will replace the
        // internal {@code file} field as required.
        defaultTempFile = File.createTempFile("resilient-test-", ".log", tempDir.toFile());
        // Keep a reference to the file that the stream was constructed with; this is the
        // file we expect {@code getDescription()} to report in the simple test.
        tempFile = defaultTempFile;
        // The constructor signature (File, boolean, int) is inferred from the original
        // test framework. It creates a stream that writes to {@code defaultTempFile}.
        resilientFileOutputStream = new ResilientFileOutputStream(defaultTempFile, false, 1024);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the stream if it is still open and delete the temporary file.
        try {
            if (resilientFileOutputStream != null) {
                resilientFileOutputStream.close();
            }
        } catch (IOException ignored) {
            // Ignored – we are only interested in cleanup.
        }
        if (defaultTempFile != null && defaultTempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            defaultTempFile.delete();
        }
    }

    /**
     * Provides the different scenarios for {@code getDescription()}.
     *
     * @return a stream of arguments: (file to inject into the stream, expected description, test case description)
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> descriptionProvider() throws IOException {
        // 1️⃣ Normal temporary file (already created in @BeforeEach, but we create a fresh one for clarity)
        File normalFile = File.createTempFile("normal-", ".log");
        // 2️⃣ Null file – we simply pass {@code null}
        File nullFile = null;
        // 3️⃣ File with spaces and Unicode characters
        File unicodeFile = new File(tempDir.toFile(), "path with spaces and unicode ß.txt");
        // Ensure the file actually exists on disk (not strictly required for getDescription(),
        // but mirrors realistic usage)
        unicodeFile.createNewFile();
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(normalFile, "file [" + normalFile + "]", "When the internal `file` field is a regular File instance"), org.junit.jupiter.params.provider.Arguments.of(nullFile, "file [null]", "When the internal `file` field is null"), org.junit.jupiter.params.provider.Arguments.of(unicodeFile, "file [" + unicodeFile + "]", "When the file path contains spaces and Unicode characters"));
    }

    /**
     * Utility method that uses reflection to set the private {@code file} field of
     * {@link ResilientFileOutputStream}. This is required for the null‑file scenario
     * because the public constructor always initialises the field.
     *
     * @param instance the stream instance whose field should be modified
     * @param file     the {@link File} value (or {@code null}) to assign
     * @throws Exception if reflection access fails
     */
    private static void setPrivateFileField(ResilientFileOutputStream instance, File file) throws Exception {
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(instance, file);
    }

    @Test
    void getDescription_returnsFilePathInBrackets() {
        // GIVEN – the ResilientFileOutputStream has been constructed with `tempFile`
        // (setup performed in @BeforeEach)
        // WHEN
        String description = resilientFileOutputStream.getDescription();
        // THEN
        // The description must contain the literal "file [" followed by the file's `toString`
        // representation and a closing bracket.
        String expected = "file [" + tempFile + "]";
        assertEquals(expected, description, "The description should exactly match the expected format.");
    }

    /**
     * Parameterized test that verifies the string returned by {@code getDescription()}
     * for various internal {@code file} states.
     *
     * @param injectedFile the {@link File} instance (or {@code null}) to set into the stream
     * @param expected      the exact string we expect {@code getDescription()} to return
     * @param caseDesc      a human‑readable description used in the test name
     * @throws Exception if reflection fails
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("descriptionProvider")
    void getDescription_variousScenarios(File injectedFile, String expected, String caseDesc) throws Exception {
        // -------------------------------------------------
        // GIVEN – a ResilientFileOutputStream constructed in @BeforeEach.
        // -------------------------------------------------
        // The stream already points to {@code defaultTempFile}. We now replace the
        // private `file` field with the value required for this test case.
        setPrivateFileField(resilientFileOutputStream, injectedFile);
        // -------------------------------------------------
        // WHEN – invoke the method under test.
        // -------------------------------------------------
        String actualDescription = resilientFileOutputStream.getDescription();
        // -------------------------------------------------
        // THEN – the description must match the expected format.
        // -------------------------------------------------
        assertEquals(expected, actualDescription, "Description does not match the expected value for case: " + caseDesc);
    }
}
