package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DynamicConverter_getContext_8_SBTest {

    @Test
    public void testGetContext() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<String> converter = new DynamicConverter<String>() {
            @Override
            public String convert(String event) {
                // No conversion needed for this test
                return null;
            }
        };

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Set the mocked context on the converter
        converter.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame(
                "DynamicConverter should return the Context that was set via setContext()",
                mockContext,
                converter.getContext()
        );
    }
}
