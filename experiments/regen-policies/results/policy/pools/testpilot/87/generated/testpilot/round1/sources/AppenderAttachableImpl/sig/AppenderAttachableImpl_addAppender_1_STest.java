package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#addAppender(Appender)}.
 */
public class AppenderAttachableImpl_addAppender_1_STest {

    @Test
    public void testAddAppender() {
        // Arrange: create the attachable and a mock context/appender
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        Context mockContext = Mockito.mock(Context.class);
        attachable.setContext(mockContext);

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // Act: add the appender
        attachable.addAppender(mockAppender);

        // Assert: the internal list now contains the appender
        COWArrayList<Appender<Object>> list = (COWArrayList<Appender<Object>>) attachable.appenderList;
        assertNotNull("Appender list should have been initialised", list);
        assertTrue("Appender list should contain the added appender", list.contains(mockAppender));

        // Verify that the appender's context was set to the attachable's context
        Mockito.verify(mockAppender, Mockito.times(1)).setContext(mockContext);
    }
}
