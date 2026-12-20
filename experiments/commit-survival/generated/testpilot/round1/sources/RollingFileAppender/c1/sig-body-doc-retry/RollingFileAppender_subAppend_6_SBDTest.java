package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RollingFileAppender_subAppend_6_SBDTest {

    /**
     * A concrete RollingFileAppender that records the order in which {@code rollover()}
     * and {@code writeOut(Object)} are invoked.  The generic type is {@code Object}
     * because the test does not depend on any Logback‑specific event class.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {
        private final List<String> actions;

        TestRollingFileAppender(List<String> actions) {
            this.actions = actions;
        }

        @Override
        public void rollover() {
            actions.add("rollover");
        }

        @Override
        protected void writeOut(Object event) throws IOException {
            actions.add("write");
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // Record the sequence of internal calls.
        List<String> actions = new ArrayList<>();

        // Create the appender under test.
        TestRollingFileAppender appender = new TestRollingFileAppender(actions);
        // Use a simple Context implementation; ContextUtil.getContext() is not static in this version.
        appender.setContext(new ContextBase());

        // Mock a TriggeringPolicy that always triggers a rollover.
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);
        Mockito.when(mockPolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
               .thenReturn(true);
        appender.setTriggeringPolicy(mockPolicy);

        // Initialise the protected field 'currentlyActiveFile' so that the policy
        // receives a non‑null file reference.
        Field activeFileField = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        activeFileField.setAccessible(true);
        activeFileField.set(appender, new File("dummy.log"));

        // Invoke the method under test.
        appender.subAppend(new Object());

        // Verify that rollover happened before the actual write.
        assertEquals("Two actions must have been recorded", 2, actions.size());
        assertEquals("First action should be rollover", "rollover", actions.get(0));
        assertEquals("Second action should be write", "write", actions.get(1));

        // Verify that the triggering policy was consulted exactly once.
        Mockito.verify(mockPolicy, Mockito.times(1))
               .isTriggeringEvent(Mockito.any(File.class), Mockito.any());
    }
}
