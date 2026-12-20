package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_STest {

    // Subclass that exposes the protected method for testing
    private static class TestImportAction extends ImportAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestImportAction action = new TestImportAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Happy‑path: correct element name and required "resource" attribute present
        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("someFile.xml");

        // Act & Assert – should be true
        assertTrue("validPreconditions should return true when name is 'import' and resource attribute is present",
                action.callValidPreconditions(ctx, "import", attrsWithResource));

        // Failure case 1: missing required "resource" attribute
        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);
        assertFalse("validPreconditions should return false when resource attribute is missing",
                action.callValidPreconditions(ctx, "import", attrsWithoutResource));

        // Failure case 2: wrong element name
        assertFalse("validPreconditions should return false when element name is not 'import'",
                action.callValidPreconditions(ctx, "wrongName", attrsWithResource));
    }
}
