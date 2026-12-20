package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    /** --------------------------------------------------------------------
     *  List of public methods (including inherited ones that are relevant)
     *  --------------------------------------------------------------------
     *
     *  public void start()
     *  public void stop()
     *  public int getLength()
     *  public E get(int i)
     *  public void reset()
     *  public int getMaxSize()
     *  public void setMaxSize(int maxSize)
     *
     *  (Inherited from AppenderBase<E> – not directly exercised here:
     *   public void doAppend(E eventObject), public boolean isStarted(), etc.)
     */

    /** ---------------------------------------------------------------
     *  Helper to create a fresh, started appender for String events.
     *  --------------------------------------------------------------- */
    private CyclicBufferAppender<String> createStartedAppender() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();               // creates the internal CyclicBuffer
        return appender;
    }

    /** ---------------------------------------------------------------
     *  Basic functionality tests
     *  --------------------------------------------------------------- */

    @Test
    public void testStartInitialisesCyclicBuffer() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertFalse(appender.isStarted());          // not started yet
        appender.start();
        assertTrue(appender.isStarted());
        // after start, length should be zero
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testStopClearsReferenceAndStops() {
        CyclicBufferAppender<String> appender = createStartedAppender();
        appender.stop();
        assertFalse(appender.isStarted());
        // after stop, getLength should return 0 (as per implementation)
        assertEquals(0, appender.getLength());
        // internal buffer is set to null – calling append must not throw NPE
        appender.append("test"); // should be a no‑op because not started
    }

    @Test
    public void testAppendAddsEventWhenStarted() {
        CyclicBufferAppender<String> appender = createStartedAppender();
        appender.append("first");
        appender.append("second");
        assertEquals(2, appender.getLength());
        assertEquals("first", appender.get(0));
        assertEquals("second", appender.get(1));
    }

    @Test
    public void testAppendIsNoOpWhenNotStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // not started on purpose
        appender.append("shouldBeIgnored");
        // length must be zero because buffer was never created
        assertEquals(0, appender.getLength());
        // get should return null for any index because not started
        assertNull(appender.get(0));
    }

    @Test
    public void testGetLengthReturnsZeroWhenNotStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testGetReturnsNullWhenNotStarted() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        assertNull(appender.get(0));
    }

    @Test
    public void testResetClearsBuffer() {
        CyclicBufferAppender<String> appender = createStartedAppender();
        appender.append("a");
        appender.append("b");
        assertEquals(2, appender.getLength());
        appender.reset();                 // clears the cyclic buffer
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test
    public void testGetMaxSizeAndSetMaxSize() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // default max size is 512 as per source
        assertEquals(512, appender.getMaxSize());

        appender.setMaxSize(10);
        assertEquals(10, appender.getMaxSize());

        // Changing maxSize after start does NOT affect the already created buffer.
        appender.start();
        // internal buffer was created with size 10
        for (int i = 0; i < 15; i++) {
            appender.append("msg-" + i);
        }
        // The buffer should never grow beyond the size it was created with (10)
        assertEquals(10, appender.getLength());

        // Setting a new maxSize before a fresh start should be honoured.
        appender.stop();
        appender.setMaxSize(3);
        appender.start();
        for (int i = 0; i < 5; i++) {
            appender.append("x" + i);
        }
        assertEquals(3, appender.getLength());
        // The retained elements should be the latest three
        assertEquals("x2", appender.get(0));
        assertEquals("x3", appender.get(1));
        assertEquals("x4", appender.get(2));
    }

    /** ---------------------------------------------------------------
     *  Edge‑case / exception handling tests
     *  --------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testStartThrowsWhenMaxSizeIsZero() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(0);   // illegal size for CyclicBuffer
        appender.start();        // should propagate IllegalArgumentException
    }

    @Test(expected = IllegalArgumentException.class)
    public void testStartThrowsWhenMaxSizeIsNegative() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(-5);
        appender.start();        // illegal size -> exception
    }

    @Test
    public void testGetWithInvalidIndexThrows() {
        CyclicBufferAppender<String> appender = createStartedAppender();
        appender.append("onlyOne");
        // Index 1 is out of bounds – CyclicBuffer#get throws IndexOutOfBoundsException
        try {
            appender.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            appender.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testAppendAfterStopIsNoOpAndDoesNotThrow() {
        CyclicBufferAppender<String> appender = createStartedAppender();
        appender.append("beforeStop");
        assertEquals(1, appender.getLength());

        appender.stop();
        // After stop, append must be a no‑op and must not throw NPE
        appender.append("afterStop");
        // length should remain zero because stop clears the internal buffer
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testMultipleStartStopCyclesReuseAppender() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(2);

        // first cycle
        appender.start();
        appender.append("a");
        appender.append("b");
        assertEquals(2, appender.getLength());
        appender.stop();

        // second cycle – buffer should be recreated fresh
        appender.start();
        assertEquals(0, appender.getLength());
        appender.append("c");
        assertEquals(1, appender.getLength());
        assertEquals("c", appender.get(0));
        appender.stop();
    }
}
