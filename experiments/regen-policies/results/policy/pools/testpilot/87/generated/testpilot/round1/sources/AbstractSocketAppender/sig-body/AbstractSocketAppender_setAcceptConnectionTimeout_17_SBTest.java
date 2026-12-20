package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a real‑method mock of the abstract class. Only the concrete
        // method setAcceptConnectionTimeout(int) will be exercised.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Verify the default value (the field is defined in the class, its default is 0)
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        assertEquals("Default timeout should be 0", 0, timeoutField.getInt(appender));

        // Set a new timeout value
        int newTimeout = 1234;
        appender.setAcceptConnectionTimeout(newTimeout);

        // Verify that the internal field was updated
        int actualTimeout = timeoutField.getInt(appender);
        assertEquals("Timeout should be updated by setAcceptConnectionTimeout", newTimeout, actualTimeout);
    }
}
