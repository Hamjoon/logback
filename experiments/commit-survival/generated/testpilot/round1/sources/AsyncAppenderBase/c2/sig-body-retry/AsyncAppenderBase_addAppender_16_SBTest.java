package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Iterator;

/**
 * Tests the behaviour of {@link AsyncAppenderBase#addAppender(Appender)}.
 * The first appender should be attached, subsequent attempts must be ignored.
 */
public class AsyncAppenderBase_addAppender_16_SBTest {

    @Test
    public void testAddAppender() throws Exception {
        // -----------------------------------------------------------------
        // Create a concrete instance of AsyncAppenderBase (it is abstract)
        // -----------------------------------------------------------------
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op – we only need the base functionality for the test
            }
        };

        // -----------------------------------------------------------------
        // Prepare two mock appenders
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<String> firstAppender = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> secondAppender = (Appender<String>) Mockito.mock(Appender.class);

        Mockito.when(firstAppender.getName()).thenReturn("first");
        Mockito.when(secondAppender.getName()).thenReturn("second");

        // -----------------------------------------------------------------
        // Add the first appender – it must be attached
        // -----------------------------------------------------------------
        asyncAppender.addAppender(firstAppender);

        // Verify internal state after first addition
        Field countField = AsyncAppenderBase.class.getDeclaredField("appenderCount");
        countField.setAccessible(true);
        int countAfterFirst = (int) countField.get(asyncAppender);
        assertEquals("appenderCount should be 1 after first add", 1, countAfterFirst);

        Field aaiField = AsyncAppenderBase.class.getDeclaredField("aai");
        aaiField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<String> aai = (AppenderAttachableImpl<String>) aaiField.get(asyncAppender);

        // count attached appenders via iterator (AppenderAttachableImpl has no getAppenderCount())
        int attachedCount = 0;
        for (Iterator<Appender<String>> it = aai.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            attachedCount++;
        }
        assertEquals("Exactly one appender should be attached", 1, attachedCount);
        assertNotNull("First appender must be retrievable by name", aai.getAppender("first"));
        assertNull("Second appender must not be present yet", aai.getAppender("second"));

        // -----------------------------------------------------------------
        // Add a second appender – it must be ignored
        // -----------------------------------------------------------------
        asyncAppender.addAppender(secondAppender);

        // Verify that the internal state has not changed
        int countAfterSecond = (int) countField.get(asyncAppender);
        assertEquals("appenderCount must remain 1 after second add", 1, countAfterSecond);

        // re‑count attached appenders (the same aai instance is still used)
        attachedCount = 0;
        for (Iterator<Appender<String>> it = aai.iteratorForAppenders(); it.hasNext(); ) {
            it.next();
            attachedCount++;
        }
        assertEquals("Appender count must still be 1 after second add", 1, attachedCount);
        assertNotNull("First appender must still be present", aai.getAppender("first"));
        assertNull("Second appender must still be absent", aai.getAppender("second"));
    }
}
