package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertSame;

/**
 * Tests {@link GenericXMLConfigurator#buildModelFromSaxEventList(List)}.
 *
 * The test replaces the internal {@code SaxEventInterpreter} with a mock that
 * returns a pre‑created {@link Model} when {@code peekModel()} is invoked.
 * This isolates the method from the complex XML parsing machinery and
 * verifies that the method correctly returns the model produced by the
 * interpreter.
 */
public class GenericXMLConfigurator_buildModelFromSaxEventList_14_SBTest {

    @Test
    public void testBuildModelFromSaxEventList() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a configurator and replace its internal interpreter
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = Mockito.spy(new GenericXMLConfigurator() {
            // GenericXMLConfigurator is abstract; provide a no‑op implementation.
            @Override
            public void addInstanceRules(RuleStore ruleStore) {
                // No rules needed for this unit test.
            }
        });

        // Minimal context and rule store – not used because we stub the interpreter
        configurator.setContext(new ContextBase());
        configurator.setRuleStore(new SimpleRuleStore(configurator.getContext()));

        // The model we expect to be returned
        Model expectedModel = new Model();

        // Mock the interpretation context to return the expected model
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockInterpretationContext.peekModel()).thenReturn(expectedModel);

        // Mock the interpreter to return the mocked interpretation context
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);

        // Stub buildSaxEventInterpreter(...) so that it injects our mock interpreter
        Mockito.doAnswer(invocation -> {
            // Use reflection to set the private field 'saxEventInterpreter'
            Field field = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
            field.setAccessible(true);
            field.set(configurator, mockInterpreter);
            return null; // void method
        }).when(configurator).buildSaxEventInterpreter(Mockito.anyList());

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        List<SaxEvent> emptyEventList = Collections.emptyList(); // empty list of SaxEvent
        Model actualModel = configurator.buildModelFromSaxEventList(emptyEventList);

        // -----------------------------------------------------------------
        // Assert – the returned model must be the one supplied by the mock
        // -----------------------------------------------------------------
        assertSame(
                "The model returned by buildModelFromSaxEventList should be the one from the interpreter",
                expectedModel,
                actualModel);
    }
}
