package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SDTest {

    // Simple concrete implementation of the abstract tracker for String values.
    private static class StringTracker extends AbstractComponentTracker<String> {
        // No additional behaviour needed for the test.
    }

    @Test
    public void testFind() {
        // Arrange: create a tracker and populate it with two entries.
        StringTracker tracker = new StringTracker();
        tracker.add("firstKey", "firstValue");
        tracker.add("secondKey", "secondValue");

        // Act & Assert: exact key lookup returns the correct value.
        assertEquals("firstValue", tracker.find("firstKey"));
        assertEquals("secondValue", tracker.find("secondKey"));

        // Act & Assert: unknown key returns null.
        assertNull(tracker.find("nonExistingKey"));

        // Act & Assert: null key returns null (method guards against NPE).
        assertNull(tracker.find(null));

        // Act & Assert: CoreConstants.ANY should return *some* registered component.
        // The contract of AbstractComponentTracker is to return the first entry when
        // the special ANY key is used. Since the map iteration order is unspecified,
        // we accept either of the two values.
        assertThat(tracker.find(CoreConstants.ANY), anyOf(equalTo("firstValue"), equalTo("secondValue")));
    }
}
