package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;

/**
 * Tests the protected {@code append(E)} method of {@link NPEAppender}.
 * The implementation deliberately throws a {@link NullPointerException},
 * so the test verifies that this exception is indeed thrown.
 */
public class NPEAppender_append_1_STest {

    @Test(expected = NullPointerException.class)
    public void testAppend() {
        // NPEAppender is generic; the concrete type does not matter for this test.
        NPEAppender<Object> appender = new NPEAppender<>();
        // The protected method can be called directly because this test resides in the same package.
        // The implementation is expected to throw NullPointerException regardless of the argument.
        appender.append(null);
    }
}
