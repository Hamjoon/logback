package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SBDTest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * instantiate it and exercise the {@code setName}/{@code getName} contract.
     */
    private static class DummyAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this dummy appender does not process events.
        }
    }

    @Test
    public void testSetName() {
        DummyAppender appender = new DummyAppender();

        // Verify that a regular (non‑null) name is stored correctly.
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        assertEquals("Appender name should match the value set via setName()", expectedName, appender.getName());

        // Verify that setting the name to {@code null} results in a {@code null} name.
        appender.setName(null);
        assertNull("Appender name should be null after setting null via setName()", appender.getName());
    }
}
