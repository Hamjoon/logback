package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Properties;

/**
 * Tests for {@link ContextUtil#addProperties(Properties)}.
 */
public class ContextUtil_addProperties_1_SBTest {

    @Test
    public void testAddProperties() {
        // Arrange: mock Context and create ContextUtil with it
        Context mockContext = Mockito.mock(Context.class);
        ContextUtil util = new ContextUtil(mockContext);

        // Prepare a non‑null Properties instance with two entries
        Properties props = new Properties();
        props.setProperty("foo", "bar");
        props.setProperty("hello", "world");

        // Act: add the properties
        util.addProperties(props);

        // Assert: each property should be delegated to Context.putProperty(...)
        Mockito.verify(mockContext).putProperty("foo", "bar");
        Mockito.verify(mockContext).putProperty("hello", "world");
        // No other interactions should have occurred so far
        Mockito.verifyNoMoreInteractions(mockContext);

        // Act: call with null – should be a no‑op
        util.addProperties(null);

        // Assert: still no further interactions with the mock
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
