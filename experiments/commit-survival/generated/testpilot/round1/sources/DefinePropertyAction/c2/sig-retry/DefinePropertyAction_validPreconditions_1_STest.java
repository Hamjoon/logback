package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DefinePropertyAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class DefinePropertyAction_validPreconditions_1_STest {

    /**
     * Exposes the protected {@code validPreconditions} method for testing.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsWithValue = Mockito.mock(Attributes.class);
        Attributes attrsWithoutValue = Mockito.mock(Attributes.class);

        // Mock attribute retrieval for the case where both name and value are present
        Mockito.when(attrsWithValue.getValue("name")).thenReturn("myProp");
        Mockito.when(attrsWithValue.getValue("value")).thenReturn("someValue");

        // Mock attribute retrieval for the case where the value attribute is missing
        Mockito.when(attrsWithoutValue.getValue("name")).thenReturn("myProp");
        Mockito.when(attrsWithoutValue.getValue("value")).thenReturn(null);

        // 1. Both name and value are present → should be true
        boolean resultAllPresent = action.callValidPreconditions(ic, "define", attrsWithValue);
        assertThat("validPreconditions should return true when name and value are supplied",
                resultAllPresent, is(true));

        // 2. Name attribute is missing → should be false
        // Simulate missing "name" attribute by returning null for it
        Mockito.when(attrsWithValue.getValue("name")).thenReturn(null);
        boolean resultNameMissing = action.callValidPreconditions(ic, "define", attrsWithValue);
        assertThat("validPreconditions should return false when name attribute is missing",
                resultNameMissing, is(false));

        // 3. Value attribute is missing → should be false
        boolean resultValueMissing = action.callValidPreconditions(ic, "define", attrsWithoutValue);
        assertThat("validPreconditions should return false when value attribute is missing",
                resultValueMissing, is(false));
    }
}
