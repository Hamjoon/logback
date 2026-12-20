package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;

public class NPEAppender_append_1_SBTest {

    @Test(expected = NullPointerException.class)
    public void testAppend() {
        NPEAppender appender = new NPEAppender();
        // The NPEAppender is designed to throw a NullPointerException
        // whenever its protected append method is invoked.
        appender.append(new Object());
    }
}
