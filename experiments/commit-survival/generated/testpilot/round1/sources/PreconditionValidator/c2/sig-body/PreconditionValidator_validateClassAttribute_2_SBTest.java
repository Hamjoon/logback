package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // Arrange: a mock interpretation context – the validator does not need any
        // specific behaviour from it for this simple sanity‑check.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Act: create the validator and invoke the method under test.
        PreconditionValidator validator = new PreconditionValidator(mockContext);
        PreconditionValidator returned = validator.validateClassAttribute();

        // Assert: the returned instance should be the same as the original one,
        // which is the contract of the fluent API used by Logback.
        assertThat(returned, Matchers.sameInstance(validator));
    }
}
