package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link PreconditionValidator#validateRefAttribute()}.
 * The test verifies the fluent contract of the method (it returns {@code this}).
 */
public class PreconditionValidator_validateRefAttribute_5_STest {

    /**
     * A minimal {@link ch.qos.logback.core.spi.ContextAware} implementation that
     * simply extends {@link ContextAwareBase}. No additional behaviour is required
     * for this test.
     */
    private static class DummyContextAware extends ContextAwareBase {
        // No extra implementation needed.
    }

    @Test
    public void testValidateRefAttribute() {
        // Arrange: create a dummy ContextAware and mocked interpretation context.
        DummyContextAware dummyContextAware = new DummyContextAware();
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class); // required by the constructor

        // The element path is not relevant for this particular test.
        String elementPath = "someElement";

        // Act: instantiate the validator and invoke the method under test.
        PreconditionValidator validator = new PreconditionValidator(
                dummyContextAware,
                mockInterpretationContext,
                elementPath,
                mockAttributes);
        PreconditionValidator returned = validator.validateRefAttribute();

        // Assert: the method must return the same instance (fluent API contract).
        assertSame("validateRefAttribute should return the same validator instance for chaining",
                validator, returned);
    }
}
