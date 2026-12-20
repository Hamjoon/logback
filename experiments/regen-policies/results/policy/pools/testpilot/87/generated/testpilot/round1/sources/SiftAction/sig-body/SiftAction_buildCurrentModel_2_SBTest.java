package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class SiftAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action and mock dependencies
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act: invoke the protected method (accessible because test is in the same package)
        Model firstModel = action.buildCurrentModel(ctx, "sift", attrs);
        Model secondModel = action.buildCurrentModel(ctx, "sift", attrs);

        // Assert: the method returns a non‑null SiftModel each time and creates a new instance
        assertNotNull("The returned model should not be null", firstModel);
        assertTrue("The returned model should be an instance of SiftModel",
                firstModel instanceof SiftModel);
        assertEquals("The class of the returned model should be exactly SiftModel",
                SiftModel.class, firstModel.getClass());

        assertNotNull("The second returned model should also not be null", secondModel);
        assertTrue("The second returned model should be an instance of SiftModel",
                secondModel instanceof SiftModel);
        assertNotSame("Each call should produce a distinct SiftModel instance", firstModel, secondModel);
    }
}
