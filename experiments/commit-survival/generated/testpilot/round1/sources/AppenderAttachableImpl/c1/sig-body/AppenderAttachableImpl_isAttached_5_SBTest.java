package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_isAttached_5_SBTest {

    @Test
    public void testIsAttached() {
        // Create the object under test
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);

        // 1. Null argument must return false
        assertFalse("null appender should not be considered attached", attachable.isAttached(null));

        // 2. An appender that has not been added must return false
        assertFalse("unadded appender should not be considered attached", attachable.isAttached(appenderA));

        // 3. After adding an appender, isAttached must return true for that instance
        attachable.addAppender(appenderA);
        assertTrue("added appender should be considered attached", attachable.isAttached(appenderA));

        // 4. A different appender (even if of the same type) must still return false
        assertFalse("different appender should not be considered attached", attachable.isAttached(appenderB));
    }
}
