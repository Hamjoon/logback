package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getActiveFileName_4_STest {

    /**
     * Helper that creates a minimal {@link FileAppender} and wires it to the given
     * {@link FixedWindowRollingPolicy}. The appender is required because
     * {@code FixedWindowRollingPolicy.start()} accesses {@code parent.isPrudent()}.
     */
    private static FileAppender<Object> createParentAppender() {
        FileAppender<Object> parent = new FileAppender<>();
        parent.setContext(new ContextBase());
        // The actual file does not need to exist for the purpose of this test.
        parent.setFile("logs/app.log");
        parent.start();
        return parent;
    }

    @Test
    public void testGetActiveFileName() {
        // -------------------------------------------------
        // Scenario 1: No compression suffix in the pattern
        // -------------------------------------------------
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        policy.setParent(createParentAppender());               // <-- required parent
        policy.setFileNamePattern("logs/app.%i.log"); // %i token present, no compression
        policy.start();

        String activeFile = policy.getActiveFileName();
        // With index 0 the active file should be "logs/app.0.log"
        assertEquals("logs/app.0.log", activeFile);
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());

        policy.stop();

        // -------------------------------------------------
        // Scenario 2: Compression suffix (.zip) in the pattern
        // -------------------------------------------------
        FixedWindowRollingPolicy zipPolicy = new FixedWindowRollingPolicy();
        zipPolicy.setContext(new ContextBase());
        zipPolicy.setParent(createParentAppender());            // <-- required parent
        zipPolicy.setFileNamePattern("logs/app.%i.zip"); // %i token with ZIP compression
        zipPolicy.start();

        String activeZipFile = zipPolicy.getActiveFileName();
        // When compression is used the active file is the un‑compressed name (no .zip suffix)
        assertEquals("logs/app.0", activeZipFile);
        assertEquals(CompressionMode.ZIP, zipPolicy.getCompressionMode());

        zipPolicy.stop();
    }
}
