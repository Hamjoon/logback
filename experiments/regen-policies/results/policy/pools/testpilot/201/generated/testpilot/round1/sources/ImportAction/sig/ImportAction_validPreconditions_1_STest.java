package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class ImportAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange – common mocks
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("someFile.xml");

        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);

        ImportAction action = new ImportAction();

        // Act & Assert – happy path: correct element name and resource attribute present
        assertTrue("validPreconditions should return true when name is 'import' and resource attribute is present",
                action.validPreconditions(ctx, "import", attrsWithResource));

        // Act & Assert – wrong element name: should be false regardless of attributes
        assertFalse("validPreconditions should return false when element name is not 'import'",
                action.validPreconditions(ctx, "notImport", attrsWithResource));

        // Act & Assert – missing resource attribute: should be false even if element name is correct
        assertFalse("validPreconditions should return false when 'resource' attribute is missing",
                action.validPreconditions(ctx, "import", attrsWithoutResource));
    }
}
