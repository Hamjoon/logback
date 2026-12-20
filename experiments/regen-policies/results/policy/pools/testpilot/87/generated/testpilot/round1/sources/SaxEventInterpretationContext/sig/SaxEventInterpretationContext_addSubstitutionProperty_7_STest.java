package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class SaxEventInterpretationContext_addSubstitutionProperty_7_STest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a mock Context and Model required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Create the interpretation context under test
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockModel);

        // Act: add a substitution property
        ic.addSubstitutionProperty("myKey", "myValue");

        // Assert: the property can be retrieved via the public getter
        String retrieved = ic.getSubstitutionProperty("myKey");
        assertThat("The value retrieved should match the one added", retrieved, is("myValue"));

        // Act: add another value for the same key (should replace the previous one)
        ic.addSubstitutionProperty("myKey", "newValue");

        // Assert: the new value replaces the old one
        String replaced = ic.getSubstitutionProperty("myKey");
        assertThat("The value should be replaced by the new one", replaced, is("newValue"));

        // Act & Assert: adding a null key should be ignored (no exception, property not stored)
        ic.addSubstitutionProperty(null, "nullKeyValue");
        assertNull("A null key must not create an entry", ic.getSubstitutionProperty(null));

        // Act & Assert: adding a null value should store a null (allowed by the implementation)
        ic.addSubstitutionProperty("nullValueKey", null);
        assertNull("The value for a key added with null should be null", ic.getSubstitutionProperty("nullValueKey"));
    }
}
