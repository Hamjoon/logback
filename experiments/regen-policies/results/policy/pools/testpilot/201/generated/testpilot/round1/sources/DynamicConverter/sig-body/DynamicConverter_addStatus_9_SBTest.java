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
 * The method should delegate the call to the internal {@code ContextAwareBase}
 * instance (field {@code cab}).
 */
public class DynamicConverter_addStatus_9_SBTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it. The {@code convert} method is irrelevant for this test.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testAddStatus() throws Exception {
        // Arrange: create the converter and replace its internal ContextAwareBase with a mock.
        TestDynamicConverter converter = new TestDynamicConverter();

        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        // Use reflection to inject the mock into the private/protected field 'cab'.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        Status mockStatus = mock(Status.class);

        // Act: invoke the method under test.
        converter.addStatus(mockStatus);

        // Assert: verify that the call was delegated to the mock ContextAwareBase.
        verify(mockCab, times(1)).addStatus(mockStatus);
        verifyNoMoreInteractions(mockCab);
    }
}
