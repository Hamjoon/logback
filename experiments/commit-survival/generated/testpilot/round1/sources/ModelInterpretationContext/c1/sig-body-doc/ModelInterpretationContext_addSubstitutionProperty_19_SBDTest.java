package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_19_SBDTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert: null key should be ignored
        mic.addSubstitutionProperty(null, "someValue");
        assertThat("Property map should not contain a null key", mic.getProperty(null), Matchers.nullValue());

        // Act & Assert: null value should be ignored
        mic.addSubstitutionProperty("nullValueKey", null);
        assertThat("Property with null value should not be added", mic.getProperty("nullValueKey"), Matchers.nullValue());

        // Act: add a property with surrounding whitespace
        mic.addSubstitutionProperty("trimKey", "   trimmedValue   ");

        // Assert: value is stored without leading/trailing spaces
        assertThat("Value should be trimmed", mic.getProperty("trimKey"), Matchers.equalTo("trimmedValue"));

        // Act: overwrite the same key with a new value
        mic.addSubstitutionProperty("trimKey", "newValue");

        // Assert: new value replaces the old one
        assertThat("Existing property should be overwritten", mic.getProperty("trimKey"), Matchers.equalTo("newValue"));
    }
}
