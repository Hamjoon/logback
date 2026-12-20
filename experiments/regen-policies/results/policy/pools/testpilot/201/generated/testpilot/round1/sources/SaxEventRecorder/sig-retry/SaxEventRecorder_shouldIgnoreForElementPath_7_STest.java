package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_7_STest {

    /**
     * A thin wrapper around {@link SaxEventRecorder} that makes the protected
     * {@code shouldIgnoreForElementPath(String)} method visible for testing.
     * <p>
     * The original {@code SaxEventRecorder} does not have a no‑arg constructor;
     * it requires a {@link ch.qos.logback.core.Context}.  This wrapper supplies
     * a simple {@link ContextBase} instance so the test can instantiate it
     * without pulling in the full Logback configuration machinery.
     */
    private static class TestRecorder extends SaxEventRecorder {
        public TestRecorder() {
            super(new ContextBase()); // satisfy the required constructor
        }

        public boolean callShouldIgnoreForElementPath(String tagName) {
            return super.shouldIgnoreForElementPath(tagName);
        }
    }

    @Test
    public void testShouldIgnoreForElementPath() {
        TestRecorder recorder = new TestRecorder();

        // According to Logback's implementation the root element "configuration"
        // is ignored during event recording.
        assertThat("Root element 'configuration' should be ignored",
                recorder.callShouldIgnoreForElementPath("configuration"), is(true));

        // A typical, non‑ignored element such as 'appender' must not be ignored.
        assertThat("Element 'appender' should NOT be ignored",
                recorder.callShouldIgnoreForElementPath("appender"), is(false));

        // The method should gracefully handle a null argument (treated as not ignored).
        assertThat("Null tag name should NOT be ignored",
                recorder.callShouldIgnoreForElementPath(null), is(false));

        // Verify that an element name that matches the constant for the
        // Joran configuration tag (if present) is also ignored.
        // CoreConstants defines CONFIGURATION_TAG = "configuration".
        // Adding an extra sanity check with a different, clearly non‑ignored tag.
        assertThat("Element 'logger' should NOT be ignored",
                recorder.callShouldIgnoreForElementPath("logger"), is(false));
    }
}
