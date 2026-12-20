package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConsoleAppender}.
 *
 * The tests verify:
 * <ul>
 *   <li>default target handling</li>
 *   <li>setting valid and invalid targets</li>
 *   <li>the {@code withJansi} flag and its impact on the output stream</li>
 *   <li>that {@code start()} correctly selects the underlying {@link OutputStream}</li>
 *   <li>getter/setter for {@code withJansi}</li>
 * </ul>
 *
 * No external mocking frameworks are used – all objects are real instances
 * created with the public API of the library.
 */
public class ConsoleAppenderTest {

    /**
     * Verify the default target is {@code System.out}.
     */
    @Test
    public void testDefaultTarget() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertEquals("System.out", appender.getTarget());
    }

    /**
     * Setting a valid target changes the internal state.
     */
    @Test
    public void testSetTargetValid() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // System.err
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // whitespace should be trimmed
        appender.setTarget("   System.out   ");
        assertEquals("System.out", appender.getTarget());
    }

    /**
     * An invalid target is ignored – the previously configured target remains unchanged.
     */
    @Test
    public void testSetTargetInvalid() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // initial default is System.out
        assertEquals("System.out", appender.getTarget());

        // attempt to set an unknown target
        appender.setTarget("UNKNOWN_TARGET");
        // target must stay the same
        assertEquals("System.out", appender.getTarget());
    }

    /**
     * When {@code withJansi} is {@code false} the appender uses the plain
     * {@link ConsoleTarget} stream.
     */
    @Test
    public void testStartUsesTargetStreamWithoutJansi() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.err"); // use err stream
        appender.start();

        OutputStream actual = appender.getOutputStream();
        OutputStream expected = ConsoleTarget.SystemErr.getStream();

        assertSame("Appender should use System.err stream when Jansi is disabled", expected, actual);
    }

    /**
     * The {@code withJansi} flag can be toggled via its accessor methods.
     */
    @Test
    public void testWithJansiGetterSetter() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertFalse("Default should be false", appender.isWithJansi());

        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    /**
     * When JANSI 2 is present the appender should replace the output stream
     * with the stream returned by {@code AnsiConsole.out()} or {@code err()}.
     *
     * The dummy {@code org.fusesource.jansi.AnsiConsole} class defined at the
     * bottom of this file mimics JANSI 2.
     */
    @Test
    public void testStartWithJansi2AvailableSystemOut() {
        // Prepare a dummy JANSI class (already loaded by the JVM)
        PrintStream jansiOut = org.fusesource.jansi.AnsiConsole.out();

        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        appender.setTarget("System.out");
        appender.start();

        OutputStream actual = appender.getOutputStream();
        assertSame("When JANSI 2 is available, the output stream must be the one returned by AnsiConsole.out()", jansiOut, actual);
    }

    /**
     * Same as above but for {@code System.err}.
     */
    @Test
    public void testStartWithJansi2AvailableSystemErr() {
        PrintStream jansiErr = org.fusesource.jansi.AnsiConsole.err();

        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        appender.setTarget("System.err");
        appender.start();

        OutputStream actual = appender.getOutputStream();
        assertSame("When JANSI 2 is available, the output stream must be the one returned by AnsiConsole.err()", jansiErr, actual);
    }

    /**
     * When JANSI is requested but the JANSI library cannot be loaded,
     * the appender must fall back to the plain {@link ConsoleTarget} stream.
     *
     * To simulate the missing library we use a separate class loader that
     * does *not* contain the dummy {@code org.fusesource.jansi.AnsiConsole} class.
     */
    @Test
    public void testStartWithJansiMissingLibrary() throws Exception {
        // Create a new ConsoleAppender with a context that uses a class loader
        // which cannot see the dummy JANSI class.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Temporarily replace the thread context class loader with one that
        // cannot load org.fusesource.jansi.AnsiConsole.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            // a simple URLClassLoader with no URLs (empty class path)
            ClassLoader emptyLoader = new java.net.URLClassLoader(new java.net.URL[0], null);
            Thread.currentThread().setContextClassLoader(emptyLoader);

            appender.setWithJansi(true);
            appender.setTarget("System.out");
            appender.start();

            // The fallback must be the regular System.out stream.
            OutputStream actual = appender.getOutputStream();
            OutputStream expected = ConsoleTarget.SystemOut.getStream();
            assertSame("When JANSI library is missing, fallback to System.out stream", expected, actual);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}

/**
 * -------------------------------------------------------------------------
 * Dummy JANSI implementation (JANSI 2) used only for the unit tests above.
 *
 * The real Logback library tries to load {@code org.fusesource.jansi.AnsiConsole}
 * via the context class loader. By providing this class in the test source tree
 * we make the reflection code succeed and can verify that the correct stream
 * is selected.
 *
 * The methods return distinct {@link PrintStream} instances so the test can
 * compare references.
 * -------------------------------------------------------------------------
 */
package org.fusesource.jansi;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Minimal stub of the JANSI {@code AnsiConsole} class – only the static
 * methods required by {@link ch.qos.logback.core.ConsoleAppender}.
 */
public class AnsiConsole {

    private static final PrintStream OUT = new PrintStream(new ByteArrayOutputStream());
    private static final PrintStream ERR = new PrintStream(new ByteArrayOutputStream());

    /** Mimics JANSI 2 {@code out()} method. */
    public static PrintStream out() {
        return OUT;
    }

    /** Mimics JANSI 2 {@code err()} method. */
    public static PrintStream err() {
        return ERR;
    }

    // The JANSI 1 API (wrapSystemOut / wrapSystemErr) is not needed for these tests,
    // but could be added here if further coverage is required.
}
