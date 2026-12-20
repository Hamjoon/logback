package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class DelayingListAppender_append_2_SBTest {

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal execution – delay should be applied and element stored.
        // -----------------------------------------------------------------
        DelayingListAppender<String> appender = new DelayingListAppender<>();
        // configure a visible delay (100 ms) – the API expects an int
        appender.setDelay(100);
        // ListAppender needs to be started before use
        appender.start();

        // obtain the internal list via reflection (DelayingListAppender does not expose it)
        List<String> list = getInternalList(appender);
        assertNotNull("Could not obtain internal list", list);
        assertTrue("List should be empty before first append", list.isEmpty());

        long startNs = System.nanoTime();
        appender.append("first");
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // the elapsed time must be at least the configured delay (allow 10 ms tolerance)
        assertTrue("Delay was not applied (elapsed " + elapsedMs + " ms)", elapsedMs >= 90L);

        // the element must be present in the internal list
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));

        // -----------------------------------------------------------------
        // 2. Interrupted execution – flag should be set, delay skipped.
        // -----------------------------------------------------------------
        // interrupt the current thread before calling append
        Thread.currentThread().interrupt();

        long startNsInterrupted = System.nanoTime();
        appender.append("second");
        long elapsedInterruptedMs = (System.nanoTime() - startNsInterrupted) / 1_000_000L;

        // clear the interrupt status for the rest of the test
        Thread.interrupted();

        // the delay should have been bypassed (allow a small overhead)
        assertTrue("Sleep was not bypassed on interruption (elapsed " + elapsedInterruptedMs + " ms)",
                elapsedInterruptedMs < 30L);

        // verify that the internal 'interrupted' flag was set to true
        Field interruptedField = DelayingListAppender.class.getDeclaredField("interrupted");
        interruptedField.setAccessible(true);
        boolean interruptedFlag = (Boolean) interruptedField.get(appender);
        assertTrue("Appender did not record the interruption", interruptedFlag);

        // the second element must also be stored
        assertEquals(2, list.size());
        assertEquals("second", list.get(1));
    }

    /**
     * Retrieves the internal {@code List<E>} used by {@link DelayingListAppender}
     * via reflection. The field is named {@code list} in the superclass
     * {@link ListAppender}, but we walk the class hierarchy to be safe.
     */
    @SuppressWarnings("unchecked")
    private static <E> List<E> getInternalList(DelayingListAppender<E> appender) throws Exception {
        Class<?> cls = appender.getClass();
        while (cls != null) {
            try {
                Field listField = cls.getDeclaredField("list");
                listField.setAccessible(true);
                return (List<E>) listField.get(appender);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field 'list' not found in DelayingListAppender hierarchy");
    }
}
