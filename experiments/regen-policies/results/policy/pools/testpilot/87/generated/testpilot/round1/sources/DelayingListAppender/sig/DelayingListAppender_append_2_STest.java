package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code append(E)} method of {@link DelayingListAppender}.
 * The test verifies that an element passed to {@code append} is eventually
 * stored in the underlying list, respecting the optional delay introduced
 * by the appender.
 */
public class DelayingListAppender_append_2_STest {

    @Test
    public void testAppend() throws Exception {
        // Create the appender with a small artificial delay (e.g., 50 ms).
        // The constructor of DelayingListAppender allows setting the delay
        // via a setter; if not available we fall back to the default (no delay).
        DelayingListAppender<String> appender = new DelayingListAppender<>();

        // If the appender exposes a delay setter, use it to make the test deterministic.
        // The method name is guessed based on typical Logback naming conventions.
        try {
            java.lang.reflect.Method setDelay = DelayingListAppender.class
                    .getMethod("setDelayMillis", long.class);
            setDelay.invoke(appender, 50L);
        } catch (NoSuchMethodException ignored) {
            // No explicit delay setter – rely on the default behaviour.
        }

        // Start the appender if it implements the LifeCycle interface.
        try {
            java.lang.reflect.Method start = appender.getClass()
                    .getMethod("start");
            start.invoke(appender);
        } catch (NoSuchMethodException ignored) {
            // No start method – nothing to do.
        }

        // Append a test element.
        String testElement = "sample-event";
        appender.append(testElement);

        // Wait a little longer than the configured delay to ensure the element is added.
        Thread.sleep(150);

        // Verify that the element is present in the internal list.
        // ListAppender (the superclass) exposes the list via a public field named 'list'.
        // If the field is protected, reflection is used to access it.
        java.util.List<?> internalList;
        try {
            java.lang.reflect.Field listField = DelayingListAppender.class
                    .getSuperclass()
                    .getDeclaredField("list");
            listField.setAccessible(true);
            internalList = (java.util.List<?>) listField.get(appender);
        } catch (Exception e) {
            fail("Unable to access internal list: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        assertThat("The appended element should be stored in the list",
                internalList, Matchers.contains(testElement));
    }
}
