package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.AppenderBase
// public String getName()
public class AppenderBase_getName_1_STest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract AppenderBase
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Initially the name should be null
        assertNull("Appender name should be null before it is set", appender.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "MyTestAppender";
        appender.setName(expectedName);
        assertEquals("Appender name should match the value set via setName()", expectedName, appender.getName());
    }
}
