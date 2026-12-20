package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#detachAppender(Appender)}.
 */
public class AppenderAttachableImpl_detachAppender_7_SBDTest {

    @Test
    public void testDetachAppender() {
        // Create an attachable for a concrete event type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // 1. Detach null -> should return false
        // Cast null to the specific Appender type to avoid ambiguity with the overload that takes a String name.
        assertFalse("Detaching a null appender must return false",
                attachable.detachAppender((Appender<String>) null));

        // 2. Detach an appender that has never been attached -> should return false
        assertFalse("Detaching a non‑attached appender must return false",
                attachable.detachAppender(appender2));

        // 3. Attach appender1, then detach it -> should return true and actually remove it
        attachable.addAppender(appender1);
        assertTrue("Appender should be attached after addAppender",
                attachable.isAttached(appender1));

        boolean detachResult = attachable.detachAppender(appender1);
        assertTrue("Detaching an attached appender must return true", detachResult);
        assertFalse("Appender must no longer be attached after successful detach",
                attachable.isAttached(appender1));

        // 4. Re‑detach the same appender (now already removed) -> should return false
        assertFalse("Detaching an already removed appender must return false",
                attachable.detachAppender(appender1));
    }
}
