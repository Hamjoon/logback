package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#addSubstitutionProperty(String, String)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The constructor of {@code SaxEventInterpretationContext} expects a {@code SaxEventInterpreter},
 *       not a {@code Model}.</li>
 *   <li>The class does not expose a {@code getSubstitutionProperty(String)} method; the
 *       substitution properties are accessible via {@code getCopyOfPropertyMap()}.</li>
 * </ul>
 * This fixed version uses a mock {@code SaxEventInterpreter} and validates the behaviour
 * through the public {@code getCopyOfPropertyMap()} accessor.
 */
public class SaxEventInterpretationContext_addSubstitutionProperty_7_STest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create mocks required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context under test
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act: add a substitution property
        ic.addSubstitutionProperty("myKey", "myValue");

        // Assert: the property can be retrieved via the public map accessor
        String retrieved = ic.getCopyOfPropertyMap().get("myKey");
        assertThat("The value retrieved should match the one added", retrieved, is("myValue"));

        // Act: add another value for the same key (should replace the previous one)
        ic.addSubstitutionProperty("myKey", "newValue");

        // Assert: the new value replaces the old one
        String replaced = ic.getCopyOfPropertyMap().get("myKey");
        assertThat("The value should be replaced by the new one", replaced, is("newValue"));

        // Act & Assert: adding a null key should be ignored (no exception, property not stored)
        ic.addSubstitutionProperty(null, "nullKeyValue");
        assertFalse("A null key must not create an entry",
                ic.getCopyOfPropertyMap().containsKey(null));

        // Act & Assert: adding a null value should store a null (allowed by the implementation)
        ic.addSubstitutionProperty("nullValueKey", null);
        assertTrue("The map must contain the key even if the value is null",
                ic.getCopyOfPropertyMap().containsKey("nullValueKey"));
        assertNull("The value for a key added with null should be null",
                ic.getCopyOfPropertyMap().get("nullValueKey"));
    }
}
