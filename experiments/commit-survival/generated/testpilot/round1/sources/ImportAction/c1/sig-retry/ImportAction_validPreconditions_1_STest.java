package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.net.URL;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_STest {

    // Subclass that exposes the protected method for testing
    private static class TestImportAction extends ImportAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() throws Exception {
        // Arrange
        TestImportAction action = new TestImportAction();

        // Mock the SaxEventInterpretationContext and its nested InterpretationContext
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Mockito.when(ctx.getInterpretationContext()).thenReturn(ic);

        // Happy‑path: correct element name and required "resource" attribute present
        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("someFile.xml");
        // Simulate that the resource can be resolved (ImportAction checks this)
        URL dummyUrl = new URL("file:/tmp/someFile.xml");
        Mockito.when(ic.getResource("someFile.xml")).thenReturn(dummyUrl);

        // Act & Assert – should be true
        assertTrue(
                "validPreconditions should return true when name is 'import' and resource attribute is present",
                action.callValidPreconditions(ctx, "import", attrsWithResource));

        // Failure case 1: missing required \"resource\" attribute
        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);
        assertFalse(
                "validPreconditions should return false when resource attribute is missing",
                action.callValidPreconditions(ctx, "import", attrsWithoutResource));

        // Failure case 2: wrong element name
        assertFalse(
                "validPreconditions should return false when element name is not 'import'",
                action.callValidPreconditions(ctx, "wrongName", attrsWithResource));
    }
}
