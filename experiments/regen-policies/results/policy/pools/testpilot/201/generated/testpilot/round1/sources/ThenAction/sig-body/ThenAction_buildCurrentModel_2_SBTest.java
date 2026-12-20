package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ThenAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create mocks for the parameters required by the protected method
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // ThenAction can be instantiated directly; the method is protected but
        // accessible because this test resides in the same package.
        ThenAction action = new ThenAction();

        // Act: invoke the method twice to also verify that a fresh instance is created each call
        Model model1 = action.buildCurrentModel(ctx, "testName", attrs);
        Model model2 = action.buildCurrentModel(ctx, "testName", attrs);

        // Assert: the returned model must be a non‑null ThenModel and a new object each time
        assertNotNull("First model should not be null", model1);
        assertNotNull("Second model should not be null", model2);
        assertThat("First model should be an instance of ThenModel", model1, instanceOf(ThenModel.class));
        assertThat("Second model should be an instance of ThenModel", model2, instanceOf(ThenModel.class));
        assertNotSame("Each call should return a distinct ThenModel instance", model1, model2);
    }
}
