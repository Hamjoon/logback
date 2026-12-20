package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPAppenderTest {

    /**
     * Verify that the appender name can be set and retrieved correctly,
     * including the edge‑case where the name is {@code null}.
     */
    @Test
    public void testNameSettingAndRetrieval() {
        NOPAppender<String> appender = new NOPAppender<>();

        // default name should be null
        assertNull("Default name must be null", appender.getName());

        // set a regular name
        String name = "MyNOPAppender";
        appender.setName(name);
        assertEquals("Name should be stored unchanged", name, appender.getName());

        // set name to null explicitly
        appender.setName(null);
        assertNull("Name should be null after explicit set to null", appender.getName());
    }

    /**
     * Verify the lifecycle methods {@code start()}, {@code stop()} and {@code isStarted()}
     * behave as specified by {@link LifeCycle}.
     */
    @Test
    public void testLifecycleManagement() {
        NOPAppender<Integer> appender = new NOPAppender<>();

        // initially not started
        assertFalse("Appender must not be started initially", appender.isStarted());

        // start the appender
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // start again – should stay started and not throw
        appender.start();
        assertTrue("Appender must remain started after a second start()", appender.isStarted());

        // stop the appender
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // stop again – should stay stopped and not throw
        appender.stop();
        assertFalse("Appender must remain stopped after a second stop()", appender.isStarted());
    }

    /**
     * Verify that {@code doAppend(Object)} does not throw any exception
     * and effectively performs a no‑op when the appender is started.
     * Also verify that invoking {@code doAppend} while the appender is not started
     * results in an {@link IllegalStateException} (the behaviour defined in
     * {@link AppenderBase#doAppend(Object)}).
     */
    @Test
    public void testDoAppendBehaviour() {
        NOPAppender<String> appender = new NOPAppender<>();

        // 1) Calling doAppend before the appender is started must fail
        try {
            appender.doAppend("event before start");
            fail("Expected IllegalStateException when calling doAppend on a non‑started appender");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // 2) After start, doAppend must accept any object (including null) and do nothing
        appender.start();
        assertTrue("Appender should be started before calling doAppend", appender.isStarted());

        // normal event
        try {
            appender.doAppend("some event");
        } catch (Exception e) {
            fail("doAppend should not throw for a normal event after start, but threw: " + e);
        }

        // null event – still must not throw
        try {
            appender.doAppend(null);
        } catch (Exception e) {
            fail("doAppend should not throw for a null event after start, but threw: " + e);
        }
    }

    /**
     * Verify that {@code toString()} returns a non‑null, non‑empty description
     * that contains the simple class name. This is a simple sanity check – the
     * exact format is not defined by the API, but the method must be usable.
     */
    @Test
    public void testToStringProvidesMeaningfulInfo() {
        NOPAppender<Object> appender = new NOPAppender<>();
        String description = appender.toString();

        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the class simple name",
                description, containsString(NOPAppender.class.getSimpleName()));
        assertFalse("toString() should not be an empty string", description.trim().isEmpty());
    }
}
