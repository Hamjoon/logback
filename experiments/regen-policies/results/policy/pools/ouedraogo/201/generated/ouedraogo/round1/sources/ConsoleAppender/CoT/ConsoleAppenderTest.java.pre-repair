/*
 * Public methods of ConsoleAppender<E>
 * -----------------------------------
 * 1. public void setTarget(String value)
 * 2. public String getTarget()
 * 3. public boolean isWithJansi()
 * 4. public void setWithJansi(boolean withJansi)
 * 5. public void start()
 *
 * The class also inherits several public methods from its super‑classes
 * (e.g. getOutputStream(), setLayout(...), stop(), …) but the tests below
 * focus on the behaviour that is introduced by ConsoleAppender itself.
 */

package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;

/**
 * JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * The tests are written without any mocking framework – real objects are
 * instantiated and the public API is exercised directly.
 */
public class ConsoleAppenderTest {

    /**
     * Helper that creates a fresh ConsoleAppender instance.
     */
    private ConsoleAppender<String> createAppender() {
        return new ConsoleAppender<>();
    }

    /* -------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* -------------------------------------------------------------------- */

    @Test
    public void testSetAndGetTargetValidSystemOut() {
        ConsoleAppender<String> appender = createAppender();

        // default target is System.out
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // set explicitly to System.out (case‑sensitive as defined by ConsoleTarget)
        appender.setTarget("System.out");
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // set to System.err
        appender.setTarget("System.err");
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());
    }

    @Test
    public void testSetTargetInvalidKeepsPreviousTarget() {
        ConsoleAppender<String> appender = createAppender();

        // start from the default (System.out)
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // give an illegal value – the target should stay unchanged
        appender.setTarget("invalidTargetName");
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // change to a valid value and then try another illegal one
        appender.setTarget("System.err");
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());

        appender.setTarget("anotherBadValue");
        // still System.err
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());
    }

    @Test(expected = NullPointerException.class)
    public void testSetTargetNullThrowsNPE() {
        ConsoleAppender<String> appender = createAppender();
        // The implementation calls value.trim() without a null‑check.
        appender.setTarget(null);
    }

    @Test
    public void testWithJansiFlagGetterAndSetter() {
        ConsoleAppender<String> appender = createAppender();

        // default is false
        assertFalse(appender.isWithJansi());

        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    @Test
    public void testStartUsesSystemOutByDefault() {
        ConsoleAppender<String> appender = createAppender();

        // Ensure the default target is System.out before start
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());

        // start the appender – this should initialise the output stream
        appender.start();

        OutputStream actual = appender.getOutputStream();
        OutputStream expected = ConsoleTarget.SystemOut.getStream();

        // The streams are the same object (System.out)
        assertSame("ConsoleAppender should write to System.out by default", expected, actual);
    }

    @Test
    public void testStartWithSystemErrTarget() {
        ConsoleAppender<String> appender = createAppender();

        // Switch target to System.err
        appender.setTarget("System.err");
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());

        appender.start();

        OutputStream actual = appender.getOutputStream();
        OutputStream expected = ConsoleTarget.SystemErr.getStream();

        assertSame("ConsoleAppender should write to System.err when target is set", expected, actual);
    }

    @Test
    public void testStartWithJansiEnabledDoesNotThrow() {
        ConsoleAppender<String> appender = createAppender();

        // Enable JANSI – in an environment where the JANSI classes are absent
        // the implementation should catch the exception and fall back to the
        // original stream without propagating the error.
        appender.setWithJansi(true);

        // The call must not throw any exception.
        try {
            appender.start();
        } catch (Exception e) {
            fail("Calling start() with withJansi=true must not throw, but got: " + e);
        }

        // The resulting stream must still be the default System.out stream,
        // because the JANSI library is not present in the test classpath.
        OutputStream actual = appender.getOutputStream();
        OutputStream expected = ConsoleTarget.SystemOut.getStream();
        assertSame("When JANSI is unavailable the fallback stream should be System.out", expected, actual);
    }
}
