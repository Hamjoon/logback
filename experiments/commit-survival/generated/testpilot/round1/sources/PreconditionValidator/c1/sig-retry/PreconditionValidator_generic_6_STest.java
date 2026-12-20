package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_generic_6_STest {

    @Test
    public void testGeneric() throws Exception {
        // Arrange: create a fresh validator instance with the required constructor arguments
        ContextAware contextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext interpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attributes = Mockito.mock(Attributes.class);
        PreconditionValidator validator = new PreconditionValidator(
                contextAware,
                interpretationContext,
                "dummyElement",
                attributes
        );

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
