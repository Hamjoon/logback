package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link PropertyAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class PropertyAction_validPreconditions_1_SBTest {

    /**
     * Verifies that {@code validPreconditions} always returns {@code true} and that it emits a
     * deprecation warning only when the element name is {@code "substitutionProperty"}.
     */
    @Test
    public void testValidPreconditions() {
        // Arrange – a test‑double that captures calls to addWarn
        class TestablePropertyAction extends PropertyAction {
            String warnedMessage = null;

            @Override
            public void addWarn(String msg) {   // changed to public to match ContextAware contract
                warnedMessage = msg;
            }

            boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                             String localName,
                                             Attributes attrs) {
                return super.validPreconditions(ctx, localName, attrs);
            }
        }

        TestablePropertyAction action = new TestablePropertyAction();

        // Use Mockito to create dummy arguments – they are not consulted by the method.
        SaxEventInterpretationContext dummyContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes dummyAttributes = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1. When the element name is "substitutionProperty" a warning must be recorded.
        // -----------------------------------------------------------------
        boolean result1 = action.invokeValidPreconditions(dummyContext,
                                                          "substitutionProperty",
                                                          dummyAttributes);
        assertTrue("validPreconditions should return true for any input", result1);
        assertThat("A deprecation warning should be emitted for 'substitutionProperty'",
                   action.warnedMessage,
                   containsString("[substitutionProperty] element has been deprecated"));

        // -----------------------------------------------------------------
        // 2. For any other element name no warning should be emitted.
        // -----------------------------------------------------------------
        // Reset the captured warning.
        action.warnedMessage = null;

        boolean result2 = action.invokeValidPreconditions(dummyContext,
                                                          "variable",
                                                          dummyAttributes);
        assertTrue("validPreconditions should still return true for non‑deprecated elements", result2);
        assertNull("No warning should be emitted for element names other than 'substitutionProperty'",
                   action.warnedMessage);
    }
}
