package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_getAppender_4_SBDTest {

    @Test
    public void testGetAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders with different names
        @SuppressWarnings("unchecked")
        Appender<Object> appenderA = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appenderA.getName()).thenReturn("alpha");

        @SuppressWarnings("unchecked")
        Appender<Object> appenderB = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appenderB.getName()).thenReturn("beta");

        // Attach the mock appenders
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        // 1. Retrieve an existing appender by its exact name
        assertSame("Should return the appender whose name matches 'alpha'",
                appenderA, attachable.getAppender("alpha"));

        // 2. Retrieve the second existing appender
        assertSame("Should return the appender whose name matches 'beta'",
                appenderB, attachable.getAppender("beta"));

        // 3. Request a name that is not present – expect null
        assertNull("Non‑existent name must yield null", attachable.getAppender("gamma"));

        // 4. Pass a null name – also expect null
        assertNull("Null name must yield null", attachable.getAppender(null));
    }
}
