package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_SBTest {

    /**
     * Tests the protected {@code validPreconditions} method of {@link ImportAction}.
     * <p>
     * The method delegates to {@code PreconditionValidator.validateClassAttribute()} and
     * returns the validator's {@code isValid()} result.  We verify both the
     * {@code true} and {@code false} outcomes by supplying an {@link Attributes}
     * mock that either contains a valid {@code class} attribute or omits it.
     * </p>
     */
    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Arrange – a minimal subclass that exposes the protected method.
        // --------------------------------------------------------------------
        class TestImportAction extends ImportAction {
            boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                            String name,
                                            Attributes attrs) {
                return super.validPreconditions(ctx, name, attrs);
            }
        }

        TestImportAction action = new TestImportAction();

        // --------------------------------------------------------------------
        // Arrange – common mocks.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsWithClass = Mockito.mock(Attributes.class);
        Attributes attrsWithoutClass = Mockito.mock(Attributes.class);

        // The validator checks the value of the "class" attribute.
        // Return a loadable class name for the positive case.
        Mockito.when(attrsWithClass.getValue("class")).thenReturn("java.lang.String");
        // Return null for the negative case (attribute missing).
        Mockito.when(attrsWithoutClass.getValue("class")).thenReturn(null);

        // --------------------------------------------------------------------
        // Act & Assert – valid pre‑conditions (should be true).
        // --------------------------------------------------------------------
        boolean resultValid = action.callValidPreconditions(ctx, "import", attrsWithClass);
        assertTrue("validPreconditions should return true when a loadable class attribute is present",
                resultValid);

        // --------------------------------------------------------------------
        // Act & Assert – invalid pre‑conditions (should be false).
        // --------------------------------------------------------------------
        boolean resultInvalid = action.callValidPreconditions(ctx, "import", attrsWithoutClass);
        assertFalse("validPreconditions should return false when the class attribute is missing",
                resultInvalid);
    }
}
