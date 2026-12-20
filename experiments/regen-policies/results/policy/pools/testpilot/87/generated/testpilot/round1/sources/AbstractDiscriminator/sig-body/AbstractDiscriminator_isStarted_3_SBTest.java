package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}
     * required for testing the {@code isStarted()} behaviour.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object event) {
            return "test";
        }

        @Override
        public String getKey() {
            return "key";
        }
    }

    @Test
    public void testIsStarted() {
        TestDiscriminator discriminator = new TestDiscriminator();

        // Before any lifecycle call the discriminator must not be started.
        assertFalse("Discriminator should be not started initially", discriminator.isStarted());

        // Starting the discriminator should flip the internal flag.
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Stopping the discriminator should reset the flag.
        discriminator.stop();
        assertFalse("Discriminator should be not started after stop()", discriminator.isStarted());
    }
}
