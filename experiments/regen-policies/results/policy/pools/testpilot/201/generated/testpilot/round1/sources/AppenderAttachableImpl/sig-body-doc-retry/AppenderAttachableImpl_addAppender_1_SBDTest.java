package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Fixed test for {@link AppenderAttachableImpl#addAppender(Appender)}.
 * The original test accessed the private {@code appenderList} field directly,
 * which is not allowed. This version uses the public API (iteratorForAppenders)
 * to verify the internal state.
 */
public class AppenderAttachableImpl_addAppender_1_SBDTest {

    /** Helper that counts the number of attached appenders. */
    private int countAppenders(AppenderAttachableImpl<Object> attachable) {
        int count = 0;
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }

    /** Helper that checks whether a given appender is attached. */
    private boolean containsAppender(AppenderAttachableImpl<Object> attachable,
                                    Appender<Object> appender) {
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            if (it.next() == appender) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void testAddAppender() {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Initially the internal list must be empty
        assertEquals("Appender list should be empty initially", 0, countAppenders(attachable));

        // Create a mock appender
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // Add the mock appender for the first time
        attachable.addAppender(mockAppender);
        assertEquals("Appender list should contain one element after first add", 1, countAppenders(attachable));
        assertTrue("Appender list must contain the added appender", containsAppender(attachable, mockAppender));

        // Add the same appender again – the list size must stay unchanged
        attachable.addAppender(mockAppender);
        assertEquals("Appender list must not grow when the same appender is added again", 1, countAppenders(attachable));

        // Adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
