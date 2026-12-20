package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_stop_2_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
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
    public void testStop() {
        TestDiscriminator discriminator = new TestDiscriminator();

        // Initially the discriminator should not be started
        assertFalse("Discriminator should be stopped initially", discriminator.isStarted());

        // Start it and verify the state changes to started
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Invoke stop() and verify the state changes back to stopped
        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());

        // Calling stop() again should remain safe and keep the discriminator stopped
        discriminator.stop();
        assertFalse("Discriminator should remain stopped after a second stop()", discriminator.isStarted());
    }
}
