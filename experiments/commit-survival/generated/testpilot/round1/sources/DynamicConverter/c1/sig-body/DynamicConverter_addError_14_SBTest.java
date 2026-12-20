package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DynamicConverter_addError_14_SBTest {

    @Test
    public void testAddError() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // Mock the ContextAwareBase that DynamicConverter delegates to
        ContextAwareBase mockCab = Mockito.mock(ContextAwareBase.class);

        // Replace the internal ContextAwareBase with our mock
        converter.cab = mockCab;   // 'cab' is protected and thus accessible in the same package

        // The message we will pass to addError
        String errorMessage = "test error message";

        // Invoke the method under test
        converter.addError(errorMessage);

        // Verify that the call was delegated to the mocked ContextAwareBase
        Mockito.verify(mockCab).addError(errorMessage);
    }
}
