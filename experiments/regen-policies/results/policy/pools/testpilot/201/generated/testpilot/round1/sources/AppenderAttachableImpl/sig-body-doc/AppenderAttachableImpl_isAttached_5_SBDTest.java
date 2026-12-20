package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_isAttached_5_SBDTest {

    @Test
    public void testIsAttached() {
        // Create the object under test
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock two distinct appenders
        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);

        // Initially, nothing is attached
        assertFalse("Null appender should not be considered attached", attachable.isAttached(null));
        assertFalse("Unattached appender should return false", attachable.isAttached(appenderA));

        // Attach appenderA and verify
        attachable.addAppender(appenderA);
        assertTrue("AppenderA was added, should be attached", attachable.isAttached(appenderA));
        assertFalse("AppenderB was never added, should not be attached", attachable.isAttached(appenderB));

        // Detach appenderA and verify again
        attachable.detachAppender(appenderA);
        assertFalse("AppenderA was detached, should no longer be attached", attachable.isAttached(appenderA));
    }
}
