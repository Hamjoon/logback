package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /*** 1. Verify that start() creates the internal CyclicBuffer and marks the appender as started ***/
    @Test
    public void testStartCreatesBufferAndIsStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse("Appender should not be started before start()", appender.isStarted());

        appender.start();

        assertTrue("Appender should be started after start()", appender.isStarted());
        // after start the buffer exists, length should be zero
        assertEquals("Length should be zero immediately after start", 0, appender.getLength());
    }

    /*** 2. Append before the appender is started must be ignored ***/
    @Test
    public void testAppendBeforeStartIsIgnored() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // doAppend ultimately calls the protected append(E) method
        appender.doAppend("event-before-start");

        // start the appender *after* the attempted append
        appender.start();

        // buffer should be empty because the earlier event was ignored
        assertEquals("Length must be zero because the earlier append was ignored", 0, appender.getLength());
        assertNull("get(0) must return null when buffer is empty", appender.get(0));
    }

    /*** 3. Normal append flow after start – event should be stored and retrievable ***/
    @Test
    public void testAppendAddsEventAndRetrievable() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        String event = "first-event";
        appender.doAppend(event);

        assertEquals("Length must be one after a single append", 1, appender.getLength());
        assertEquals("Stored event must be equal to the appended one", event, appender.get(0));
    }

    /*** 4. getLength() and get(int) when the appender is not started ***/
    @Test
    public void testAccessorsBeforeStart() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();

        assertEquals("Length must be zero before start", 0, appender.getLength());
        assertNull("get(i) must return null before start", appender.get(5));
    }

    /*** 5. reset() should clear the buffer ***/
    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("event1");
        appender.doAppend("event2");
        assertEquals("Length should be 2 before reset", 2, appender.getLength());

        appender.reset();

        assertEquals("Length must be zero after reset", 0, appender.getLength());
        assertNull("get(0) must return null after reset", appender.get(0));
    }

    /*** 6. Changing maxSize before start influences the internal CyclicBuffer size ***/
    @Test
    public void testSetMaxSizeAffectsInternalBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(2);          // user‑specified size
        assertEquals("Getter must reflect the value set before start", 2, appender.getMaxSize());

        appender.start();

        // add three events – the buffer can hold only two, so the oldest should be discarded
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        assertEquals("Length must never exceed the configured maxSize", 2, appender.getLength());

        // The buffer should contain the two most recent events ("second" and "third")
        // Exact order of get(i) is defined by CyclicBuffer – we only assert that both are present
        assertThat(appender.get(0), anyOf(is("second"), is("third")));
        assertThat(appender.get(1), anyOf(is("second"), is("third")));
        assertNotEquals("The two stored events must be different", appender.get(0), appender.get(1));
    }

    /*** 7. Setting a negative maxSize should cause CyclicBuffer constructor to throw IllegalArgumentException ***/
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeMaxSizeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(-5);   // illegal value
        appender.start();          // should propagate IllegalArgumentException from CyclicBuffer
    }

    /*** 8. stop() must clear the buffer reference and report not started ***/
    @Test
    public void testStopBehaviour() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("event-before-stop");
        assertEquals(1, appender.getLength());

        appender.stop();

        assertFalse("Appender must report not started after stop()", appender.isStarted());
        assertEquals("Length must be zero after stop()", 0, appender.getLength());
        assertNull("get(0) must return null after stop()", appender.get(0));

        // further appends after stop must be ignored
        appender.doAppend("event-after-stop");
        assertEquals("Length must stay zero after append post‑stop", 0, appender.getLength());
    }

    /*** 9. getMaxSize() simply returns the current maxSize field ***/
    @Test
    public void testGetMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // default value
        assertEquals("Default maxSize should be 512", 512, appender.getMaxSize());

        appender.setMaxSize(256);
        assertEquals("Getter must reflect the updated value", 256, appender.getMaxSize());
    }
}
