package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_setName_3_SBTest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract UnsynchronizedAppenderBase via an anonymous subclass
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No-op for testing purposes
            }
        };

        // Verify that the name is initially null
        assertNull(appender.getName());

        // Set a new name and verify that it is stored correctly
        String expectedName = "TestAppender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName());

        // Setting the name to null should also be reflected by getName()
        appender.setName(null);
        assertNull(appender.getName());
    }
}
