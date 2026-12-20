package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_stop_2_STest {

    // Simple concrete implementation of the abstract class for testing purposes
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object event) {
            return "test";
        }

        // AbstractDiscriminator requires a concrete implementation of getKey()
        @Override
        public String getKey() {
            return "testKey";
        }
    }

    @Test
    public void testStop() {
        // Arrange: create and start the discriminator
        TestDiscriminator discriminator = new TestDiscriminator();
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Act: stop the discriminator
        discriminator.stop();

        // Assert: the discriminator reports it is no longer started
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());

        // Act again: calling stop on an already stopped discriminator should be safe
        discriminator.stop();

        // Assert: still not started and no exception thrown
        assertFalse("Discriminator should remain not started after a second stop()", discriminator.isStarted());
    }
}
