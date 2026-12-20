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
        // Create the attachable implementation for a concrete type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock an appender and give it a name (required by addAppender)
        @SuppressWarnings("unchecked")
        Appender<String> appender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(appender.getName()).thenReturn("testAppender");

        // Attach the mock appender
        attachable.addAppender(appender);

        // 1. Detach the attached appender – should succeed and return true
        boolean firstDetachResult = attachable.detachAppender(appender);
        assertTrue("Detaching an attached appender should return true", firstDetachResult);

        // 2. Trying to detach the same appender again – should fail and return false
        boolean secondDetachResult = attachable.detachAppender(appender);
        assertFalse("Detaching an appender that is no longer attached should return false", secondDetachResult);

        // 3. Detaching a null appender – should also return false
        // Cast null to the specific Appender type to avoid the overload ambiguity
        boolean nullDetachResult = attachable.detachAppender((Appender<String>) null);
        assertFalse("Detaching a null appender should return false", nullDetachResult);
    }
}
