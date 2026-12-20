package ch.qos.logback.core.joran.action;

// ch.qos.logback.core.joran.action.ImportAction
// protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes)

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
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
        // Mocks required by the method under test
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        TestableImportAction action = new TestableImportAction();

        // -----------------------------------------------------------------
        // 1. Happy path – correct element name and required attribute present
        // -----------------------------------------------------------------
        Mockito.when(mockAttributes.getValue("resource")).thenReturn("someFile.xml");
        boolean resultHappy = action.callValidPreconditions(mockContext, "import", mockAttributes);
        assertTrue("validPreconditions should return true when element name is 'import' and 'resource' attribute is present", resultHappy);

        // -----------------------------------------------------------------
        // 2. Missing required attribute – should fail
        // -----------------------------------------------------------------
        Mockito.when(mockAttributes.getValue("resource")).thenReturn(null);
        boolean resultMissingAttr = action.callValidPreconditions(mockContext, "import", mockAttributes);
        assertFalse("validPreconditions should return false when 'resource' attribute is missing", resultMissingAttr);

        // -----------------------------------------------------------------
        // 3. Wrong element name – should fail even if attribute is present
        // -----------------------------------------------------------------
        Mockito.when(mockAttributes.getValue("resource")).thenReturn("someFile.xml");
        boolean resultWrongName = action.callValidPreconditions(mockContext, "wrongElement", mockAttributes);
        assertFalse("validPreconditions should return false when element name is not 'import'", resultWrongName);
    }
}
