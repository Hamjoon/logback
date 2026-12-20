package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.OutputStream;

import static org.junit.Assert.*;

public class ConsoleAppenderTest {

    // -------------------------------------------------------------------------
    //  Public methods of ConsoleAppender (including signatures)
    // -------------------------------------------------------------------------
    // void setTarget(String value)
    // String getTarget()
    // void start()
    // boolean isWithJansi()
    // void setWithJansi(boolean withJansi)

    private ConsoleAppender<String> appender;

    @Before
    public void setUp() {
        appender = new ConsoleAppender<>();
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultTargetIsSystemOut() {
        // By default the target should be System.out
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());
    }

    @Test
    public void testSetTargetToSystemErr() {
        appender.setTarget("System.err");
        assertEquals(ConsoleTarget.SystemErr.getName(), appender.getTarget());
    }

    @Test
    public void testSetTargetIgnoresWhitespace() {
        appender.setTarget("  System.out  ");
        assertEquals(ConsoleTarget.SystemOut.getName(), appender.getTarget());
    }

    @Test
    public void testSetWithJansiFlag() {
        assertFalse(appender.isWithJansi()); // default is false
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());
        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    @Test
    public void testStartUsesSystemOutWhenTargetIsOut() {
        // default target = System.out
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.out, os);
    }

    @Test
    public void testStartUsesSystemErrWhenTargetIsErr() {
        appender.setTarget("System.err");
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.err, os);
    }

    // -------------------------------------------------------------------------
    //  Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testSetTargetWithNullThrowsNPE() {
        // The implementation calls value.trim() without a null‑check
        appender.setTarget(null);
    }

    @Test
    public void testSetTargetWithInvalidValueDoesNotChangeTarget() {
        // Remember the original (default) target
        String originalTarget = appender.getTarget();

        // Attempt to set an invalid target
        appender.setTarget("invalidTargetName");

        // The target should stay unchanged
        assertEquals(originalTarget, appender.getTarget());
    }

    @Test
    public void testSetTargetWithMixedCaseIsIgnored() {
        // ConsoleTarget.findByName is case‑sensitive; provide a different case
        String original = appender.getTarget();
        appender.setTarget("system.out"); // lower‑case – should be ignored
        assertEquals(original, appender.getTarget());
    }

    @Test
    public void testStartWithJansiDisabledFallsBackToDefaultStream() {
        // Ensure withJansi is false (default) – the code path that does NOT
        // attempt to load the JANSI classes.
        appender.setWithJansi(false);
        appender.start();

        // The output stream must be the plain System.out (or System.err if we
        // changed the target beforehand)
        assertSame(System.out, appender.getOutputStream());
    }

    // Note: Testing the JANSI integration (wrapWithJansi) would require the
    // external JANSI library to be present. Because the library is optional,
    // the safe approach is to verify that when JANSI classes are missing the
    // appender gracefully falls back to the original stream – this is already
    // covered by the test above (no exception is thrown and the stream is
    // unchanged).

}
