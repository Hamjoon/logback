package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_SBDTest {

    /**
     * A minimal concrete subclass of {@link SMTPAppenderBase} that allows us to
     * manipulate the protected {@code toPatternLayoutList} field.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        TestSMTPAppender() {
            // Ensure the list is initialised (the super‑class does this,
            // but we keep the constructor explicit for clarity).
            this.toPatternLayoutList = new ArrayList<>();
        }

        /** Helper to add a layout to the internal list. */
        void addToList(PatternLayoutBase<Object> layout) {
            this.toPatternLayoutList.add(layout);
        }

        // -----------------------------------------------------------------
        // Abstract members from SMTPAppenderBase that are not needed for this
        // test are given empty implementations.
        // -----------------------------------------------------------------
        @Override
        protected void sendBuffer(ch.qos.logback.core.CyclicBuffer<Object> cb) {
            // no‑op for testing
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testGetToList() {
        // Create the test appender
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. The list should be non‑null and initially empty
        List<PatternLayoutBase<Object>> initialList = appender.getToList();
        assertNotNull("Initial toList should not be null", initialList);
        assertTrue("Initial toList should be empty", initialList.isEmpty());

        // 2. Add a mock PatternLayoutBase to the list via the helper method
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = Mockito.mock(PatternLayoutBase.class);
        appender.addToList(mockLayout);

        // 3. Retrieve the list again and verify it contains the added layout
        List<PatternLayoutBase<Object>> afterAdd = appender.getToList();
        assertSame("Returned list instance should be the same as the internal list", 
                   initialList, afterAdd);
        assertEquals("List size should be 1 after adding a layout", 1, afterAdd.size());
        assertSame("The layout in the list should be the one we added", mockLayout, afterAdd.get(0));
    }
}
