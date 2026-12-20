package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.net.URL;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() throws Exception {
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
        // Stub the whole resource‑lookup chain that ImportAction uses internally.
        Mockito.when(attrs.getValue("resource")).thenReturn("someFile.xml");

        // Mock the chain: ctx -> InterpretationContext -> Context -> URL
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Context logbackContext = Mockito.mock(Context.class);
        URL dummyUrl = new URL("file:/tmp/someFile.xml");

        Mockito.when(ctx.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getContext()).thenReturn(logbackContext);
        Mockito.when(logbackContext.getResource("someFile.xml")).thenReturn(dummyUrl);

        assertTrue("Precondition should succeed when element name is 'import' and 'resource' is provided",
                action.validPreconditions(ctx, "import", attrs));
    }
}
