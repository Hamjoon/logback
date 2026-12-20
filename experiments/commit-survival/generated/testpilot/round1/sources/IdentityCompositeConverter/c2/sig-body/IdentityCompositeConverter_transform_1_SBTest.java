package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class IdentityCompositeConverter_transform_1_SBTest {

    @Test
    public void testTransform() {
        // Create an anonymous concrete instance of the abstract IdentityCompositeConverter
        IdentityCompositeConverter<Object> converter = new IdentityCompositeConverter<Object>() {};

        // Verify that the input string is returned unchanged
        String input = "sample input";
        String result = converter.transform(new Object(), input);
        assertEquals("The transform method should return the original string unchanged", input, result);

        // Verify that a null input string yields null (no NPE)
        assertNull("Transform should return null when input is null", converter.transform(new Object(), null));

        // Verify that the event argument is ignored by using a Mockito mock
        Object mockEvent = Mockito.mock(Object.class);
        String resultWithMock = converter.transform(mockEvent, input);
        assertThat("The event argument should not affect the output", resultWithMock, Matchers.is(input));
    }
}
