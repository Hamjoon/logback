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

        // 1. Null argument should return false
        assertFalse("isAttached(null) must return false", attachable.isAttached(null));

        // 2. An appender that has not been attached should return false
        @SuppressWarnings("unchecked")
        Appender<String> appender = (Appender<String>) Mockito.mock(Appender.class);
        assertFalse("Appender not yet attached should return false", attachable.isAttached(appender));

        // 3. After attaching, isAttached should return true
        attachable.addAppender(appender);
        assertTrue("Appender that has been attached should return true", attachable.isAttached(appender));

        // 4. A different appender (even if of the same type) should still return false
        @SuppressWarnings("unchecked")
        Appender<String> otherAppender = (Appender<String>) Mockito.mock(Appender.class);
        assertFalse("Different appender should not be reported as attached", attachable.isAttached(otherAppender));
    }
}
