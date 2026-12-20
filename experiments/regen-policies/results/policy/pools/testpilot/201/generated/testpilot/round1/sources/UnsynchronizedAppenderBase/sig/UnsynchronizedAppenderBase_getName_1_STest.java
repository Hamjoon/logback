package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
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

// ch.qos.logback.core.UnsynchronizedAppenderBase
// public String getName()
public class UnsynchronizedAppenderBase_getName_1_STest {

    @Test
    public void testGetName() {
        // UnsynchronizedAppenderBase is abstract, so we provide a minimal concrete implementation.
        UnsynchronizedAppenderBase<Object> appender = new UnsynchronizedAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes.
            }
        };

        // By default the name should be null.
        assertNull("Default name should be null", appender.getName());

        // Set a name and verify that getName returns the same value.
        String expectedName = "myAppender";
        appender.setName(expectedName);
        assertEquals("getName should return the name set via setName", expectedName, appender.getName());
    }
}
