package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DynamicConverter#getContext()}.
 */
public class DynamicConverter_getContext_8_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Act: set the mock context and retrieve it
        converter.setContext(mockContext);
        Context retrievedContext = converter.getContext();

        // Assert: the retrieved context should be the same instance we set
        assertSame("DynamicConverter should return the Context that was set via setContext()", mockContext, retrievedContext);
    }
}
