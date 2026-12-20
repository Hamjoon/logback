package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_isAttached_5_SBTest {

    @Test
    public void testIsAttached() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. Null argument must return false
        assertFalse("isAttached(null) should be false", attachable.isAttached(null));

        // 2. An appender that has never been added must return false
        @SuppressWarnings("unchecked")
        Appender<Object> notAddedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        assertFalse("isAttached(non‑added appender) should be false", attachable.isAttached(notAddedAppender));

        // 3. After adding an appender, isAttached must return true for that instance
        @SuppressWarnings("unchecked")
        Appender<Object> addedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        attachable.addAppender(addedAppender);
        assertTrue("isAttached(added appender) should be true", attachable.isAttached(addedAppender));

        // 4. Adding a second, different appender does not affect the first one
        @SuppressWarnings("unchecked")
        Appender<Object> secondAppender = (Appender<Object>) Mockito.mock(Appender.class);
        attachable.addAppender(secondAppender);
        assertTrue("isAttached(first appender) should still be true after adding another", attachable.isAttached(addedAppender));
        assertTrue("isAttached(second appender) should be true after adding it", attachable.isAttached(secondAppender));
    }
}
