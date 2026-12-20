package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferAppenderTest {

    private CyclicBufferAppender<String> appender;

    @Before
    public void setUp() {
        appender = new CyclicBufferAppender<>();
    }

    @Test
    public void testStartInitializesBufferAndLengthZero() {
        // before start the appender is not started
        assertFalse(appender.isStarted());
        assertEquals(0, appender.getLength());

        appender.start();
        assertTrue(appender.isStarted());

        // after start the internal buffer should be empty
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testAppendWhenStartedAddsElement() {
        appender.start();

        appender.doAppend("first");
        assertEquals(1, appender.getLength());
        assertEquals("first", appender.get(0));

        appender.doAppend("second");
        assertEquals(2, appender.getLength());
        assertEquals("second", appender.get(1));
    }

    @Test
    public void testAppendWhenNotStartedDoesNothing() {
        // appender has NOT been started
        appender.doAppend("ignored");
        // length must stay 0 and get must return null
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test
    public void testGetLengthWhenNotStartedReturnsZero() {
        assertEquals(0, appender.getLength());
    }

    @Test
    public void testGetWhenNotStartedReturnsNull() {
        assertNull(appender.get(0));
        assertNull(appender.get(5));
    }

    @Test
    public void testResetClearsBuffer() {
        appender.start();
        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.getLength());

        appender.reset();
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test
    public void testCyclicBehaviorRespectsMaxSize() {
        // set a small max size before start
        appender.setMaxSize(3);
        appender.start();

        // add more elements than the max size
        appender.doAppend("e1");
        appender.doAppend("e2");
        appender.doAppend("e3");
        appender.doAppend("e4");
        appender.doAppend("e5");

        // only the latest 3 should be kept
        assertEquals(3, appender.getLength());

        // The buffer should now contain e3, e4, e5 (oldest first)
        assertEquals("e3", appender.get(0));
        assertEquals("e4", appender.get(1));
        assertEquals("e5", appender.get(2));
    }

    @Test
    public void testStopClearsBufferAndChangesState() {
        appender.start();
        appender.doAppend("x");
        assertEquals(1, appender.getLength());

        appender.stop();
        assertFalse(appender.isStarted());

        // After stop the internal buffer reference is cleared,
        // so length and get must behave as if not started
        assertEquals(0, appender.getLength());
        assertNull(appender.get(0));
    }

    @Test
    public void testSetAndGetMaxSize() {
        // default max size
        assertEquals(512, appender.getMaxSize());

        appender.setMaxSize(256);
        assertEquals(256, appender.getMaxSize());

        // Changing maxSize after start does NOT affect the already created buffer
        appender.start();
        appender.doAppend("one");
        appender.doAppend("two");
        appender.doAppend("three");

        // buffer still respects the size that was in effect at start (256, which is larger than needed)
        assertEquals(3, appender.getLength());

        // Change maxSize again and restart to see the new size take effect
        appender.stop();
        appender.setMaxSize(2);
        appender.start();
        appender.doAppend("a");
        appender.doAppend("b");
        appender.doAppend("c");

        assertEquals(2, appender.getLength());
        // should contain the last two elements: b and c
        assertEquals("b", appender.get(0));
        assertEquals("c", appender.get(1));
    }

    // Helper assertion to make the test output clearer when the buffer is unexpectedly null
    private void assertFalse(boolean condition) {
        assertTrue(!condition);
    }
}
