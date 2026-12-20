package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_stop_2_STest {

    /**
     * Verify that {@link DynamicConverter#stop()}:
     * <ul>
     *   <li>invokes {@code stop()} on the delegated converter (if it implements {@link LifeCycle}),</li>
     *   <li>clears the internal {@code converter} reference, and</li>
     *   <li>marks the {@code DynamicConverter} itself as not started.</li>
     * </ul>
     */
    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete DynamicConverter instance (the class is abstract)
        // -----------------------------------------------------------------
        DynamicConverter<Object> dc = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "dummy";
            }
        };

        // -----------------------------------------------------------------
        // 2. Prepare a mock delegated converter that also implements LifeCycle
        // -----------------------------------------------------------------
        LifeCycle mockDelegate = Mockito.mock(LifeCycle.class);
        // make the mock report that it is started so that stop() will be called
        Mockito.when(mockDelegate.isStarted()).thenReturn(true);

        // -----------------------------------------------------------------
        // 3. Inject the mock delegate into the DynamicConverter via reflection
        // -----------------------------------------------------------------
        Field converterField = DynamicConverter.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(dc, mockDelegate);

        // -----------------------------------------------------------------
        // 4. Mark the DynamicConverter itself as started (ContextAwareBase field)
        // -----------------------------------------------------------------
        Field startedField = dc.getClass().getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(dc, true);

        // -----------------------------------------------------------------
        // 5. Call stop() on the DynamicConverter
        // -----------------------------------------------------------------
        dc.stop();

        // -----------------------------------------------------------------
        // 6. Verify that the delegate's stop() was invoked exactly once
        // -----------------------------------------------------------------
        Mockito.verify(mockDelegate, Mockito.times(1)).stop();

        // -----------------------------------------------------------------
        // 7. Verify that the internal converter reference has been cleared
        // -----------------------------------------------------------------
        assertNull("converter field should be cleared after stop()", converterField.get(dc));

        // -----------------------------------------------------------------
        // 8. Verify that the DynamicConverter is no longer started
        // -----------------------------------------------------------------
        assertFalse("DynamicConverter should report not started after stop()", dc.isStarted());
    }
}
