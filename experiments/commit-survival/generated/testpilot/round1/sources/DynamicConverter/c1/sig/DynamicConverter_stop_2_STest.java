package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DynamicConverter_stop_2_STest {

    @Test
    public void testStop() {
        // Create a mock delegate that also implements LifeCycle
        @SuppressWarnings("unchecked")
        Converter<Object> mockDelegate = (Converter<Object>) Mockito.mock(
                Converter.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        LifeCycle lifeCycle = (LifeCycle) mockDelegate;

        // Prepare a concrete instance of DynamicConverter
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setDelegate(mockDelegate);

        // Invoke stop()
        converter.stop();

        // Verify that the delegate's stop() method was called
        verify(lifeCycle, times(1)).stop();
    }

    /**
     * Minimal concrete subclass of DynamicConverter that exposes the protected
     * {@code delegate} field for testing purposes.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        void setDelegate(Converter<Object> d) {
            this.delegate = d;
        }

        @Override
        public String getName() {
            return "test";
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }
}
