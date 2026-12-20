package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_addAppender_1_SBDTest {

    @Test
    public void testAddAppender() {
        // Create the object under test
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Initially there should be no appenders attached
        assertFalse("Appender list should be empty initially", attachable.iteratorForAppenders().hasNext());

        // Create a mock appender
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Add the mock appender once
        attachable.addAppender(mockAppender);

        // Verify that the appender list now contains exactly the mock appender
        List<Appender<String>> list = new ArrayList<>();
        attachable.iteratorForAppenders().forEachRemaining(list::add);
        assertEquals("Appender list should contain exactly one element after first add", 1, list.size());
        assertSame("The stored appender should be the same instance that was added", mockAppender, list.get(0));

        // Add the same appender again – it must not be duplicated
        attachable.addAppender(mockAppender);
        list.clear();
        attachable.iteratorForAppenders().forEachRemaining(list::add);
        assertEquals("Appender list should still contain only one element after duplicate add", 1, list.size());

        // Adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
