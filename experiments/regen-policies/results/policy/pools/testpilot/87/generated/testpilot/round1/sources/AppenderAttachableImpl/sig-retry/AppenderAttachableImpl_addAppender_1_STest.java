package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#addAppender(Appender)}.
 */
public class AppenderAttachableImpl_addAppender_1_STest {

    @Test
    public void testAddAppender() {
        // Arrange: create the attachable and a mock appender
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // Act: add the appender
        attachable.addAppender(mockAppender);

        // Assert: the appender is now attached
        assertTrue("Appender should be attached after addAppender", attachable.isAttached(mockAppender));

        // Additionally, verify that the iterator returned by the attachable contains the appender
        boolean found = false;
        for (Appender<Object> a : attachable) {
            if (a == mockAppender) {
                found = true;
                break;
            }
        }
        assertTrue("Iterator should contain the added appender", found);
    }
}
