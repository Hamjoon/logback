package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link ModelInterpretationContext#popModel()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The method returns the most recently pushed {@link Model} (LIFO order).</li>
 *   <li>The internal stack size is reduced after each pop.</li>
 *   <li>Popping an empty stack returns {@code null} rather than throwing.</li>
 * </ul>
 */
public class ModelInterpretationContext_popModel_8_STest {

    @Test
    public void testPopModel() {
        // -----------------------------------------------------------------
        // Arrange – create a fresh context and two mock Model instances.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(new ContextBase());               // initialise the ContextAwareBase part

        Model firstModel = Mockito.mock(Model.class);
        Model secondModel = Mockito.mock(Model.class);

        // Push the models onto the internal stack (LIFO semantics).
        mic.pushModel(firstModel);
        mic.pushModel(secondModel);

        // -----------------------------------------------------------------
        // Act – pop the models one by one.
        // -----------------------------------------------------------------
        Model poppedFirst = mic.popModel();   // should be secondModel
        Model poppedSecond = mic.popModel();  // should be firstModel
        Model poppedThird = mic.popModel();   // stack is empty → null

        // -----------------------------------------------------------------
        // Assert – verify correct return values and stack behaviour.
        // -----------------------------------------------------------------
        assertSame("popModel must return the most recently pushed model", secondModel, poppedFirst);
        assertSame("popModel must then return the previously pushed model", firstModel, poppedSecond);
        assertNull("popModel on an empty stack should return null", poppedThird);
    }
}
