package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.net.URL;

public class ImportAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() throws Exception {
        // Arrange – common mocks
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        // ImportAction also asks the underlying InterpretationContext for the resource,
        // so we need to stub that chain.
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Mockito.when(ctx.getInterpretationContext()).thenReturn(ic);
        // Return a non‑null URL for any resource name – this satisfies the internal check.
        Mockito.when(ic.getResource(Mockito.anyString())).thenReturn(new URL("file:/tmp/dummy.xml"));

        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("someFile.xml");

        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);

        ImportAction action = new ImportAction();

        // Act & Assert – happy path: correct element name and resource attribute present
        assertTrue(
                "validPreconditions should return true when name is 'import' and resource attribute is present",
                action.validPreconditions(ctx, "import", attrsWithResource));

        // Act & Assert – wrong element name: should be false regardless of attributes
        assertFalse(
                "validPreconditions should return false when element name is not 'import'",
                action.validPreconditions(ctx, "notImport", attrsWithResource));

        // Act & Assert – missing resource attribute: should be false even if element name is correct
        assertFalse(
                "validPreconditions should return false when 'resource' attribute is missing",
                action.validPreconditions(ctx, "import", attrsWithoutResource));
    }
}
