package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_addWarn_13_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // Create a mock ContextAwareBase and inject it into the converter
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        // 'cab' is protected and package‑private accessible, so we can assign it directly
        converter.cab = mockCab;

        String warningMessage = "test warning";
        Throwable warningCause = new IllegalStateException("cause");

        // Act: invoke the method under test
        converter.addWarn(warningMessage, warningCause);

        // Assert: verify that the call was delegated to the mock ContextAwareBase
        verify(mockCab, times(1)).addWarn(warningMessage, warningCause);
        verifyNoMoreInteractions(mockCab);
    }
}
