package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ConsoleAppenderTest {

    /**
     * Verify that the default target is {@code System.out} and that the
     * {@code getTarget()} method returns the expected name.
     */
    @Test
    public void defaultTargetShouldBeSystemOut() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertEquals("System.out", appender.getTarget());

        // start the appender – it should use System.out as its output stream
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.out, os);
        assertTrue(appender.isStarted());

        appender.stop();
    }

    /**
     * Verify that {@code setTarget(String)} accepts a valid value (case‑sensitive
     * name of the enum) and that the appender switches to the appropriate stream.
     */
    @Test
    public void setTargetWithValidValueChangesStream() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // change to System.err
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.err, os);
        assertTrue(appender.isStarted());

        appender.stop();
    }

    /**
     * Verify that {@code setTarget(String)} trims whitespace and ignores
     * an unknown value – the target must stay unchanged and a warning status
     * must be added.
     */
    @Test
    public void setTargetWithInvalidValueKeepsPreviousTargetAndAddsWarning() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // default is System.out
        assertEquals("System.out", appender.getTarget());

        // attempt to set an illegal target (note the surrounding spaces)
        appender.setTarget("  unknownTarget  ");

        // target must stay unchanged
        assertEquals("System.out", appender.getTarget());

        // a warning status should have been added to the status manager
        // The StatusManager API is not exposed here, but we can check that
        // the appender's internal status list contains a WarnStatus with the
        // expected message.  UnsynchronizedAppenderBase stores statuses in a
        // protected list; we can reach it via reflection.
        try {
            Method getStatusManagerMethod = UnsynchronizedAppenderBase.class
                    .getDeclaredMethod("getStatusManager");
            getStatusManagerMethod.setAccessible(true);
            Object sm = getStatusManagerMethod.invoke(appender);
            // The concrete implementation of StatusManager (e.g. BasicStatusManager)
            // provides a getCopyOfStatusList() method.  Access it via reflection.
            Method getCopyMethod = sm.getClass().getMethod("getCopyOfStatusList");
            @SuppressWarnings("unchecked")
            java.util.List<Status> statusList = (java.util.List<Status>) getCopyMethod.invoke(sm);
            boolean found = false;
            for (Status s : statusList) {
                if (s instanceof WarnStatus && s.getMessage().contains("unknownTarget")) {
                    found = true;
                    break;
                }
            }
            assertTrue("A WarnStatus containing the invalid value should be present", found);
        } catch (Exception e) {
            // If reflection fails (e.g. internal implementation changed), fail the test.
            fail("Failed to inspect status manager: " + e);
        }
    }

    /**
     * Verify the {@code withJansi} flag getter / setter behaviour.
     */
    @Test
    public void withJansiFlagIsHonoured() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertFalse(appender.isWithJansi());

        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    /**
     * When {@code withJansi} is {@code true} but the JANSI library is not on the
     * classpath, {@code wrapWithJansi} must fall back to the original stream.
     * This test invokes the private method via reflection and checks the result.
     */
    @Test
    public void wrapWithJansiFallsBackWhenJansiMissing() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true); // enable the code path

        // Use System.out as the dummy target stream
        OutputStream original = System.out;

        // Access the private method
        Method wrapMethod = ConsoleAppender.class.getDeclaredMethod("wrapWithJansi", OutputStream.class);
        wrapMethod.setAccessible(true);

        // Invoke – because JANSI classes are not present, the method should return the original stream
        OutputStream result = (OutputStream) wrapMethod.invoke(appender, original);
        assertSame("When JANSI is missing, the original stream must be returned", original, result);
    }

    /**
     * The {@code start()} method must set the correct output stream according
     * to the current target and must be robust when JANSI is disabled.
     */
    @Test
    public void startUsesTargetStreamWithoutJansi() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // explicitly choose System.err
        appender.setTarget("System.err");
        appender.setWithJansi(false);
        appender.start();

        OutputStream os = appender.getOutputStream();
        assertSame("With JANSI disabled, start() should use System.err", System.err, os);
        assertTrue(appender.isStarted());

        appender.stop();
    }

    /**
     * The {@code start()} method should still succeed when JANSI is enabled but
     * the library cannot be loaded.  It must fall back to the regular stream.
     */
    @Test
    public void startWithJansiEnabledAndLibraryMissingFallsBackGracefully() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // default target is System.out
        appender.setWithJansi(true);
        appender.start();

        OutputStream os = appender.getOutputStream();
        // Because JANSI classes are not present, we expect the original System.out stream.
        assertSame("When JANSI classes are missing, start() must fall back to System.out", System.out, os);
        assertTrue(appender.isStarted());

        appender.stop();
    }

    /**
     * Verify that {@code setTarget(String)} correctly trims whitespace.
     */
    @Test
    public void setTargetTrimsWhitespace() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("   System.err   ");
        assertEquals("System.err", appender.getTarget());
    }
}
