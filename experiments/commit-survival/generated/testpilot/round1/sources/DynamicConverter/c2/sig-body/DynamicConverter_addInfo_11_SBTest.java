package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests that {@link DynamicConverter#addInfo(String, Throwable)} correctly delegates
 * to its internal {@link ContextAwareBase} instance.
 */
public class DynamicConverter_addInfo_11_SBTest {

    /**
     * Minimal concrete subclass of {@link DynamicConverter} so that we can instantiate it.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String getFullyQualifiedName() {
            return null;
        }

        @Override
        public String convert(Object event) {
            return null;
        }

        // expose the protected field for reflection‑based injection (optional helper)
        ContextAwareBase getCab() {
            return this.cab;
        }
    }

    @Test
    public void testAddInfo() throws Exception {
        // Arrange
        String testMessage = "sample info message";
        Throwable testThrowable = new IllegalArgumentException("sample cause");

        // Create a mock ContextAwareBase that will receive the delegated call
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Instantiate the concrete converter
        TestDynamicConverter converter = new TestDynamicConverter();

        // Inject the mock into the protected 'cab' field of DynamicConverter
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // Act
        converter.addInfo(testMessage, testThrowable);

        // Assert – verify that the mock's addInfo method was invoked with the same arguments
        verify(mockCab, times(1)).addInfo(testMessage, testThrowable);
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockCab);
    }
}
