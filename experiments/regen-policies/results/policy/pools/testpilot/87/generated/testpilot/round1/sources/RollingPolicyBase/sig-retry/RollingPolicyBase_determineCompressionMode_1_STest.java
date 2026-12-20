package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#determineCompressionMode()}.
 */
public class RollingPolicyBase_determineCompressionMode_1_STest {

    /**
     * Simple concrete subclass that exposes the protected method and field.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /** expose the protected method */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /** expose the protected field (must be public to satisfy the interface) */
        @Override
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }

        /** minimal implementations required by the abstract {@link RollingPolicyBase} */
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public boolean isStarted() { return false; }

        @Override
        public void rollover() { /* no‑op */ }

        /** required abstract method from {@link RollingPolicy} */
        @Override
        public String getActiveFileName() {
            // Not needed for this test – return a dummy value.
            return null;
        }
    }

    @Test
    public void testDetermineCompressionMode() {
        // Mock a Logback Context – it is only needed for FileNamePattern construction.
        Context ctx = Mockito.mock(Context.class);

        // ---- .gz suffix should yield CompressionMode.GZ ----
        TestRollingPolicy rpGz = new TestRollingPolicy();
        rpGz.setContext(ctx);
        rpGz.setFileNamePattern("log-%d{yyyy-MM-dd}.gz");
        rpGz.invokeDetermineCompressionMode();
        assertThat(rpGz.getCompressionMode(), Matchers.is(CompressionMode.GZ));

        // ---- .zip suffix should yield CompressionMode.ZIP ----
        TestRollingPolicy rpZip = new TestRollingPolicy();
        rpZip.setContext(ctx);
        rpZip.setFileNamePattern("log-%d{yyyy-MM-dd}.zip");
        rpZip.invokeDetermineCompressionMode();
        assertThat(rpZip.getCompressionMode(), Matchers.is(CompressionMode.ZIP));

        // ---- No recognised suffix should yield CompressionMode.NONE ----
        TestRollingPolicy rpNone = new TestRollingPolicy();
        rpNone.setContext(ctx);
        rpNone.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        rpNone.invokeDetermineCompressionMode();
        assertThat(rpNone.getCompressionMode(), Matchers.is(CompressionMode.NONE));
    }
}
