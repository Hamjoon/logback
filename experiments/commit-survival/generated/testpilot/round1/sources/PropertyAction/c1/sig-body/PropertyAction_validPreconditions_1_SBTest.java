package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;

public class PropertyAction_validPreconditions_1_SBTest {

    /**
     * Tests that {@link PropertyAction#validPreconditions} always returns {@code true}
     * and that it emits a deprecation warning when the element name is
     * {@code "substitutionProperty"}.
     */
    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Arrange – a testable subclass that captures calls to addWarn()
        // --------------------------------------------------------------------
        class TestablePropertyAction extends PropertyAction {
            String warnedMessage = null;

            @Override
            protected void addWarn(String msg) {
                // capture the warning instead of delegating to the real logger
                warnedMessage = msg;
            }

            // expose the protected method for testing
            boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                            String localName,
                                            Attributes attrs) {
                return super.validPreconditions(ctx, localName, attrs);
            }
        }

        TestablePropertyAction action = new TestablePropertyAction();

        // --------------------------------------------------------------------
        // Act – invoke with the deprecated element name
        // --------------------------------------------------------------------
        boolean resultDeprecated = action.callValidPreconditions(
                null,                     // interpretation context (not used)
                "substitutionProperty",   // localName that triggers the warning
                null                      // attributes (not used)
        );

        // --------------------------------------------------------------------
        // Assert – method returns true and warning is recorded
        // --------------------------------------------------------------------
        assertTrue("validPreconditions should return true for any input", resultDeprecated);
        assertNotNull("A deprecation warning should have been recorded", action.warnedMessage);
        assertEquals("[substitutionProperty] element has been deprecated. Please use the [variable] element instead.",
                action.warnedMessage);

        // --------------------------------------------------------------------
        // Act – invoke with a normal element name (no warning expected)
        // --------------------------------------------------------------------
        action.warnedMessage = null; // reset
        boolean resultNormal = action.callValidPreconditions(
                null,
                "variable",   // any name other than "substitutionProperty"
                null
        );

        // --------------------------------------------------------------------
        // Assert – still returns true and no warning is emitted
        // --------------------------------------------------------------------
        assertTrue("validPreconditions should return true for any input", resultNormal);
        assertNull("No warning should be emitted for non‑deprecated element names", action.warnedMessage);
    }
}
