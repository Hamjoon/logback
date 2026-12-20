package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBufferAppenderTest {

    /*** Helper method to create a started appender with given maxSize ***/
    private CyclicBufferAppender<String> createStartedAppender(int maxSize) {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(maxSize);
        appender.start();               // creates the internal CyclicBuffer
        return appender;
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for start() and stop()                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartCreatesBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse(appender.isStarted());
        appender.start();
        assertTrue(appender.isStarted());
        // after start length should be zero (buffer is empty)
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testStopClearsBufferReference() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());

        // after stop, length must be reported as 0 and get returns null
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for append() via doAppend() (the public entry point)            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAppendWhenStartedAddsEvent() {
        CyclicBufferAppender<String> appender = createStartedAppender(10);
        appender.doAppend("event1");
        assertEquals(1, appender.getLength());
        assertEquals("event1", appender.get(0));
    }

    @Test
    public void testAppendWhenNotStartedIsIgnored() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // deliberately NOT calling start()
        appender.doAppend("ignored");
        // length should stay 0 and get should return null
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getLength()                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetLengthReflectsNumberOfStoredEvents() {
        CyclicBufferAppender<String> appender = createStartedAppender(5);
        appender.doAppend("a");
        appender.doAppend("b");
        appender.doAppend("c");
        assertEquals(3, appender.getLength());
    }

    @Test
    public void testGetLengthWhenNotStartedReturnsZero() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertEquals(0, appender.getLength());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for get(int)                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetReturnsCorrectElement() {
        CyclicBufferAppender<String> appender = createStartedAppender(4);
        appender.doAppend("x");
        appender.doAppend("y");
        assertEquals("x", appender.get(0));
        assertEquals("y", appender.get(1));
    }

    @Test
    public void testGetWhenNotStartedReturnsNull() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertNull(appender.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithInvalidIndexThrowsException() {
        CyclicBufferAppender<String> appender = createStartedAppender(3);
        appender.doAppend("onlyOne");
        // valid indexes are 0; request 1 should throw
        appender.get(1);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for reset()                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testResetClearsAllStoredEvents() {
        CyclicBufferAppender<String> appender = createStartedAppender(5);
        appender.doAppend("first");
        appender.doAppend("second");
        assertEquals(2, appender.getLength());

        appender.reset();   // clears the internal CyclicBuffer
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testResetAfterStopThrowsNPE() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("tmp");
        appender.stop();    // clears internal buffer reference
        // reset now dereferences a null cb -> NPE
        appender.reset();
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getMaxSize() and setMaxSize()                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetAndSetMaxSizeAffectBufferCapacity() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // default maxSize is 512
        assertEquals(512, appender.getMaxSize());

        // change before start
        appender.setMaxSize(3);
        assertEquals(3, appender.getMaxSize());

        appender.start();   // buffer created with size 3
        // Fill more than capacity to trigger wrap‑around
        appender.doAppend("e1");
        appender.doAppend("e2");
        appender.doAppend("e3");
        appender.doAppend("e4");
        appender.doAppend("e5");

        // length must be equal to the configured maxSize
        assertEquals(3, appender.getLength());

        // The three most recent events should be present (order inside CyclicBuffer
        // is implementation‑defined; we only check that they are the expected ones)
        assertEquals("e3", appender.get(0));
        assertEquals("e4", appender.get(1));
        assertEquals("e5", appender.get(2));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testStartWithInvalidMaxSizeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(0);   // CyclicBuffer constructor will reject non‑positive size
        appender.start();         // should throw IllegalArgumentException
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity test – ensure that stop() after many appends      */
    /*  does not leave residual state.                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStopAfterMultipleAppendsResetsState() {
        CyclicBufferAppender<String> appender = createStartedAppender(4);
        appender.doAppend("a");
        appender.doAppend("b");
        appender.doAppend("c");
        assertEquals(3, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));

        // Restarting should give a fresh buffer
        appender.start();
        assertTrue(appender.isStarted());
        assertEquals(0, appender.getLength());
        appender.doAppend("new");
        assertEquals(1, appender.getLength());
        assertEquals("new", appender.get(0));
    }
}
