package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBase_getCompressionMode_5_STest {

    /**
     * Verify that {@link RollingPolicyBase#getCompressionMode()} returns the correct
     * {@link CompressionMode} based on the supplied {@link FileNamePattern}.
     */
    @Test
    public void testGetCompressionMode() {
        // Helper concrete class – only the abstract {@code rollover()} method needs implementation.
        class DummyRollingPolicy extends RollingPolicyBase {
            @Override
            public void rollover() {
                // No‑op for the purpose of this test.
            }

            @Override
            public void setParent(FileAppender<?> parent) {
                // No‑op – not needed for this test.
            }

            @Override
            public FileAppender<?> getParent() {
                return null;
            }
        }

        // ---------- GZ compression ----------
        DummyRollingPolicy gzPolicy = new DummyRollingPolicy();
        gzPolicy.setContext(new ContextBase());
        gzPolicy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        assertTrue("Policy should start successfully", gzPolicy.start());
        assertEquals("Compression mode should be GZ for pattern ending with .gz",
                CompressionMode.GZ, gzPolicy.getCompressionMode());

        // ---------- ZIP compression ----------
        DummyRollingPolicy zipPolicy = new DummyRollingPolicy();
        zipPolicy.setContext(new ContextBase());
        zipPolicy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.zip");
        assertTrue("Policy should start successfully", zipPolicy.start());
        assertEquals("Compression mode should be ZIP for pattern ending with .zip",
                CompressionMode.ZIP, zipPolicy.getCompressionMode());

        // ---------- No compression ----------
        DummyRollingPolicy nonePolicy = new DummyRollingPolicy();
        nonePolicy.setContext(new ContextBase());
        nonePolicy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        assertTrue("Policy should start successfully", nonePolicy.start());
        assertEquals("Compression mode should be NONE when pattern has no compression suffix",
                CompressionMode.NONE, nonePolicy.getCompressionMode());
    }
}
