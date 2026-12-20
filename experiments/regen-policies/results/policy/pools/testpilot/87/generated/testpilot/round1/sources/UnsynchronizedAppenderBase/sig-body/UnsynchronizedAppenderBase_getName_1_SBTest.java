package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_getName_1_SBTest {

    // Minimal concrete subclass to allow instantiation of the abstract UnsynchronizedAppenderBase
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing purposes
        }
    }

    @Test
    public void testGetName() {
        TestAppender appender = new TestAppender();

        // By default the name should be null
        assertNull("Name should be null before it is set", appender.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, appender.getName());
    }
}
