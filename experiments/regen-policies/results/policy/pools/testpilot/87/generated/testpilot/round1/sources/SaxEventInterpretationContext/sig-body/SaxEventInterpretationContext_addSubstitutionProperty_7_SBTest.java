package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class SaxEventInterpretationContext_addSubstitutionProperty_7_SBTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(mockContext, mockModel);

        // Act: add a substitution property
        String key = "myTestKey";
        String value = "myTestValue";
        interpretationContext.addSubstitutionProperty(key, value);

        // Assert: the property can be retrieved via the PropertyContainer contract
        String retrieved = ((PropertyContainer) interpretationContext).getProperty(key);
        assertEquals("The value retrieved from the substitution properties should match the one added.", value, retrieved);
    }
}
