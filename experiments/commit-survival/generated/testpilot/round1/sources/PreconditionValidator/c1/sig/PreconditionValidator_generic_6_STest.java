package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test class for {@link PreconditionValidator#generic(String)}.
 */
public class PreconditionValidator_generic_6_STest {

    @Test
    public void testGeneric() throws Exception {
        // Arrange: create a fresh validator instance
        PreconditionValidator validator = new PreconditionValidator();

        // Act: invoke the generic method with a sample attribute name
        PreconditionValidator returned = validator.generic("sampleAttribute");

        // Assert 1: the method must return the same instance (fluent API)
        assertSame("generic should return the same validator instance", validator, returned);

        // Assert 2: the internal attribute name field must be set to the supplied value.
        // The field is private; we access it via reflection.
        Field attributeNameField = PreconditionValidator.class.getDeclaredField("attributeName");
        attributeNameField.setAccessible(true);
        Object fieldValue = attributeNameField.get(validator);
        assertEquals("attributeName field should be set by generic()", "sampleAttribute", fieldValue);
    }
}
