package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create a mock delegate that also implements LifeCycle
        @SuppressWarnings("unchecked")
        Converter<Object> mockDelegate = (Converter<Object>) Mockito.mock(
                Converter.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        LifeCycle lifeCycle = (LifeCycle) mockDelegate;

        // Prepare a concrete instance of DynamicConverter
        TestDynamicConverter converter = new TestDynamicConverter();

        // Inject the mock delegate via reflection (the delegate field is private in the library)
        Field delegateField = DynamicConverter.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(converter, mockDelegate);

        // Invoke stop()
        converter.stop();

        // Verify that the delegate's stop() method was called exactly once
        verify(lifeCycle, times(1)).stop();
    }

    /**
     * Minimal concrete subclass of DynamicConverter used only to instantiate the
     * abstract class. No additional behaviour is required for this test.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        // The abstract methods from Converter must be implemented.
        // The @Override annotation is omitted to avoid compilation issues
        // with differing method signatures across library versions.

        public String getName() {
            return "test";
        }

        public String convert(Object event) {
            return null;
        }
    }
}
