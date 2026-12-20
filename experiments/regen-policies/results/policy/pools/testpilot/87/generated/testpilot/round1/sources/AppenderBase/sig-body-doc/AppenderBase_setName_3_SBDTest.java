package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_setName_3_SBDTest {

    // Minimal concrete implementation of the abstract AppenderBase
    private static class DummyAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetName() {
        DummyAppender appender = new DummyAppender();

        // initial name should be null
        assertNull(appender.getName());

        // set a non‑null name and verify
        String firstName = "firstAppender";
        appender.setName(firstName);
        assertEquals(firstName, appender.getName());

        // change the name and verify the update
        String secondName = "secondAppender";
        appender.setName(secondName);
        assertEquals(secondName, appender.getName());

        // set name to null and verify that it is allowed
        appender.setName(null);
        assertNull(appender.getName());
    }
}
