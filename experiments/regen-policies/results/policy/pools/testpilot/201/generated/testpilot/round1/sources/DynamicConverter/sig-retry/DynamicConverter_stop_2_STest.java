package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // Mock a delegate that also implements LifeCycle
        @SuppressWarnings("unchecked")
        Converter<Object> mockDelegate = Mockito.mock(Converter.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));
        LifeCycle mockLifeCycle = (LifeCycle) mockDelegate;

        // Inject the mock delegate into the DynamicConverter via reflection.
        // The 'delegate' field is declared in a superclass, so we walk the class
        // hierarchy until we find it.
        Field delegateField = null;
        Class<?> clazz = DynamicConverter.class;
        while (clazz != null) {
            try {
                delegateField = clazz.getDeclaredField("delegate");
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Field 'delegate' not found in class hierarchy", delegateField);
        delegateField.setAccessible(true);
        delegateField.set(converter, mockDelegate);

        // Ensure the converter is started before we stop it
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Invoke stop() – this should stop the delegate (if it implements LifeCycle)
        // and mark the converter itself as stopped.
        converter.stop();

        // Verify that the converter is no longer started
        assertFalse("Converter should be stopped after stop()", converter.isStarted());

        // Verify that the delegate's stop() method was called exactly once
        Mockito.verify(mockLifeCycle, Mockito.times(1)).stop();
    }
}
