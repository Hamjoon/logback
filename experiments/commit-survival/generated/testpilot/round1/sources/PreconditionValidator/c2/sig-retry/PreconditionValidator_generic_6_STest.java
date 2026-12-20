package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_generic_6_STest {

    /**
     * Minimal {@link ContextAware} implementation required for constructing
     * {@link PreconditionValidator}. All methods are no‑ops because the test
     * only verifies the fluent API and the internal state set by {@code generic()}.
     */
    private static class DummyContextAware implements ContextAware {
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public Context getContext() { return null; }
        @Override public void setContext(Context context) {}
    }

    @Test
    public void testGeneric() throws Exception {
        // Arrange – create the objects required by the constructor
        ContextAware contextAware = new DummyContextAware();
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext();
        String elementName = "testElement";
        Attributes attributes = new AttributesImpl(); // empty attribute list

        // Create a fresh validator instance using the proper constructor
        PreconditionValidator validator = new PreconditionValidator(
                contextAware,
                interpretationContext,
                elementName,
                attributes
        );

        // Act – invoke the method under test
        PreconditionValidator returned = validator.generic("myAttribute");

        // Assert – the method should return the same instance (fluent API)
        assertSame("generic should return the same validator instance", validator, returned);

        // Verify that the internal attribute name was set correctly.
        // The field is private, so we use reflection.
        Field attributeNameField = PreconditionValidator.class.getDeclaredField("attributeName");
        attributeNameField.setAccessible(true);
        Object fieldValue = attributeNameField.get(returned);
        assertEquals("attributeName field should be set to the supplied value",
                "myAttribute", fieldValue);
    }
}
