package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PreconditionValidator#getLocationSuffix()}.
 */
public class PreconditionValidator_getLocationSuffix_9_SBTest {

    @Test
    public void testGetLocationSuffix() {
        // Arrange
        // Mock the required collaborators.
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        // Stub the locator to return a known line number.
        Mockito.when(mockLocator.getLineNumber()).thenReturn(123);
        // Make the interpretation context return the stubbed locator.
        Mockito.when(mockInterpretationContext.getLocator()).thenReturn(mockLocator);

        // The tag we want to appear in the suffix.
        String tag = "sampleTag";

        // Create the validator with the mocked dependencies.
        PreconditionValidator validator = new PreconditionValidator(
                mockContextAware,
                mockInterpretationContext,
                tag,
                mockAttributes
        );

        // Act
        String locationSuffix = validator.getLocationSuffix();

        // Assert
        String expected = "See element [" + tag + "] near line 123";
        assertEquals("Location suffix does not match expected format", expected, locationSuffix);
    }
}
