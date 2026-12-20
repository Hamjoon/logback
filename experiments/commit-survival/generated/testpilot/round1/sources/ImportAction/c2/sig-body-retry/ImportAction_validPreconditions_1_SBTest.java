package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link ImportAction}.
 * The test lives in the same package, therefore it can invoke the protected method
 * directly. Two scenarios are covered in a single {@code @Test} method:
 * <ul>
 *   <li>When a valid {@code class} attribute is supplied (a class that exists and
 *       implements {@link ch.qos.logback.core.model.Model}), the method must return {@code true}.</li>
 *   <li>When an invalid {@code class} attribute is supplied (non‑existent class name),
 *       the method must return {@code false}.</li>
 * </ul>
 *
 * <p>Note: a fresh {@link ImportAction} instance is used for each scenario because
 * {@code ImportAction} caches the loaded class internally after a successful
 * pre‑condition check. Re‑using the same instance would cause the second check
 * to succeed erroneously.</p>
 */
public class ImportAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // 1) Valid class attribute – should pass the pre‑condition check.
        // -----------------------------------------------------------------
        ImportAction validAction = new ImportAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        AttributesImpl validAttrs = new AttributesImpl();
        // The fully‑qualified name of a real class that implements Model.
        validAttrs.addAttribute("", "", "class", "CDATA",
                "ch.qos.logback.core.model.ImportModel");

        boolean validResult = validAction.validPreconditions(ctx, "import", validAttrs);
        assertTrue("validPreconditions should return true for a valid class attribute", validResult);

        // -----------------------------------------------------------------
        // 2) Invalid class attribute – should fail the pre‑condition check.
        // -----------------------------------------------------------------
        ImportAction invalidAction = new ImportAction(); // new instance!
        AttributesImpl invalidAttrs = new AttributesImpl();
        // A class name that does not exist on the classpath.
        invalidAttrs.addAttribute("", "", "class", "CDATA",
                "non.existent.FakeModel");

        boolean invalidResult = invalidAction.validPreconditions(ctx, "import", invalidAttrs);
        assertFalse("validPreconditions should return false for an invalid class attribute", invalidResult);
    }
}
