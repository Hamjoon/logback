package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests for {@link PreconditionValidator#validateClassAttribute()}.
 *
 * The test verifies that the method returns the same {@link PreconditionValidator}
 * instance (allowing method‑chaining) and does not throw any exception when invoked
 * with a minimal mock {@link SaxEventInterpretationContext}.
 */
public class PreconditionValidator_validateClassAttribute_2_SBTest {

    @Test
    public void testValidateClassAttribute() {
        // Arrange: create the minimal mocks required by the PreconditionValidator constructor.
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "testElement";

        // Act: create the validator and invoke the method under test.
        PreconditionValidator validator = new PreconditionValidator(
                mockContextAware,
                mockInterpretationContext,
                elementName,
                mockAttributes);
        PreconditionValidator returned = validator.validateClassAttribute();

        // Assert: the returned instance should be the same as the original one,
        // which is the contract of the fluent API used by Logback.
        assertThat(returned, Matchers.sameInstance(validator));
    }
}
