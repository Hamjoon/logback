package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBDTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (like the setter) are executed while abstract methods are left unimplemented.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default value (should be 0 as per Logback source).
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        assertEquals("Default timeout should be 0", 0, timeoutField.getInt(appender));

        // Set a new timeout value.
        int newTimeout = 7_500; // milliseconds
        appender.setAcceptConnectionTimeout(newTimeout);

        // Verify that the internal field was updated.
        int actualTimeout = timeoutField.getInt(appender);
        assertEquals("Timeout should be updated to the value passed to the setter", newTimeout, actualTimeout);
    }
}
