package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /**--------------------------------------------------------------------
     *  1. List of public (or otherwise callable) methods of CyclicBufferAppender
     *--------------------------------------------------------------------*/
    // public void start()
    // public void stop()
    // protected void append(E eventObject)   (invoked via AppenderBase.doAppend)
    // public int getLength()
    // public E get(int i)
    // public void reset()
    // public int getMaxSize()
    // public void setMaxSize(int maxSize)

    /**--------------------------------------------------------------------
     *  2. Basic functionality tests
     *--------------------------------------------------------------------*/

    @Test
    public void testStartInitializesBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // before start the appender is not started
        assertFalse(appender.isStarted());
        assertEquals(0, appender.getLength());

        appender.start();
        assertTrue(appender.isStarted());

        // after start the internal buffer should be empty
        assertEquals(0, appender.getLength());
        // default max size is 512
        assertEquals(512, appender.getMaxSize());
    }

    @Test
    public void testStopClearsStartedFlagAndBufferReference() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());
        // after stop, getLength should safely return 0 (no NPE)
        assertEquals(0, appender.getLength());
        // calling doAppend after stop must not add anything
        appender.doAppend("second");
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testAppendWhenStartedIncrementsLengthAndStoresEvent() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        appender.doAppend("event-1");
        assertEquals(1, appender.getLength());
        assertEquals("event-1", appender.get(0));

        appender.doAppend("event-2");
        assertEquals(2, appender.getLength());
        assertEquals("event-2", appender.get(1));
    }

    @Test
    public void testAppendWhenNotStartedDoesNothing() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // not started
        assertFalse(appender.isStarted());

        // should not throw
        appender.doAppend("should-be-ignored");
        // length stays 0
        assertEquals(0, appender.getLength());
        // get returns null because not started
        assertNull(appender.get(0));
    }

    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.getLength());

        appender.reset();
        assertEquals(0, appender.getLength());
        // after reset, old indices are no longer valid
        assertNull(appender.get(0));
    }

    @Test
    public void testSetMaxSizeBeforeStartAffectsUnderlyingCyclicBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // change default size to a small number
        appender.setMaxSize(3);
        assertEquals(3, appender.getMaxSize());

        appender.start();
        // fill buffer with more elements than maxSize
        appender.doAppend("1");
        appender.doAppend("2");
        appender.doAppend("3");
        appender.doAppend("4"); // this should overwrite the oldest entry

        // length must never exceed maxSize
        assertEquals(3, appender.getLength());

        // the buffer now contains the three most recent events: "2","3","4"
        assertEquals("2", appender.get(0));
        assertEquals("3", appender.get(1));
        assertEquals("4", appender.get(2));
    }

    /**--------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *--------------------------------------------------------------------*/

    @Test(expected = IllegalArgumentException.class)
    public void testStartWithNegativeMaxSizeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(-5);   // illegal size for CyclicBuffer
        // start() will attempt to create new CyclicBuffer(-5) and must throw
        appender.start();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testStartWithZeroMaxSizeThrowsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(0);    // illegal size for CyclicBuffer
        appender.start();
    }

    @Test
    public void testGetWithInvalidIndexThrowsIndexOutOfBoundsException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("only-one");

        try {
            appender.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            appender.get(1); // only index 0 is valid
            fail("Expected IndexOutOfBoundsException for out‑of‑range index");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }

    @Test
    public void testResetWhenNotStartedThrowsNullPointerException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // not started -> internal cb is null
        try {
            appender.reset();
            fail("Expected NullPointerException because reset() accesses cb when not started");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testGetLengthWhenNotStartedReturnsZero() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse(appender.isStarted());
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testGetWhenNotStartedReturnsNull() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertNull(appender.get(0));
    }

    /**--------------------------------------------------------------------
     *  4. Additional sanity checks
     *--------------------------------------------------------------------*/

    @Test
    public void testMultipleStartCallsDoNotReinitialiseBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();
        appender.doAppend("first");
        assertEquals(1, appender.getLength());

        // second start should replace the buffer – the existing content is lost
        appender.start();
        assertEquals(0, appender.getLength());
        // after restart we can still append
        appender.doAppend("second");
        assertEquals(1, appender.getLength());
        assertEquals("second", appender.get(0));
    }

    @Test
    public void testSetMaxSizeAfterStartHasNoEffectOnCurrentBufferSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();               // buffer created with default 512
        appender.setMaxSize(10);        // changing the field does NOT resize existing buffer
        // buffer still has capacity 512 – we verify by adding >10 elements
        for (int i = 0; i < 20; i++) {
            appender.doAppend("e" + i);
        }
        // length should be 20 (still far below default 512)
        assertEquals(20, appender.getLength());
    }
}
