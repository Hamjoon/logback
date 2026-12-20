package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test for {@link DynamicConverter#addWarn(String)}.
 */
public class DynamicConverter_addWarn_12_SBTest {

    @Test
    public void testAddWarn() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // no conversion needed for this test
            }
        };

        // Mock the ContextAwareBase that DynamicConverter delegates to
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Inject the mock into the protected 'cab' field defined in Converter (the superclass)
        Field cabField = Converter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);

        // The warning message we will pass
        String warningMessage = "test warning";

        // Call the method under test
        converter.addWarn(warningMessage);

        // Verify that the warning was delegated to the mocked ContextAwareBase exactly once
        Mockito.verify(mockCab, Mockito.times(1)).addWarn(warningMessage);
        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(mockCab);
    }
}
