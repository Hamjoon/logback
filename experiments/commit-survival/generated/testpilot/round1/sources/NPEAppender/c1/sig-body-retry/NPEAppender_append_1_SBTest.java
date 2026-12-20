package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;

public class NPEAppender_append_1_SBTest {

    @Test(expected = NullPointerException.class)
    public void testAppend() {
        // Define a concrete subclass that exposes the protected append method via a public wrapper.
        class TestAppender extends NPEAppender<Object> {
            public void callAppend(Object event) {
                // The original implementation always throws NullPointerException.
                super.append(event);
            }
        }

        // Instantiate the subclass and invoke the wrapper; the test will pass if a
        // NullPointerException is thrown.
        TestAppender appender = new TestAppender();
        appender.callAppend(new Object());
    }
}
