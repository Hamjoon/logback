package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_7_SBTest {

    @Test
    public void testShouldIgnoreForElementPath() throws Exception {
        // Arrange: create a recorder instance (no special context required for this test)
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Use reflection to access the protected method
        java.lang.reflect.Method method = SaxEventRecorder.class
                .getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        method.setAccessible(true);

        // Act: invoke the method with a tag name that is not expected to be ignored
        boolean result = (Boolean) method.invoke(recorder, "foo");

        // Assert: the method should return false for a non‑ignored element name
        assertFalse("The tag name 'foo' should not be ignored", result);
    }
}
