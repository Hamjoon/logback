package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_SBDTest {

    @Test
    public void testPeekModel() {
        // Arrange: create mocks for Context and SaxEventInterpreter and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initially the model stack is empty → peekModel should return null
        assertThat("peekModel on empty stack should be null", ic.peekModel(), Matchers.nullValue());

        // Push first model and verify it becomes the top of the stack
        Model firstModel = Mockito.mock(Model.class);
        ic.pushModel(firstModel);
        assertThat("peekModel should return the only model on the stack", ic.peekModel(),
                Matchers.sameInstance(firstModel));

        // Push second model and verify peekModel now returns the new top
        Model secondModel = Mockito.mock(Model.class);
        ic.pushModel(secondModel);
        assertThat("peekModel should return the most recently pushed model", ic.peekModel(),
                Matchers.sameInstance(secondModel));

        // Clean‑up: pop models to ensure the stack behaves as expected (optional)
        ic.popModel(); // removes secondModel
        assertThat("After popping, peekModel should return the first model again", ic.peekModel(),
                Matchers.sameInstance(firstModel));

        ic.popModel(); // removes firstModel
        assertThat("After popping all, peekModel should be null again", ic.peekModel(),
                Matchers.nullValue());
    }
}
