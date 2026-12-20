package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

public class ConverterUtil_setContextForConverters_3_STest {

    @Test
    public void testSetContextForConverters() {
        // Arrange: create a mock Context and a chain of two mock Converters
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        Converter<Object> head = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> second = (Converter<Object>) Mockito.mock(Converter.class);

        // Stub the linked‑list navigation
        Mockito.when(head.getNext()).thenReturn(second);
        Mockito.when(second.getNext()).thenReturn(null);

        // Act: invoke the method under test
        ConverterUtil.setContextForConverters(mockContext, head);

        // Assert: verify that setContext was called on each converter in the chain
        Mockito.verify(head).setContext(mockContext);
        Mockito.verify(second).setContext(mockContext);
    }
}
