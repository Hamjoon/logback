package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PreconditionValidator#getLocationSuffix()}.
 */
public class PreconditionValidator_getLocationSuffix_9_SBTest {

    @Test
    public void testGetLocationSuffix() {
        // Arrange: create a mock interpretation context that returns a known line number.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(123);

        // The tag we want to appear in the suffix.
        String tag = "sampleTag";

        // Create the validator with the mocked context and the tag.
        PreconditionValidator validator = new PreconditionValidator(mockContext, tag);

        // Act: obtain the location suffix.
        String locationSuffix = validator.getLocationSuffix();

        // Assert: the suffix should contain the tag and the stubbed line number.
        String expected = "See element [" + tag + "] near line 123";
        assertEquals("Location suffix does not match expected format", expected, locationSuffix);
    }
}
