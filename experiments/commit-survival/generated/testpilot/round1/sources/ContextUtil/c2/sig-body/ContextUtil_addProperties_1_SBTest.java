package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Properties;

import static org.mockito.Mockito.*;

public class ContextUtil_addProperties_1_SBTest {

    @Test
    public void testAddProperties() {
        // Arrange: create a mock Context and a ContextUtil that uses it
        Context mockContext = Mockito.mock(Context.class);
        ContextUtil util = new ContextUtil(mockContext);

        // Prepare a Properties instance with two entries
        Properties props = new Properties();
        props.setProperty("firstKey", "firstValue");
        props.setProperty("secondKey", "secondValue");

        // Act: invoke the method under test
        util.addProperties(props);

        // Assert: verify that each property was added to the context exactly once
        verify(mockContext).putProperty("firstKey", "firstValue");
        verify(mockContext).putProperty("secondKey", "secondValue");

        // No other interactions should have occurred
        verifyNoMoreInteractions(mockContext);
    }
}
