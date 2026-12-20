package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AppenderAttachableImpl_addAppender_1_SBDTest {

    @Test
    public void testAddAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Initially the internal list must be empty
        assertEquals("Appender list should be empty initially", 0, attachable.appenderList.size());

        // Create a mock appender
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // Add the mock appender for the first time
        attachable.addAppender(mockAppender);
        assertEquals("Appender list should contain one element after first add", 1, attachable.appenderList.size());
        assertTrue("Appender list must contain the added appender", attachable.appenderList.contains(mockAppender));

        // Add the same appender again – the list size must stay unchanged
        attachable.addAppender(mockAppender);
        assertEquals("Appender list must not grow when the same appender is added again", 1, attachable.appenderList.size());

        // Adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
