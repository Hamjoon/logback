package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractDiscriminator}
     * required for exercising the {@code isStarted()} method.
     */
    private static class DummyDiscriminator extends AbstractDiscriminator<String> {
        @Override
        public String getDiscriminatingValue(String event) {
            return "dummy";
        }

        @Override
        public String getKey() {
            return "key";
        }
    }

    @Test
    public void testIsStarted() {
        DummyDiscriminator discriminator = new DummyDiscriminator();

        // Before start() the discriminator must report not started.
        assertFalse("Discriminator should not be started initially", discriminator.isStarted());

        // After start() it should report started.
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // After stop() it should report not started again.
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());
    }
}
