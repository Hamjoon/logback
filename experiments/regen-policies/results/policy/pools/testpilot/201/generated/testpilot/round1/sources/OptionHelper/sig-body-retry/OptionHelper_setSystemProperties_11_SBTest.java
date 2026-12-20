package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Tests for {@link OptionHelper#setSystemProperties(ContextAware, Properties)}.
 * The test verifies that each entry in the supplied {@link Properties}
 * instance is copied to the JVM system properties.
 */
public class OptionHelper_setSystemProperties_11_SBTest {

    /**
     * Simple {@link ContextAware} implementation that records the last
     * error message (if any).  It is sufficient for this test because
     * {@code OptionHelper#setSystemProperties} only uses the {@code addError}
     * method when a property cannot be set.
     */
    private static class SimpleContextAware implements ContextAware {
        private Context context;
        private String lastError;

        SimpleContextAware() {
            this.context = null;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for this test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for this test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for this test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for this test
        }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastError = msg;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for this test
        }

        public String getLastError() {
            return lastError;
        }
    }

    @Test
    public void testSetSystemProperties() {
        // Arrange: create a ContextAware stub and a Properties object with two entries.
        SimpleContextAware contextAware = new SimpleContextAware();
        Properties props = new Properties();
        props.setProperty("optionhelper.test.key1", "value1");
        props.setProperty("optionhelper.test.key2", "value2");

        // Preserve any pre‑existing values so we can restore them after the test.
        String oldValue1 = System.getProperty("optionhelper.test.key1");
        String oldValue2 = System.getProperty("optionhelper.test.key2");

        try {
            // Act: invoke the method under test.
            OptionHelper.setSystemProperties(contextAware, props);

            // Assert: the system properties have been set to the expected values.
            assertEquals("value1", System.getProperty("optionhelper.test.key1"));
            assertEquals("value2", System.getProperty("optionhelper.test.key2"));

            // No error should have been recorded by the ContextAware implementation.
            assertNull("No error should be logged", contextAware.getLastError());
        } finally {
            // Clean‑up: restore original system property values (or clear them if they were absent).
            if (oldValue1 != null) {
                System.setProperty("optionhelper.test.key1", oldValue1);
            } else {
                System.clearProperty("optionhelper.test.key1");
            }
            if (oldValue2 != null) {
                System.setProperty("optionhelper.test.key2", oldValue2);
            } else {
                System.clearProperty("optionhelper.test.key2");
            }
        }
    }
}
