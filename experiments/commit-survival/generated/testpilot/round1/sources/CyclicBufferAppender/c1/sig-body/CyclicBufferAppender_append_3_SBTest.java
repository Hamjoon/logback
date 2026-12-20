package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CyclicBufferAppender_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // -------------------------------------------------
        // 1. Verify that append does nothing when the appender is NOT started
        // -------------------------------------------------
        CyclicBufferAppender<String> notStarted = new CyclicBufferAppender<>();
        notStarted.setMaxSize(3);               // configure buffer size
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);

        // before start the internal buffer must be null
        assertNull("cb should be null before start()", cbField.get(notStarted));

        // invoke protected append via reflection (or directly, because we are in the same package)
        notStarted.append("event-not-started");

        // after calling append while not started, cb must still be null
        assertNull("cb must remain null when appender is not started", cbField.get(notStarted));

        // -------------------------------------------------
        // 2. Verify normal behaviour when the appender IS started
        // -------------------------------------------------
        CyclicBufferAppender<String> started = new CyclicBufferAppender<>();
        started.setMaxSize(3);
        started.start();                        // this creates the internal CyclicBuffer

        // retrieve the internal buffer
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> cb = (CyclicBuffer<String>) cbField.get(started);
        assertNotNull("cb should be instantiated after start()", cb);
        assertEquals("buffer should be empty initially", 0, cb.length());

        // first append
        started.append("first");
        assertEquals("buffer length after one append", 1, cb.length());
        assertEquals("first element should be 'first'", "first", cb.get(0));

        // fill up to maxSize
        started.append("second");
        started.append("third");
        assertEquals("buffer length after reaching maxSize", 3, cb.length());
        assertEquals("second element should be 'second'", "second", cb.get(1));
        assertEquals("third element should be 'third'", "third", cb.get(2));

        // append one more element to trigger cyclic overwrite
        started.append("fourth");
        assertEquals("buffer length must stay at maxSize after overflow", 3, cb.length());
        // The oldest entry ("first") should have been overwritten
        assertEquals("oldest entry should now be 'second'", "second", cb.get(0));
        assertEquals("next entry should be 'third'", "third", cb.get(1));
        assertEquals("newest entry should be 'fourth'", "fourth", cb.get(2));
    }
}
