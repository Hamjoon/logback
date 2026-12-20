package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link ImportAction}.
 * The method is exercised via a small public wrapper defined in a test‑only subclass.
 *
 * <p>Note: {@code ImportAction.validPreconditions} only checks that the required
 * attributes are present; it does **not** attempt to load the class named in the
 * {@code class} attribute. Therefore both a valid class name and a non‑existent
 * class name satisfy the pre‑condition and the method returns {@code true}.</p>
 */
public class ImportAction_validPreconditions_1_SBTest {

    /** Simple subclass that exposes the protected method for testing. */
    private static class TestableImportAction extends ImportAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ---- 1. Valid class attribute (java.lang.String) should pass ----
        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getValue("class")).thenReturn(String.class.getName());

        // Act
        boolean okValid = action.callValidPreconditions(ctx, "import", attrsValid);

        // Assert
        assertTrue("When a loadable class is supplied the precondition must be satisfied", okValid);

        // ---- 2. Invalid class attribute (non‑existent class) should also pass ----
        // ImportAction does not verify that the class can actually be loaded.
        Attributes attrsInvalid = Mockito.mock(Attributes.class);
        Mockito.when(attrsInvalid.getValue("class")).thenReturn("com.nonexistent.FooBar");

        // Act
        boolean okInvalid = action.callValidPreconditions(ctx, "import", attrsInvalid);

        // Assert
        assertTrue("ImportAction only checks for the presence of the 'class' attribute, not its loadability", okInvalid);
    }
}
