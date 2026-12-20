package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ElseAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action and mock dependencies
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act: invoke the protected method (package‑private access is allowed)
        Model firstModel = action.buildCurrentModel(ctx, "else", attrs);
        Model secondModel = action.buildCurrentModel(ctx, "else", attrs);

        // Assert: a non‑null ElseModel is returned each time and distinct instances are created
        assertNotNull("The returned model should not be null", firstModel);
        assertTrue("The returned model should be an instance of ElseModel",
                firstModel instanceof ElseModel);

        assertNotNull("The second returned model should not be null", secondModel);
        assertTrue("The second returned model should be an instance of ElseModel",
                secondModel instanceof ElseModel);

        assertNotSame("Each call should produce a new ElseModel instance", firstModel, secondModel);
    }
}
