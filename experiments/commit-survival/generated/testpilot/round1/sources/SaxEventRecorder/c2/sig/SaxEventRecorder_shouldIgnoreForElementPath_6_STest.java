package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_6_STest {

    /**
     * Helper subclass that makes the protected {@code shouldIgnoreForElementPath}
     * method publicly accessible for testing.
     */
    private static class TestRecorder extends SaxEventRecorder {
        TestRecorder(ContextAwareImpl ca) {
            super(ca);
        }

        boolean publicShouldIgnore(String tagName) {
            return shouldIgnoreForElementPath(tagName);
        }
    }

    @Test
    public void testShouldIgnoreForElementPath() throws Exception {
        // --------------------------------------------------------------------
        // Set‑up a recorder with a dummy ContextAwareImpl (the context itself is
        // not used by the method under test).
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ContextAwareImpl ca = new ContextAwareImpl(mockContext);
        TestRecorder recorder = new TestRecorder(ca);

        // --------------------------------------------------------------------
        // The SaxEventRecorder keeps an ElementPath instance in a protected
        // field named "elementPath".  We initialise it manually via reflection.
        // --------------------------------------------------------------------
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath elementPath = new ElementPath();
        elementPathField.set(recorder, elementPath);

        // --------------------------------------------------------------------
        // 1. When the element path is empty, the root "configuration" element
        //    must NOT be ignored.
        // --------------------------------------------------------------------
        assertFalse("Root configuration element should not be ignored",
                recorder.publicShouldIgnore(CoreConstants.CONFIGURATION_TAG));

        // --------------------------------------------------------------------
        // 2. After we push a dummy element onto the path, the same tag should be
        //    ignored because it is no longer the root element.
        // --------------------------------------------------------------------
        elementPath.push("dummyParent");
        assertTrue("Nested configuration element should be ignored",
                recorder.publicShouldIgnore(CoreConstants.CONFIGURATION_TAG));

        // --------------------------------------------------------------------
        // 3. The "include" tag is always ignored, irrespective of the element path.
        // --------------------------------------------------------------------
        assertTrue("Include tag must always be ignored (empty path)",
                recorder.publicShouldIgnore(CoreConstants.INCLUDE_TAG));
        // reset path to empty and test again
        elementPath = new ElementPath(); // fresh empty path
        elementPathField.set(recorder, elementPath);
        assertTrue("Include tag must always be ignored (empty path after reset)",
                recorder.publicShouldIgnore(CoreConstants.INCLUDE_TAG));

        // --------------------------------------------------------------------
        // 4. A regular, non‑ignored tag (e.g., "appender") should never be ignored.
        // --------------------------------------------------------------------
        assertFalse("Non‑ignored tag should return false",
                recorder.publicShouldIgnore("appender"));
    }
}
