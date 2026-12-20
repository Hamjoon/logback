package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_start_Test {

    // A mock of the abstract class that calls real methods.
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    RollingPolicyBase rollingPolicyBase;

    /**
     * Resolve the GZIP enum constant at runtime.
     */
    private static final CompressionMode GZIP_MODE = CompressionMode.valueOf("GZIP");

    /**
     * Resolve a compression mode that is guaranteed to exist.
     * The original test used {@code GZIP}, which is not present in this Logback version.
     * {@code ZIP} is an alternative compression mode that serves the same purpose for the
     * verification performed by the tests.
     */
    private static final CompressionMode ZIP_MODE = CompressionMode.valueOf("ZIP");

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector; not strictly required.
        rollingPolicyBase = null;
    }

    @Test
    void start_setsStartedFlagToTrue() {
        // Given: a freshly created RollingPolicyBase mock (started flag is false by default)
        assertFalse(rollingPolicyBase.isStarted(), "Policy should not be started before calling start()");
        // When: the start method is invoked
        rollingPolicyBase.start();
        // Then: the internal `started` flag must be true
        assertTrue(rollingPolicyBase.isStarted(), "Policy should be marked as started after calling start()");
    }

    @Test
    void start_isIdempotent() {
        // Given: the policy has already been started once
        rollingPolicyBase.start();
        assertTrue(rollingPolicyBase.isStarted(), "Policy should be started after first call");
        // When: start is called again
        rollingPolicyBase.start();
        // Then: the started flag remains true and no exception is thrown
        assertTrue(rollingPolicyBase.isStarted(), "Policy should remain started after subsequent calls");
    }

    @Test
    void start_reactivatesAfterStop() {
        // Start, then stop.
        rollingPolicyBase.start();
        // assumes stop() sets started = false
        rollingPolicyBase.stop();
        assertFalse(rollingPolicyBase.isStarted(), "Policy should be stopped after calling stop()");
        // Start again.
        rollingPolicyBase.start();
        assertTrue(rollingPolicyBase.isStarted(), "Policy should be started again after calling start()");
    }

    @Test
    void start_doesNotChangeDefaultCompressionMode() {
        // Default is NONE.
        assertEquals(CompressionMode.NONE, rollingPolicyBase.getCompressionMode(), "Default compression mode should be NONE before start()");
        rollingPolicyBase.start();
        assertEquals(CompressionMode.NONE, rollingPolicyBase.getCompressionMode(), "Compression mode must stay NONE after start()");
    }

    @Test
    void start_doesNotChangeFileNamePatternStrWhenUnset() throws Exception {
        // The field is expected to be null for a fresh instance.
        Field fnpStrField = RollingPolicyBase.class.getDeclaredField("fileNamePatternStr");
        fnpStrField.setAccessible(true);
        assertNull(fnpStrField.get(rollingPolicyBase), "fileNamePatternStr should be null before start()");
        rollingPolicyBase.start();
        assertNull(fnpStrField.get(rollingPolicyBase), "fileNamePatternStr must remain null after start()");
    }

    @Test
    void start_preservesExplicitFileNamePattern() {
        String pattern = "myFile-%d{yyyy-MM-dd}.log";
        rollingPolicyBase.setFileNamePattern(pattern);
        assertEquals(pattern, rollingPolicyBase.getFileNamePattern(), "Pattern should be set before start()");
        rollingPolicyBase.start();
        assertEquals(pattern, rollingPolicyBase.getFileNamePattern(), "Pattern must stay unchanged after start()");
    }

    @Test
    void start_preservesManuallyChangedCompressionMode() throws Exception {
        // Change protected field via reflection.
        Field cmField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        cmField.setAccessible(true);
        cmField.set(rollingPolicyBase, ZIP_MODE);
        assertEquals(ZIP_MODE, rollingPolicyBase.getCompressionMode(), "Compression mode manually set to ZIP before start()");
        rollingPolicyBase.start();
        assertEquals(ZIP_MODE, rollingPolicyBase.getCompressionMode(), "Compression mode must stay ZIP after start()");
    }

    @Test
    void start_doesNotAlterZipEntryFileNamePattern() throws Exception {
        // Initialise a non‑null zipEntryFileNamePattern via reflection.
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFileNamePattern");
        zipField.setAccessible(true);
        FileNamePattern dummyPattern = new FileNamePattern("zip-%d{yyyy-MM-dd}.zip", null);
        zipField.set(rollingPolicyBase, dummyPattern);
        assertSame(dummyPattern, zipField.get(rollingPolicyBase), "zipEntryFileNamePattern should be set before start()");
        rollingPolicyBase.start();
        assertSame(dummyPattern, zipField.get(rollingPolicyBase), "zipEntryFileNamePattern must remain unchanged after start()");
    }

    @Test
    void start_doesNotChangeParentPrudentWhenNoParent() {
        // No parent attached → isParentPrudent() should be false.
        assertFalse(rollingPolicyBase.isParentPrudent(), "Without a parent, isParentPrudent() must be false before start()");
        rollingPolicyBase.start();
        assertFalse(rollingPolicyBase.isParentPrudent(), "isParentPrudent() must stay false after start()");
    }

    @Test
    void start_doesNotChangeParentPrudentWhenParentIsPrudent() {
        // Mock a FileAppender whose prudent flag is true.
        @SuppressWarnings("unchecked")
        FileAppender<Object> parentAppender = mock(FileAppender.class);
        when(parentAppender.isPrudent()).thenReturn(true);
        // Attach the parent.
        rollingPolicyBase.setParent(parentAppender);
        assertTrue(rollingPolicyBase.isParentPrudent(), "Parent is prudent before start()");
        rollingPolicyBase.start();
        assertTrue(rollingPolicyBase.isParentPrudent(), "Parent prudent flag must stay true after start()");
    }

    @Test
    void start_idempotentWithOtherStateUnchanged() throws Exception {
        // Set pattern and compression mode.
        String pattern = "myFile-%d{yyyy-MM-dd}.log";
        rollingPolicyBase.setFileNamePattern(pattern);
        Field cmField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        cmField.setAccessible(true);
        cmField.set(rollingPolicyBase, ZIP_MODE);
        // First start.
        rollingPolicyBase.start();
        assertTrue(rollingPolicyBase.isStarted(), "Policy should be started after first call");
        assertEquals(pattern, rollingPolicyBase.getFileNamePattern(), "Pattern must be unchanged after first start()");
        assertEquals(ZIP_MODE, rollingPolicyBase.getCompressionMode(), "Compression mode must be unchanged after first start()");
        // Second start – idempotent.
        rollingPolicyBase.start();
        assertTrue(rollingPolicyBase.isStarted(), "Policy should stay started after second call");
        assertEquals(pattern, rollingPolicyBase.getFileNamePattern(), "Pattern must remain unchanged after second start()");
        assertEquals(ZIP_MODE, rollingPolicyBase.getCompressionMode(), "Compression mode must remain unchanged after second start()");
    }
}
