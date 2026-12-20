package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;
import static org.junit.Assert.fail;

/**
 * Tests the {@code append(E)} method of {@link NPEAppender}.
 * The method is expected to always throw a {@link NullPointerException}.
 */
public class NPEAppender_append_1_SBTest {

    /**
     * Helper subclass that exposes the protected {@code append} method as a public method
     * so it can be invoked from the test.
     */
    private static class ExposedNPEAppender extends NPEAppender<Object> {
        void invokeAppend(Object event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() {
        ExposedNPEAppender appender = new ExposedNPEAppender();

        try {
            // The NPEAppender is designed to throw NullPointerException for any event.
            appender.invokeAppend(new Object());
            fail("Expected NullPointerException to be thrown by NPEAppender.append(E)");
        } catch (NullPointerException expected) {
            // success – the expected exception was thrown
        }
    }
}
