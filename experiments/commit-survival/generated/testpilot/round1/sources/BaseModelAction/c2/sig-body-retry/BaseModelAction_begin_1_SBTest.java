package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.LocationInfo;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BaseModelAction_begin_1_SBTest {

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        String elementName = "testElement";
        Attributes attrs = Mockito.mock(Attributes.class);
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        Model parentModel = Mockito.mock(Model.class);
        Model childModel = Mockito.mock(Model.class);

        // context reports that a parent model is already on the stack
        Mockito.when(ctx.isModelStackEmpty()).thenReturn(false);
        Mockito.when(ctx.peekModel()).thenReturn(parentModel);

        // make the static line‑number helper return a deterministic value
        LocationInfo locInfo = Mockito.mock(LocationInfo.class);
        Mockito.when(locInfo.getLineNumber()).thenReturn(123);
        Mockito.when(ctx.getLocationInfo()).thenReturn(locInfo);

        // concrete action that supplies the needed abstract behaviour
        TestableBaseModelAction action = new TestableBaseModelAction(childModel);

        // ----- act -----------------------------------------------------------
        action.begin(ctx, elementName, attrs);

        // ----- assert --------------------------------------------------------
        // child model should receive the tag name and line number
        Mockito.verify(childModel).setTag(elementName);
        Mockito.verify(childModel).setLineNumber(123);

        // the child model must be pushed onto the context stack
        Mockito.verify(ctx).pushModel(childModel);

        // internal fields must be set correctly
        java.lang.reflect.Field currentField = BaseModelAction.class.getDeclaredField("currentModel");
        currentField.setAccessible(true);
        Object currentValue = currentField.get(action);
        assertSame("currentModel should be the child model", childModel, currentValue);

        java.lang.reflect.Field parentField = BaseModelAction.class.getDeclaredField("parentModel");
        parentField.setAccessible(true);
        Object parentValue = parentField.get(action);
        assertSame("parentModel should be the peeked parent model", parentModel, parentValue);

        java.lang.reflect.Field errorField = BaseModelAction.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        assertFalse("inError must be false after successful begin", (Boolean) errorField.get(action));
    }

    /**
     * Minimal concrete subclass of {@link BaseModelAction} that provides
     * deterministic implementations of the abstract methods required for the test.
     */
    private static class TestableBaseModelAction extends BaseModelAction {
        private final Model modelToReturn;

        TestableBaseModelAction(Model modelToReturn) {
            this.modelToReturn = modelToReturn;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            // always succeed for this test
            return true;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            // return the pre‑created mock model
            return modelToReturn;
        }

        // No override of getLineNumber – the static method in Action is used.
    }
}
