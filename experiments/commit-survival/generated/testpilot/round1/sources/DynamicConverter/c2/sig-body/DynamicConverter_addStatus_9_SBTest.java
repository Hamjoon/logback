package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link DynamicConverter#addStatus(Status)} method.
 * The test replaces the internal {@code ContextAwareBase} instance with a Mockito mock
 * and verifies that the call is delegated to it.
 */
public class DynamicConverter_addStatus_9_SBTest {

    /**
     * Minimal concrete implementation of {@link DynamicConverter} required for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not relevant for this test
        }
    }

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create a concrete converter and replace its internal ContextAwareBase with a mock
        TestDynamicConverter converter = new TestDynamicConverter();

        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        Status mockStatus = Mockito.mock(Status.class);

        // Act: invoke the method under test
        converter.addStatus(mockStatus);

        // Assert: verify that the call was delegated to the mocked ContextAwareBase
        verify(mockCab, times(1)).addStatus(mockStatus);
        verifyNoMoreInteractions(mockCab);
    }
}
