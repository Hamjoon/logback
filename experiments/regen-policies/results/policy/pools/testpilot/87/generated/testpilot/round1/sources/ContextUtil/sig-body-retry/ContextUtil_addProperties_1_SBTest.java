package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_addProperties_1_SBTest {

    @Test
    public void testAddProperties() {
        // Arrange: create a mock Context and a ContextUtil instance wired to it
        Context mockContext = Mockito.mock(Context.class);
        // ContextUtil requires a Context in its constructor
        ContextUtil util = new ContextUtil(mockContext);

        // Prepare a non‑null Properties instance with two entries
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        // Act: add the properties to the util
        util.addProperties(props);

        // Assert: each property should be forwarded to the context via putProperty
        Mockito.verify(mockContext).putProperty("key1", "value1");
        Mockito.verify(mockContext).putProperty("key2", "value2");
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockContext);

        // Act again with a null argument – should be a no‑op
        util.addProperties(null);

        // Assert: still no further interactions with the mock context
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
