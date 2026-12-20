package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link FixedDelay#nextDelay()}.
 */
public class FixedDelay_nextDelay_1_STest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with a known delay value.
        long expectedDelay = 1234L;
        FixedDelay fixedDelay = new FixedDelay(expectedDelay);

        // Act & Assert: nextDelay() should always return the same configured value.
        assertThat("First call to nextDelay() should return the configured delay",
                fixedDelay.nextDelay(), equalTo(expectedDelay));

        assertThat("Second call to nextDelay() should return the same configured delay",
                fixedDelay.nextDelay(), equalTo(expectedDelay));

        assertThat("Third call to nextDelay() should still return the same configured delay",
                fixedDelay.nextDelay(), equalTo(expectedDelay));
    }
}
