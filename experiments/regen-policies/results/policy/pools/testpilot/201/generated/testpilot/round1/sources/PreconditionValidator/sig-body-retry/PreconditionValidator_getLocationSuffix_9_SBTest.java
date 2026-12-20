package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PreconditionValidator#getLocationSuffix()}.
 */
public class PreconditionValidator_getLocationSuffix_9_SBTest {

    /**
     * A minimal {@link SaxEventInterpretationContext} implementation that returns a
     * deterministic line number.  This avoids the need to mock a method that does not
     * exist in older Logback versions.
     */
    private static class DummyContext extends SaxEventInterpretationContext {
        @Override
        public int getLineNumber() {
            return 42;
        }
    }

    @Test
    public void testGetLocationSuffix() throws Exception {
        // Arrange – create the required collaborators
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext dummyContext = new DummyContext();
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String tag = "myTag";

        // Create the validator instance using the constructor required by the current Logback version
        PreconditionValidator validator = new PreconditionValidator(mockContextAware, dummyContext, tag, mockAttributes);

        // Act – obtain the location suffix
        String suffix = validator.getLocationSuffix();

        // Assert – the suffix must contain the tag and the line number supplied by the dummy context
        assertEquals("See element [myTag] near line 42", suffix);
    }
}
