package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractDiscriminator} used only for testing.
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

        // Before start() the discriminator must report not started.
        assertFalse("Discriminator should not be started before start() is called", discriminator.isStarted());

        // Invoke start() – the superclass implementation sets the internal 'started' flag.
        discriminator.start();

        // After start() the discriminator must report started.
        assertTrue("Discriminator should be started after start() is called", discriminator.isStarted());
    }
}
