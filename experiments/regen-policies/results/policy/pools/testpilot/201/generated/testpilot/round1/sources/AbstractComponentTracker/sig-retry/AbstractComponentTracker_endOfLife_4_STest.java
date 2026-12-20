package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_STest {

    @Test
    public void testEndOfLife() throws Exception {
        // ---------- scenario 1 : normal removal ----------
        // create a concrete instance of the abstract class
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            protected boolean isComponentStale(Object component) {
                // For this test we never consider a component stale
                return false;
            }
        };

        // use reflection to obtain the internal components map
        Field componentsField = AbstractComponentTracker.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> componentsMap = (Map<String, Object>) componentsField.get(tracker);

        // put a component in the tracker
        String key = "myKey";
        Object component = new Object();
        tracker.startOfLife(key, component);

        // verify that the component is present
        assertTrue("Component should be registered before endOfLife", componentsMap.containsKey(key));

        // invoke endOfLife and verify removal
        tracker.endOfLife(key);
        assertFalse("Component should be removed after endOfLife", componentsMap.containsKey(key));

        // ---------- scenario 2 : endOfLife on a non‑existent key ----------
        // create a tracker that records error messages
        AbstractComponentTracker errorTracker = new AbstractComponentTracker() {
            final List<String> errors = new ArrayList<>();

            @Override
            public void addError(String msg) {
                errors.add(msg);
            }

            @Override
            protected boolean isComponentStale(Object component) {
                // Not relevant for this scenario
                return false;
            }
        };

        // invoke endOfLife with a key that was never started
        String missingKey = "missingKey";
        errorTracker.endOfLife(missingKey);

        // retrieve the recorded errors via reflection
        Field errorsField = errorTracker.getClass().getDeclaredField("errors");
        errorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> recordedErrors = (List<String>) errorsField.get(errorTracker);

        // assert that an appropriate error was logged
        assertThat("An error should be recorded for a missing component",
                recordedErrors, Matchers.hasItem(Matchers.containsString(missingKey)));
    }
}
