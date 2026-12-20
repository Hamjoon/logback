package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_SBDTest {

    @Test
    public void testGetAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders with different names
        @SuppressWarnings("unchecked")
        Appender<Object> firstAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(firstAppender.getName()).thenReturn("first");

        @SuppressWarnings("unchecked")
        Appender<Object> secondAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(secondAppender.getName()).thenReturn("second");

        // Attach the mock appenders
        attachable.addAppender(firstAppender);
        attachable.addAppender(secondAppender);

        // Positive look‑ups – should return the exact appender instance
        assertSame("Should return the first appender for name 'first'",
                firstAppender, attachable.getAppender("first"));
        assertSame("Should return the second appender for name 'second'",
                secondAppender, attachable.getAppender("second"));

        // Negative look‑up – name not present
        assertNull("Should return null for an unknown name", attachable.getAppender("unknown"));

        // Null argument – contract specifies null result
        assertNull("Should return null when the name argument is null", attachable.getAppender(null));
    }
}
