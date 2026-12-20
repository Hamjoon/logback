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

    /**
     * Simple concrete implementation of the abstract tracker for {@link String} values.
     * The {@code isComponentStale} contract is satisfied by always returning {@code false},
     * meaning that stored components never become stale for the purpose of this test.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        @Override
        protected boolean isComponentStale(String component) {
            // In this test scenario components never become stale.
            return false;
        }
    }

    @Test
    public void testFind() {
        // Arrange: create a tracker and populate it with two entries.
        StringTracker tracker = new StringTracker();

        // The concrete {@code add} method may not be present in the version of
        // Logback used for the kata, so we insert entries directly into the
        // protected {@code componentMap}.
        tracker.componentMap.put("firstKey", "firstValue");
        tracker.componentMap.put("secondKey", "secondValue");

        // Act & Assert: exact key lookup returns the correct value.
        assertEquals("firstValue", tracker.find("firstKey"));
        assertEquals("secondValue", tracker.find("secondKey"));

        // Act & Assert: unknown key returns null.
        assertNull(tracker.find("nonExistingKey"));

        // Act & Assert: null key returns null (method guards against NPE).
        assertNull(tracker.find(null));

        // Act & Assert: CoreConstants.ANY (or its literal fallback) should return *some* registered component.
        // The contract of AbstractComponentTracker is to return the first entry when
        // the special ANY key is used. Since the map iteration order is unspecified,
        // we accept either of the two values.
        String anyKey = (CoreConstants.ANY != null) ? CoreConstants.ANY : "*";
        assertThat(tracker.find(anyKey), anyOf(equalTo("firstValue"), equalTo("secondValue")));
    }
}
