package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ThenAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create the action and mock the required parameters
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String dummyName = "dummy";

        // Act: invoke the protected method (accessible because the test is in the same package)
        Model result = action.buildCurrentModel(ctx, dummyName, attrs);

        // Assert: the method should return a non‑null ThenModel instance
        assertNotNull("The returned model should not be null", result);
        assertTrue("The returned model should be an instance of ThenModel",
                result instanceof ThenModel);
    }
}
