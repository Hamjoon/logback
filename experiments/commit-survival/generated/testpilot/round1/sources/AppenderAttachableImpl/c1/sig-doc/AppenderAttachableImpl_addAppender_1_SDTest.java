package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_addAppender_1_SDTest {

    @Test
    public void testAddAppender() {
        // Arrange: create the attachable and a mock appender
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Act: add the appender once
        attachable.addAppender(mockAppender);

        // Assert: the appender list should contain exactly one element, which is the mock
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        assertTrue("Appender list should not be empty after first add", it.hasNext());
        Appender<Object> first = it.next();
        assertSame("The stored appender should be the same instance that was added", mockAppender, first);
        assertFalse("There should be only one appender after first add", it.hasNext());

        // Act: add the same appender again
        attachable.addAppender(mockAppender);

        // Assert: the size must still be one (no duplicate added)
        int count = 0;
        Iterator<Appender<Object>> it2 = attachable.iteratorForAppenders();
        while (it2.hasNext()) {
            it2.next();
            count++;
        }
        assertEquals("Adding the same appender twice should not increase the list size", 1, count);
    }
}
