package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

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

        // Verify that exactly one appender is stored
        assertEquals("Appender list should contain exactly one element after first add",
                1, countAppenders(attachable));

        // Verify that the stored appender is the one we added
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        assertTrue("There should be at least one appender", it.hasNext());
        assertSame("The stored appender should be the one that was added",
                mockAppender, it.next());

        // 3. Adding the same appender again must not duplicate it
        attachable.addAppender(mockAppender);
        assertEquals("Appender list must not contain duplicates after adding the same appender again",
                1, countAppenders(attachable));
    }

    /**
     * Helper method to count the number of attached appenders.
     */
    private int countAppenders(AppenderAttachableImpl<?> attachable) {
        int count = 0;
        Iterator<Appender<?>> iterator = attachable.iteratorForAppenders();
        while (iterator.hasNext()) {
            iterator.next();
            count++;
        }
        return count;
    }
}
