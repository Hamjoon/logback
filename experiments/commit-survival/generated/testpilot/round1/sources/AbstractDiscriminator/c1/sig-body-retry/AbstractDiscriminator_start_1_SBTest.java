package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link AbstractDiscriminator#start()} method.
 */
public class AbstractDiscriminator_start_1_SBTest {

    /**
     * Verifies that invoking {@code start()} on a concrete {@link AbstractDiscriminator}
     * implementation sets the internal {@code started} flag to {@code true}.
     */
    @Test
    public void testStart() {
        // Arrange: create a minimal concrete discriminator
        class TestDiscriminator extends AbstractDiscriminator<Object> {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "test";
            }

            // AbstractDiscriminator (or its super‑interface) requires a getKey() implementation.
            @Override
            public String getKey() {
                // The actual key value is irrelevant for this test.
                return "testKey";
            }
        }

        TestDiscriminator discriminator = new TestDiscriminator();

        // Pre‑condition: the discriminator must not be started yet
        assertThat("Pre‑condition: discriminator should not be started",
                discriminator.isStarted(),
                Matchers.is(false));

        // Act: start the discriminator
        discriminator.start();

        // Assert: the started flag is now true
        assertThat("After start() the discriminator must be started",
                discriminator.isStarted(),
                Matchers.is(true));
    }
}
