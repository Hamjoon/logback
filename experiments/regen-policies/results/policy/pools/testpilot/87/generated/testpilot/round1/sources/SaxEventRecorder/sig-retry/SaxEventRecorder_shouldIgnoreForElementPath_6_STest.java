package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_6_STest {

    /**
     * A thin concrete subclass that simply exposes the protected
     * {@code shouldIgnoreForElementPath} method for testing.
     */
    private static class TestRecorder extends SaxEventRecorder {
        public TestRecorder(Context context) {
            super(context);
        }

        public boolean callShouldIgnoreForElementPath(String tagName) {
            return shouldIgnoreForElementPath(tagName);
        }
    }

    @Test
    public void testShouldIgnoreForElementPath() throws Exception {
        // --------------------------------------------------------------------
        // 1. Default state – the internal ignoreElementPath field is null.
        //    In this case the method must return false for any tag name.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        TestRecorder recorder = new TestRecorder(mockContext);
        // SaxEventRecorder extends ContextAwareBase, so we can set the context again if we wish.
        recorder.setContext(mockContext);

        assertFalse("When ignoreElementPath is not set, the method should return false",
                recorder.callShouldIgnoreForElementPath("anyTag"));

        // --------------------------------------------------------------------
        // 2. Inject a value into the private 'ignoreElementPath' field.
        //    The method should return true when the supplied tag name matches
        //    the configured ignore element path, and false otherwise.
        // --------------------------------------------------------------------
        Field ignoreField = SaxEventRecorder.class.getDeclaredField("ignoreElementPath");
        ignoreField.setAccessible(true);
        ignoreField.set(recorder, "ignoreMe");

        // Matching tag – should be ignored (true)
        assertTrue("Tag name that matches ignoreElementPath must be ignored",
                recorder.callShouldIgnoreForElementPath("ignoreMe"));

        // Non‑matching tag – must not be ignored (false)
        assertFalse("Tag name that does not match ignoreElementPath must not be ignored",
                recorder.callShouldIgnoreForElementPath("differentTag"));
    }
}
