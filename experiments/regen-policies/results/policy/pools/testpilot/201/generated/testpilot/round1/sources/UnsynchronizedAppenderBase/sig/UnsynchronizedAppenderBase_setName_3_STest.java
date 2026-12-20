package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class UnsynchronizedAppenderBase_setName_3_STest {

    @Test
    public void testSetName() {
        // Create a minimal concrete instance of the abstract class
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no-op for testing
            }
        };

        // Initially the name should be null
        assertNull(appender.getName());

        // Set a name and verify it is stored correctly
        String firstName = "TestAppender";
        appender.setName(firstName);
        assertThat(appender.getName(), Matchers.is(firstName));

        // Change the name and verify the update
        String secondName = "AnotherName";
        appender.setName(secondName);
        assertEquals(secondName, appender.getName());

        // Setting the name to null should result in a null name
        appender.setName(null);
        assertNull(appender.getName());
    }
}
