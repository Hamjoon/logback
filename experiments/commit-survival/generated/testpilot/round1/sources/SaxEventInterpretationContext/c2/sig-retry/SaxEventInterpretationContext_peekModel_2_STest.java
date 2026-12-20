package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_STest {

    @Test
    public void testPeekModel() {
        // Arrange: create a context and the interpretation context under test
        ContextBase context = new ContextBase();
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, mockInterpreter);

        // Initially the model stack is empty, so peekModel should return null
        assertThat("peekModel on empty stack should be null", ic.peekModel(), is(nullValue()));

        // Create a mock Model and push it onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Act: peek the model without removing it
        Model peeked = ic.peekModel();

        // Assert: the peeked model is the same instance that was pushed
        assertThat("peekModel should return the model that was pushed", peeked, sameInstance(mockModel));

        // The stack must remain unchanged; a subsequent pop should return the same model
        Model popped = ic.popModel();
        assertThat("popModel after peekModel should still return the same model", popped, sameInstance(mockModel));

        // After popping, the stack is empty again
        assertThat("peekModel after popping the only model should be null", ic.peekModel(), is(nullValue()));
    }
}
