package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_setFilename_Test {

    /**
     * Instance of the class under test.
     */
    private OnFileStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        listener = new OnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC and clarifies intent.
        listener = null;
    }

    @Test
    @DisplayName("setFilename stores the provided filename")
    void setFilename_ShouldStoreProvidedValue() {
        // given
        String expected = "my-log-file.log";
        // when
        listener.setFilename(expected);
        // then
        assertEquals(expected, listener.getFilename(), "The filename stored by the listener should match the value passed to setFilename");
    }

    @Test
    @DisplayName("setFilename accepts null and getFilename returns null")
    void setFilename_ShouldAcceptNull() {
        // given
        String expected = null;
        // when
        listener.setFilename(expected);
        // then
        assertNull(listener.getFilename(), "When null is passed to setFilename, getFilename should return null");
    }

    // ----------------------------------------------------------------
    @Test
    @DisplayName("Normal filename is stored unchanged")
    void testSetFilename_Normal() {
        // description: Set a typical log file name and verify that getFilename() returns the same string.
        String expected = "application.log";
        listener.setFilename(expected);
        assertEquals(expected, listener.getFilename(), "The listener should return the exact filename that was set.");
    }

    // ----------------------------------------------------------------
    @Test
    @DisplayName("Null filename is accepted")
    void testSetFilename_Null() {
        // description: Pass null to setFilename and ensure that getFilename() returns null without throwing an exception.
        listener.setFilename(null);
        assertNull(listener.getFilename(), "getFilename() should return null after setFilename(null).");
    }

    // ----------------------------------------------------------------
    @Test
    @DisplayName("Empty string filename is stored unchanged")
    void testSetFilename_EmptyString() {
        // description: Set an empty string as the filename and verify that getFilename() returns an empty string.
        String expected = "";
        listener.setFilename(expected);
        assertEquals(expected, listener.getFilename(), "The listener should store and return an empty string as the filename.");
    }

    // ----------------------------------------------------------------
    @Test
    @DisplayName("Filename with special characters is stored unchanged")
    void testSetFilename_SpecialCharacters() {
        // description: Provide a filename containing path separators and various special characters; the listener should store the value unchanged.
        String expected = "/tmp/log_!@#$%^&*().log";
        listener.setFilename(expected);
        assertEquals(expected, listener.getFilename(), "Special characters in the filename must be preserved.");
    }

    // ----------------------------------------------------------------
    @Test
    @DisplayName("Very long filename (5,000 chars) is stored without truncation")
    void testSetFilename_LongString() {
        // description: Set an excessively long filename (5,000 characters) to verify that the field can hold large strings without truncation or error.
        String longPart = "a".repeat(5000);
        String expected = longPart + ".log";
        listener.setFilename(expected);
        assertEquals(expected, listener.getFilename(), "The listener should correctly store a very long filename.");
    }

    // ----------------------------------------------------------------
    @Test
    @DisplayName("Unicode characters in filename are stored correctly")
    void testSetFilename_UnicodeCharacters() {
        // description: Use a filename containing Unicode characters (Chinese characters and a check‑mark) to ensure proper handling of non‑ASCII text.
        String expected = "日志文件_测试_✓.log";
        listener.setFilename(expected);
        assertEquals(expected, listener.getFilename(), "Unicode characters must be preserved in the stored filename.");
    }

    // ----------------------------------------------------------------
    @Test
    @DisplayName("Multiple calls to setFilename overwrite previous value")
    void testSetFilename_MultipleCalls() {
        // description: Call setFilename twice with different values and verify that the last call overwrites the previous value.
        String first = "first.log";
        String second = "second.log";
        listener.setFilename(first);
        // Verify intermediate state (optional but useful for clarity)
        assertEquals(first, listener.getFilename(), "After first call, filename should be the first value.");
        listener.setFilename(second);
        assertEquals(second, listener.getFilename(), "After second call, filename should be overwritten with the second value.");
    }
}