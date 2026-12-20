package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_detachAppender_7_SBTest {

    @Test
    public void testDetachAppender() {
        // Create the attachable implementation for a generic type (Object)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. Detach null -> should return false
        // Cast null to the Appender type to avoid ambiguity with the String overload
        assertFalse("Detaching a null appender must return false",
                attachable.detachAppender((Appender<Object>) null));

        // 2. Detach an appender that was never added -> should return false
        @SuppressWarnings("unchecked")
        Appender<Object> neverAdded = Mockito.mock(Appender.class);
        assertFalse("Detaching a non‑attached appender must return false",
                attachable.detachAppender(neverAdded));

        // 3. Add an appender, then detach it -> should return true and actually remove it
        @SuppressWarnings("unchecked")
        Appender<Object> appender = Mockito.mock(Appender.class);
        attachable.addAppender(appender);
        assertTrue("Appender should be attached after addAppender", attachable.isAttached(appender));

        boolean detachResult = attachable.detachAppender(appender);
        assertTrue("Detaching an attached appender must return true", detachResult);
        assertFalse("Appender must no longer be attached after successful detach",
                attachable.isAttached(appender));
    }
}
