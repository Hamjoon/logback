package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractDiscriminator#isStarted()}.
 */
public class AbstractDiscriminator_isStarted_3_STest {

    /**
     * Verifies that {@code isStarted()} reflects the lifecycle state of the discriminator:
     * initially false, true after {@code start()}, and false again after {@code stop()}.
     */
    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract class.
        class TestDiscriminator extends AbstractDiscriminator<Object> {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "value";
            }

            @Override
            public String getKey() {
                return "key";
            }
        }

        TestDiscriminator discriminator = new TestDiscriminator();

        // Initially the discriminator must not be started.
        assertFalse("Discriminator should not be started initially", discriminator.isStarted());

        // After start() it must report started.
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // After stop() it must report not started again.
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());

        // Additional sanity check using Hamcrest matchers.
        discriminator.start();
        assertThat("Discriminator should be started (Hamcrest)", discriminator.isStarted(), Matchers.is(true));
    }
}
