package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_stop_2_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}
     * that exposes the protected {@code started} flag via {@code isStarted()}.
     */
    static class TestDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object event) {
            return null;
        }

        @Override
        public String getKey() {
            return "test";
        }

        /** Expose the protected {@code started} field for assertions. */
        public boolean isStarted() {
            return this.started;
        }
    }

    @Test
    public void testStop() {
        TestDiscriminator discriminator = new TestDiscriminator();

        // Initially the discriminator should not be started.
        assertFalse("Discriminator should be initially stopped", discriminator.isStarted());

        // Start it and verify the flag flips to true.
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Invoke stop() and verify the flag is cleared.
        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());
    }
}
