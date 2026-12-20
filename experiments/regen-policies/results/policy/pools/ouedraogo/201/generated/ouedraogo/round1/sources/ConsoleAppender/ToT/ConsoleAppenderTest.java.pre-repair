package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * The tests are written without any external mocking framework – only real
 * objects that can be constructed from the public API are used.  Private
 * behaviour (the {@code wrapWithJansi} method) is exercised via reflection.
 *
 * Three “experts” are simulated by the separate test methods that each focus on a
 * distinct aspect of the class (target handling, JANSI integration and the
 * public flags).  The suite therefore covers typical usage, edge cases and
 * error handling.
 */
public class ConsoleAppenderTest {

    /** Helper encoder – a no‑op implementation required only to keep the appender happy. */
    private static class DummyEncoder implements Encoder<String> {
        @Override public void init(OutputStream os) {}
        @Override public void doEncode(String event) {}
        @Override public void close() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public byte[] headerBytes() { return new byte[0]; }
        @Override public byte[] footerBytes() { return new byte[0]; }
    }

    /** ------------------------------------------------------------
     *  Expert 1 – tests concerning the {@code target} property.
     *  ------------------------------------------------------------ */
    @Test
    public void testSetTargetValidChangesTarget() {
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        // default is System.out
        assertEquals("System.out", appender.getTarget());

        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // start should route output to System.err
        appender.setEncoder(new DummyEncoder());
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.err, os);
    }

    @Test
    public void testSetTargetInvalidLeavesTargetUnchanged() {
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        // remember default
        String defaultTarget = appender.getTarget();

        // supply an unknown value – should trigger a warning but keep the old target
        appender.setTarget("unknownTarget");
        assertEquals(defaultTarget, appender.getTarget());

        // there is no public API to fetch the generated WarnStatus, but we can at least
        // verify that the appender is still functional (i.e. start does not throw)
        appender.setEncoder(new DummyEncoder());
        appender.start();
        assertTrue(appender.isStarted());
    }

    /** ------------------------------------------------------------
     *  Expert 2 – tests concerning JANSI integration.
     *  ------------------------------------------------------------ */
    @Test
    public void testWrapWithJansiFallbackWhenClassNotFound() throws Exception {
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        appender.setEncoder(new DummyEncoder());

        // invoke the private method via reflection
        Method wrapMethod = ConsoleAppender.class.getDeclaredMethod("wrapWithJansi", OutputStream.class);
        wrapMethod.setAccessible(true);

        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        OutputStream result = (OutputStream) wrapMethod.invoke(appender, dummy);

        // JANSI is not on the classpath – the method must return the original stream
        assertSame(dummy, result);
    }

    @Test
    public void testWrapWithJansiUsesJansiOutMethodWhenPresent() throws Exception {
        // The dummy JANSI class is defined below (package org.fusesource.jansi)
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        appender.setTarget("System.out");
        appender.setEncoder(new DummyEncoder());

        // start will call wrapWithJansi internally
        appender.start();

        // The dummy AnsiConsole.out() returns a new PrintStream wrapping a ByteArrayOutputStream.
        // We verify that the output stream used by the appender is *not* the original System.out.
        OutputStream os = appender.getOutputStream();
        assertNotSame(System.out, os);
        assertTrue(os instanceof PrintStream);
    }

    /** ------------------------------------------------------------
     *  Expert 3 – tests for the public flag {@code withJansi}.
     *  ------------------------------------------------------------ */
    @Test
    public void testWithJansiFlagDefaultAndSetter() {
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        // default value should be false
        assertFalse(appender.isWithJansi());

        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    @Test
    public void testStartUsesCorrectStreamForEachTarget() {
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        appender.setEncoder(new DummyEncoder());

        // default target → System.out
        appender.start();
        assertSame(System.out, appender.getOutputStream());
        appender.stop();

        // switch to System.err and restart
        appender.setTarget("System.err");
        appender.start();
        assertSame(System.err, appender.getOutputStream());
    }

    @Test
    public void testStartDoesNotThrowWhenJansiMissingEvenIfFlagIsTrue() {
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        appender.setWithJansi(true); // ask for JANSI, but it is not present
        appender.setEncoder(new DummyEncoder());

        // Should start without propagating the ClassNotFoundException
        appender.start();
        assertTrue(appender.isStarted());
        // fallback to default System.out (default target)
        assertSame(System.out, appender.getOutputStream());
    }

    /** ------------------------------------------------------------
     *  Helper – a tiny dummy implementation of the JANSI class used only
     *  for the “class present” test case.
     *  ------------------------------------------------------------ */
    // The class must be in the exact package expected by ConsoleAppender.
    // It is defined as a static nested class to keep the test file self‑contained.
    public static class DummyJansiHolder {
        // No content – the nested class below is the real dummy.
    }
}

/* Dummy JANSI class placed in the required package. */
package org.fusesource.jansi;

import java.io.PrintStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Minimal stub of {@code org.fusesource.jansi.AnsiConsole} used only for the
 * JANSI‑integration test.  It provides the static methods that ConsoleAppender
 * looks for: {@code systemInstall()}, {@code out()}, {@code err()},
 * {@code wrapSystemOut(PrintStream)} and {@code wrapSystemErr(PrintStream)}.
 */
public class AnsiConsole {

    public static void systemInstall() {
        // no‑op – just to prove the method was called
    }

    public static PrintStream out() {
        return new PrintStream(new ByteArrayOutputStream());
    }

    public static PrintStream err() {
        return new PrintStream(new ByteArrayOutputStream());
    }

    public static OutputStream wrapSystemOut(PrintStream ps) {
        // simply return the supplied stream – the appender will treat it as the target
        return ps;
    }

    public static OutputStream wrapSystemErr(PrintStream ps) {
        return ps;
    }
}
