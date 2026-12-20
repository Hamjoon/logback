package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DynamicConverter_addStatus_9_SBTest {

    @Test
    public void testAddStatus() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };

        // Mock the internal ContextAwareBase (the 'cab' field) that DynamicConverter delegates to
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Inject the mock into the converter via reflection.
        // The 'cab' field is declared in DynamicConverter, not in ContextAwareBase.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // Mock a Status instance
        Status mockStatus = Mockito.mock(Status.class);

        // Invoke the method under test
        converter.addStatus(mockStatus);

        // Verify that the call was delegated to the internal ContextAwareBase
        Mockito.verify(mockCab, Mockito.times(1)).addStatus(mockStatus);
    }
}
