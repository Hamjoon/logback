package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#addAppender(Appender)}.
 */
public class AppenderAttachableImpl_addAppender_1_SBDTest {

    @Test
    public void testAddAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. Adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException e) {
            // expected – nothing to do
        }

        // 2. Adding a valid appender should store it
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        attachable.addAppender(mockAppender);
        assertEquals("Appender list should contain exactly one element after first add",
                1, attachable.appenderList.size());
        assertSame("The stored appender should be the one that was added",
                mockAppender, attachable.appenderList.get(0));

        // 3. Adding the same appender again must not duplicate it
        attachable.addAppender(mockAppender);
        assertEquals("Appender list must not contain duplicates after adding the same appender again",
                1, attachable.appenderList.size());
    }
}
