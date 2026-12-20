package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ScanException;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperty_19_STest {

    @Test
    public void testAddSubstitutionProperty() throws ScanException {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add a substitution property
        String key = "myTestKey";
        String value = "myTestValue";
        mic.addSubstitutionProperty(key, value);

        // Assert: the property can be used for variable substitution via OptionHelper
        String pattern = "${" + key + "}";
        String substituted = OptionHelper.substVars(pattern, (PropertyContainer) mic);
        assertEquals("The substituted value should match the one added via addSubstitutionProperty",
                value, substituted);
    }
}
