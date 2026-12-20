package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link EventEvaluatorAction}.
 * The method is exercised via a public wrapper defined in a concrete subclass.
 */
public class EventEvaluatorAction_buildCurrentModel_2_STest {

    /**
     * Concrete subclass that exposes the protected {@code buildCurrentModel} method
     * through a public wrapper.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        public Model invokeBuild(SaxEventInterpretationContext ctx,
                                 String name,
                                 Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Verifies that the model created by {@code buildCurrentModel} contains the
     * supplied element name and, when present, the {@code class} attribute.
     */
    @Test
    public void testBuildCurrentModel() {
        // -----------------------------------------------------------------
        // Arrange – create a subclass that exposes the protected method.
        // -----------------------------------------------------------------
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // -----------------------------------------------------------------
        // Case 1: attributes contain a "class" attribute.
        // -----------------------------------------------------------------
        Attributes attrsWithClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithClass.getValue("class")).thenReturn("com.example.MyEvaluator");

        Model modelWithClass = action.invokeBuild(ctx, "myEval", attrsWithClass);
        assertTrue("Returned model should be an EventEvaluatorModel", modelWithClass instanceof EventEvaluatorModel);
        EventEvaluatorModel evModelWithClass = (EventEvaluatorModel) modelWithClass;
        assertEquals("myEval", evModelWithClass.getName());
        assertEquals("com.example.MyEvaluator", evModelWithClass.getClassName());

        // -----------------------------------------------------------------
        // Case 2: attributes do NOT contain a "class" attribute.
        // -----------------------------------------------------------------
        Attributes attrsWithoutClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutClass.getValue("class")).thenReturn(null);

        Model modelWithoutClass = action.invokeBuild(ctx, "anotherEval", attrsWithoutClass);
        assertTrue("Returned model should be an EventEvaluatorModel", modelWithoutClass instanceof EventEvaluatorModel);
        EventEvaluatorModel evModelWithoutClass = (EventEvaluatorModel) modelWithoutClass;
        assertEquals("anotherEval", evModelWithoutClass.getName());
        assertNull("Class name should be null when the attribute is absent", evModelWithoutClass.getClassName());
    }
}
