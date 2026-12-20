package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SaxEventInterpretationContext#pushModel(Model)} and {@link SaxEventInterpretationContext#popModel()}.
 * The original test failed because {@link SaxEventInterpretationContext} requires a {@link SaxEventInterpreter}
 * instance in addition to a {@link Context}.  A mock {@code SaxEventInterpreter} is now supplied.
 */
public class SaxEventInterpretationContext_pushModel_3_SBTest {

    @Test
    public void testPushModel() {
        // Arrange: create a minimal Context and a mock SaxEventInterpreter
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, interpreter);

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
