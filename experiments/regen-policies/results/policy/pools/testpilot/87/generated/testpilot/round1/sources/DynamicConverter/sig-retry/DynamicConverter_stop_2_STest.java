package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_stop_2_STest {

    /**
     * Minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it and inject a mock delegate.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        // No need to override getName() – the superclass already provides an implementation.

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create a mock delegate that also implements LifeCycle so we can verify stop()
        @SuppressWarnings("unchecked")
        Converter<Object> mockDelegate = Mockito.mock(
                Converter.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        LifeCycle mockLifeCycle = (LifeCycle) mockDelegate;

        // Instantiate the concrete DynamicConverter
        TestDynamicConverter converter = new TestDynamicConverter();

        // Inject the mock delegate into the private 'delegate' field via reflection
        Field delegateField = DynamicConverter.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(converter, mockDelegate);

        // Invoke the method under test
        converter.stop();

        // Verify that the delegate's stop() method was called exactly once
        Mockito.verify(mockLifeCycle, Mockito.times(1)).stop();

        // After stop(), the delegate reference should be cleared (set to null)
        Object delegateAfterStop = delegateField.get(converter);
        assertNull("Delegate should be cleared after stop()", delegateAfterStop);

        // The converter itself should report that it is no longer started
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
