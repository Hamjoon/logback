package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_stop_2_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {

        @Override
        public String getDiscriminatingValue(Object event) {
            // Simple deterministic value for the test
            return "test";
        }

        @Override
        public String getKey() {
            // Required abstract method from the Discriminator interface
            return "testKey";
        }
    }

    @Test
    public void testStop() {
        TestDiscriminator discriminator = new TestDiscriminator();

        // Initially the discriminator should not be started
        assertFalse("Discriminator should be stopped before start()", discriminator.isStarted());

        // Start it and verify the state
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Invoke stop() and verify that it is no longer started
        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());

        // Calling stop() again should remain safe and keep the discriminator stopped
        discriminator.stop();
        assertFalse("Discriminator should stay stopped after a second stop()", discriminator.isStarted());
    }
}
