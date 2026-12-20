package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_addInfo_11_SBTest {

    /**
     * Verify that {@link DynamicConverter#addInfo(String, Throwable)} delegates the call
     * to the internal {@code cab} (ContextAwareBase) instance.
     */
    @Test
    public void testAddInfo() throws Exception {
        // ---- Arrange ---------------------------------------------------------
        // Create a concrete subclass of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // Mock the internal ContextAwareBase (cab) that DynamicConverter should delegate to.
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Inject the mock into the private 'cab' field via reflection.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // Prepare test data.
        String testMessage = "test info message";
        RuntimeException testException = new RuntimeException("test exception");

        // ---- Act -------------------------------------------------------------
        converter.addInfo(testMessage, testException);

        // ---- Assert ----------------------------------------------------------
        // Verify that the mock's addInfo method was called exactly once with the same arguments.
        Mockito.verify(mockCab, Mockito.times(1)).addInfo(testMessage, testException);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockCab);
    }
}
