package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class StringListAppender_start_1_STest {

    /**
     * Utility method that uses reflection to obtain the internal {@code List<String>}
     * from a {@link StringListAppender}. This works regardless of whether the class
     * provides a public accessor method.
     */
    @SuppressWarnings("unchecked")
    private List<String> getInternalStringList(StringListAppender appender) {
        try {
            Field field = StringListAppender.class.getDeclaredField("stringList");
            field.setAccessible(true);
            return (List<String>) field.get(appender);
        } catch (NoSuchFieldException e) {
            fail("StringListAppender does not have a field named 'stringList'");
            return null; // unreachable
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'stringList' field of StringListAppender");
            return null; // unreachable
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a fresh appender instance
        StringListAppender appender = new StringListAppender();

        // Pre‑condition checks
        assertFalse("Appender should not be started before start() is called", appender.isStarted());
        assertNull("Internal list should be null before start()", getInternalStringList(appender));

        // Act: start the appender
        appender.start();

        // Assert: appender is now started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Assert: internal list is initialised and empty
        List<String> listAfterStart = getInternalStringList(appender);
        assertNotNull("Internal list must be initialised by start()", listAfterStart);
        assertTrue("Internal list must be empty after start()", listAfterStart.isEmpty());

        // Act again: call start() a second time to ensure idempotence
        appender.start();

        // Assert: state remains consistent
        assertTrue("Appender should remain started after a second start()", appender.isStarted());
        List<String> listAfterSecondStart = getInternalStringList(appender);
        assertNotNull("Internal list must still be non‑null after a second start()", listAfterSecondStart);
        assertTrue("Internal list must still be empty after a second start()", listAfterSecondStart.isEmpty());
    }
}
