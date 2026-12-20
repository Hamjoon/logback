package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_start_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractDiscriminator}
     * required for exercising the {@code start()} method.
     */
    private static class DummyDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object event) {
            return "dummy";
        }

        @Override
        public String getKey() {
            return "key";
        }
    }

    @Test
    public void testStart() {
        DummyDiscriminator discriminator = new DummyDiscriminator();

        // Before start() the component must not be marked as started.
        assertFalse("Discriminator should not be started initially", discriminator.isStarted());

        // Invoke the method under test.
        discriminator.start();

        // After start() the started flag must be true.
        assertTrue("Discriminator should be started after calling start()", discriminator.isStarted());
    }
}
