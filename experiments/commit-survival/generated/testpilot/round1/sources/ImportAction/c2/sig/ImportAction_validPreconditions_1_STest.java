package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Create a concrete subclass that exposes the protected method
        ImportAction action = new ImportAction() {
            @Override
            public boolean validPreconditions(SaxEventInterpretationContext intercon,
                                              String name,
                                              Attributes attributes) {
                return super.validPreconditions(intercon, name, attributes);
            }
        };

        // Mock the required collaborators
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // 1. Element name is not "import" → should be false
        assertFalse("Precondition should fail for wrong element name",
                action.validPreconditions(ctx, "wrongName", attrs));

        // 2. Correct element name but missing required "resource" attribute → should be false
        Mockito.when(attrs.getValue("resource")).thenReturn(null);
        assertFalse("Precondition should fail when 'resource' attribute is missing",
                action.validPreconditions(ctx, "import", attrs));

        // 3. Correct element name and present "resource" attribute → should be true
        Mockito.when(attrs.getValue("resource")).thenReturn("someFile.xml");
        assertTrue("Precondition should succeed when element name is 'import' and 'resource' is provided",
                action.validPreconditions(ctx, "import", attrs));
    }
}
