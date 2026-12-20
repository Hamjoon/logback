package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BaseModelAction_end_4_SBTest {

    /**
     * A concrete subclass that exposes the protected state of {@link BaseModelAction}
     * and captures warning messages emitted via {@code addWarn}.
     */
    private static class TestableBaseModelAction extends BaseModelAction {
        final List<String> warnings = new ArrayList<>();

        void setInError(boolean inError) {
            this.inError = inError;
        }

        void setCurrentModel(Model currentModel) {
            this.currentModel = currentModel;
        }

        void setParentModel(Model parentModel) {
            this.parentModel = parentModel;
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ec, String name, Attributes attributes) {
            // For the purpose of these tests the actual model construction is irrelevant.
            return null;
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }
    }

    @Test
    public void testEnd() throws ActionException {
        // --------------------------------------------------------------------
        // Scenario 1: parentModel != null and the model on the stack matches currentModel
        // --------------------------------------------------------------------
        Model currentModel = mock(Model.class);
        Model parentModel = mock(Model.class);
        SaxEventInterpretationContext ctx1 = mock(SaxEventInterpretationContext.class);
        when(ctx1.peekModel()).thenReturn(currentModel);

        TestableBaseModelAction action1 = new TestableBaseModelAction();
        action1.setInError(false);
        action1.setCurrentModel(currentModel);
        action1.setParentModel(parentModel);

        action1.end(ctx1, "anyName");

        // verify that the parent received the sub‑model and the context popped the model
        InOrder inOrder1 = inOrder(parentModel, ctx1);
        inOrder1.verify(parentModel).addSubModel(currentModel);
        inOrder1.verify(ctx1).popModel();

        // no warnings should have been recorded
        assertTrue("No warnings expected when models match and parent is present",
                action1.warnings.isEmpty());

        // --------------------------------------------------------------------
        // Scenario 2: parentModel == null and the model on the stack matches currentModel
        // --------------------------------------------------------------------
        Model currentModel2 = mock(Model.class);
        SaxEventInterpretationContext ctx2 = mock(SaxEventInterpretationContext.class);
        when(ctx2.peekModel()).thenReturn(currentModel2);

        TestableBaseModelAction action2 = new TestableBaseModelAction();
        action2.setInError(false);
        action2.setCurrentModel(currentModel2);
        action2.setParentModel(null); // no parent

        action2.end(ctx2, "anyName");

        // verify that no interaction with a parent occurs and that the model is popped
        verifyNoInteractions(parentModel); // parentModel is not involved
        verify(ctx2).popModel();

        assertTrue("No warnings expected when models match and no parent",
                action2.warnings.isEmpty());

        // --------------------------------------------------------------------
        // Scenario 3: model on the stack differs from currentModel -> warnings emitted
        // --------------------------------------------------------------------
        Model currentModel3 = mock(Model.class);
        Model differentModel = mock(Model.class);
        SaxEventInterpretationContext ctx3 = mock(SaxEventInterpretationContext.class);
        when(ctx3.peekModel()).thenReturn(differentModel);

        TestableBaseModelAction action3 = new TestableBaseModelAction();
        action3.setInError(false);
        action3.setCurrentModel(currentModel3);
        action3.setParentModel(null); // parent irrelevant for warning test

        action3.end(ctx3, "anyName");

        // Two warnings must have been recorded
        assertEquals("Two warnings expected for mismatched models", 2, action3.warnings.size());
        // The first warning should contain the mismatched object description
        assertThat(action3.warnings.get(0), org.hamcrest.Matchers.containsString("The object"));
        // The second warning should contain the phrase "wholly unexpected"
        assertThat(action3.warnings.get(1), org.hamcrest.Matchers.containsString("wholly unexpected"));

        // No pop should happen when the model is mismatched
        verify(ctx3, never()).popModel();
    }
}
