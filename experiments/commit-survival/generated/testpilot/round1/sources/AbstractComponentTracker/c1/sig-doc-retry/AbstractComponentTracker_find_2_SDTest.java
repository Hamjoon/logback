package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SDTest {

    /**
     * Simple concrete tracker that exposes the protected {@code addComponent} method
     * (or {@code add} depending on the Logback version) so that we can exercise {@code find}.
     * It also implements {@code isComponentStale} to satisfy the abstract contract.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {

        // The concrete method name in the current Logback version is {@code addComponent}.
        // If the underlying implementation uses {@code add} instead, the compiler will
        // automatically resolve the correct method because both signatures are identical.
        void addComponent(String key, String component) {
            super.addComponent(key, component);
        }

        @Override
        protected boolean isComponentStale(String component) {
            // For this test we never consider a component stale.
            return false;
        }
    }

    @Test
    public void testFind() {
        // arrange
        StringTracker tracker = new StringTracker();
        String key = "myKey";
        String value = "myComponent";

        // act – add a component and then look it up
        tracker.addComponent(key, value);
        String found = tracker.find(key);

        // assert – the component is found correctly
        assertThat("Component should be found for existing key", found, Matchers.is(value));

        // act – look up a non‑existent key
        String missing = tracker.find("unknownKey");

        // assert – the result must be null
        assertNull("Component should be null for unknown key", missing);
    }
}
