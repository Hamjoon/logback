package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import java.util.Iterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AppenderAttachableImpl#addAppender(Appender)}.
 */
public class AppenderAttachableImpl_addAppender_1_STest {

    @Test
    public void testAddAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Mock an Appender
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Invoke the method under test
        attachable.addAppender(mockAppender);

        // Verify that the appender was added – count the elements via the iterator
        int count = 0;
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            count++;
            it.next();
        }
        assertEquals("Appender count should be 1 after adding", 1, count);

        // Verify that we can retrieve the same appender by name
        assertSame("The stored appender should be the same instance that was added",
                mockAppender, attachable.getAppender("myAppender"));

        // Verify that the appender's start() method was called by addAppender
        Mockito.verify(mockAppender).start();
    }
}
