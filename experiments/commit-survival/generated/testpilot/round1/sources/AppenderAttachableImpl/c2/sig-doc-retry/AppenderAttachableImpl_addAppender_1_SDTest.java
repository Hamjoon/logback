package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_addAppender_1_SDTest {

    @Test
    public void testAddAppender() {
        // Create the object under test
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Mock an appender and give it a name (required by addAppender)
        @SuppressWarnings("unchecked")
        Appender<String> appender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(appender.getName()).thenReturn("myAppender");

        // First addition – should be stored
        attachable.addAppender(appender);
        assertSame("Appender should be retrievable after first add", appender,
                attachable.getAppender("myAppender"));

        // Verify that exactly one appender is present
        int countAfterFirstAdd = 0;
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            countAfterFirstAdd++;
        }
        assertEquals("Exactly one appender should be present after first add", 1, countAfterFirstAdd);

        // Second addition of the same instance – should be ignored
        attachable.addAppender(appender);
        int countAfterSecondAdd = 0;
        for (Iterator<Appender<String>> it = attachable.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            countAfterSecondAdd++;
        }
        assertEquals("Duplicate appender must not be added", 1, countAfterSecondAdd);
    }
}
