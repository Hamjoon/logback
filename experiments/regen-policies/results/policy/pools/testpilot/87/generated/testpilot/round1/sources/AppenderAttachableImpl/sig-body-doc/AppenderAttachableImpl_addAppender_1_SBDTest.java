package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_addAppender_1_SBDTest {

    @Test
    public void testAddAppender() {
        // create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<Object>();

        // initially the internal list must be empty
        assertEquals("Appender list should be empty initially", 0, attachable.appenderList.size());

        // create a mock appender
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // add the appender – list size becomes 1
        attachable.addAppender(mockAppender);
        assertEquals("Appender list should contain one element after first add", 1, attachable.appenderList.size());

        // add the same appender again – list size must stay 1 (no duplicates)
        attachable.addAppender(mockAppender);
        assertEquals("Appender list must not contain duplicates", 1, attachable.appenderList.size());

        // adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
