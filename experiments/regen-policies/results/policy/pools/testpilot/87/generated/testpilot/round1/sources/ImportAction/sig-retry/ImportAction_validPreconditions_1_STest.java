package ch.qos.logback.core.joran.action;

// ch.qos.logback.core.joran.action.ImportAction
// protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes)

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_STest {

    /**
     * A thin wrapper that makes the protected {@code validPreconditions} method
     * accessible for testing.
     */
    private static class TestableImportAction extends ImportAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // 1. Happy path – correct element name and required attribute present
        // -----------------------------------------------------------------
        // Use a real SaxEventInterpretationContext (the method does not need a
        // fully‑populated context, but it must not be a Mockito mock because the
        // implementation accesses methods on the context object).
        LoggerContext loggerContext = new LoggerContext();
        InterpretationContext ic = new InterpretationContext(loggerContext);
        SaxEventInterpretationContext realContext = new SaxEventInterpretationContext(ic);

        // Mock only the Attributes object – this is safe because the method only
        // calls getValue("resource").
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getValue("resource")).thenReturn("someFile.xml");

        TestableImportAction action = new TestableImportAction();

        boolean resultHappy = action.callValidPreconditions(realContext, "import", mockAttributes);
        assertTrue("validPreconditions should return true when element name is 'import' and 'resource' attribute is present", resultHappy);

        // -----------------------------------------------------------------
        // 2. Missing required attribute – should fail
        // -----------------------------------------------------------------
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);
        boolean resultMissingAttr = action.callValidPreconditions(realContext, "import", mockAttributes);
        assertFalse("validPreconditions should return false when 'resource' attribute is missing", resultMissingAttr);

        // -----------------------------------------------------------------
        // 3. Wrong element name – should fail even if attribute is present
        // -----------------------------------------------------------------
        Mockito.when(mockAttributes.getValue("resource")).thenReturn("someFile.xml");
        boolean resultWrongName = action.callValidPreconditions(realContext, "wrongElement", mockAttributes);
        assertFalse("validPreconditions should return false when element name is not 'import'", resultWrongName);
    }
}
