package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SaxEventInterpretationContext_pushModel_3_SBTest {

    @Test
    public void testPushModel() {
        // Arrange: create a minimal Context and the interpretation context under test
        Context context = new ContextBase();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context);

        // Create two distinct mock Model instances
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);

        // Act: push the models onto the internal stack
        ic.pushModel(model1);
        ic.pushModel(model2);

        // Assert: popping should return the models in LIFO order
        Model popped2 = ic.popModel();
        Model popped1 = ic.popModel();

        assertSame("The last pushed model should be popped first", model2, popped2);
        assertSame("The first pushed model should be popped second", model1, popped1);
    }
}
