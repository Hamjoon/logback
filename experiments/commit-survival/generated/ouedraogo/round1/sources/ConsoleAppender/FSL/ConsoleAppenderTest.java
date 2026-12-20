package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppenderTest {

    /**
     * Verify that the default target is System.out and that {@link ConsoleAppender#getTarget()}
     * returns the expected name.
     */
    @Test
    public void defaultTargetShouldBeSystemOut() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertEquals("System.out", appender.getTarget());
        assertSame(ConsoleTarget.SystemOut.getStream(), appender.getOutputStream());
    }

    /**
     * Setting a valid target name should update the internal target.
     */
    @Test
    public void setValidTargetUpdatesTarget() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // switch to System.err
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // back to System.out (with surrounding whitespace to test trim)
        appender.setTarget("  System.out  ");
        assertEquals("System.out", appender.getTarget());
    }

    /**
     * An invalid target name must be ignored – the target should stay unchanged.
     */
    @Test
    public void setInvalidTargetIsIgnored() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // remember the original target
        String original = appender.getTarget();

        // attempt to set an unknown target
        appender.setTarget("unknown.target");
        assertEquals("Invalid value should not change the target", original, appender.getTarget());
    }

    /**
     * The {@code withJansi} flag defaults to {@code false} and can be toggled.
     */
    @Test
    public void withJansiFlagCanBeReadAndWritten() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // default
        assertFalse(appender.isWithJansi());

        // enable
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        // disable again
        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    /**
     * Starting the appender without JANSI should attach the correct output stream
     * (System.out by default) and mark the appender as started.
     */
    @Test
    public void startWithoutJansiUsesSystemOut() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // ensure the flag is false
        appender.setWithJansi(false);
        // explicitly set target to System.out (the default)
        appender.setTarget("System.out");

        // start the appender
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertSame("OutputStream should be System.out's stream",
                ConsoleTarget.SystemOut.getStream(),
                appender.getOutputStream());
    }

    /**
     * Starting the appender with the target set to {@code System.err} should use the
     * {@code System.err} stream.
     */
    @Test
    public void startWithoutJansiUsesSystemErrWhenTargetIsErr() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        appender.setWithJansi(false);
        appender.setTarget("System.err");

        appender.start();

        assertTrue(appender.isStarted());
        assertSame("OutputStream should be System.err's stream",
                ConsoleTarget.SystemErr.getStream(),
                appender.getOutputStream());
    }

    /**
     * When {@code withJansi} is true but the JANSI library is not present,
     * {@code wrapWithJansi} should gracefully fall back to the original stream.
     * The test verifies that no exception is thrown and the output stream remains
     * the expected System.out stream.
     */
    @Test
    public void startWithJansiWhenJansiMissingFallsBackToDefault() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Enable JANSI – the reflection will try to load the class and fail,
        // causing a graceful fallback to the original stream.
        appender.setWithJansi(true);
        appender.setTarget("System.out");

        // No context is required for this fallback path; start should succeed.
        appender.start();

        assertTrue(appender.isStarted());
        assertSame("Even with withJansi=true, missing JANSI should result in System.out",
                ConsoleTarget.SystemOut.getStream(),
                appender.getOutputStream());
    }
}
