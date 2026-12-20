package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class DynamicConverter_addInfo_10_SBTest {

    // Minimal concrete subclass of the abstract DynamicConverter
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testAddInfo() throws Exception {
        // Arrange: create a converter and replace its internal ContextAwareBase with a mock
        TestDynamicConverter converter = new TestDynamicConverter();
        ContextAwareBase mockCab = mock(ContextAwareBase.class);

        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // Act: invoke the method under test
        String testMessage = "sample info message";
        converter.addInfo(testMessage);

        // Assert: verify that the call was delegated to the internal ContextAwareBase
        verify(mockCab, times(1)).addInfo(testMessage);
    }
}
