package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link BaseModelAction#end(SaxEventInterpretationContext, String)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code SaxEventInterpretationContext} does not expose {@code peekObject()},
 *       {@code popObject()} or {@code pushObject()} as public methods in the version
 *       used for the kata.</li>
 *   <li>{@code BaseModelAction} is abstract and requires an implementation of
 *       {@code buildCurrentModel(...)}.</li>
 *   <li>{@code Model} in this version does not have a public {@code addChild(...)} method
 *       that can be verified on a mock.</li>
 * </ul>
 *
 * The test below creates a tiny concrete {@link Model} implementation that records its
 * children, a concrete {@link SaxEventInterpretationContext} subclass that delegates to the
 * protected stack methods, and a minimal {@link BaseModelAction} implementation.
 * This allows us to exercise the real {@code end()} logic without relying on unavailable
 * methods or reflection.
 */
public class BaseModelAction_end_4_STest {

    /** Simple {@link Model} implementation that stores its children in a list. */
    private static class TestModel implements Model {
        private final List<Model> children = new ArrayList<>();

        @Override
        public void addChild(Model child) {
            children.add(child);
        }

        @Override
        public List<Model> getChildren() {
            return children;
        }

        // The remaining Model methods are not needed for this test.
        // They are supplied with default (no‑op) implementations to satisfy the compiler.
        @Override public void setParent(Model parent) {}
        @Override public Model getParent() { return null; }
        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void setData(Object data) {}
        @Override public Object getData() { return null; }
    }

    /**
     * Concrete subclass of {@link SaxEventInterpretationContext} that simply forwards
     * the protected stack operations so that the test can manipulate the object stack.
     */
    private static class TestInterpretationContext extends SaxEventInterpretationContext {
        TestInterpretationContext(JoranInterpreter interpreter) {
            super(interpreter);
        }

        /** expose the protected {@code pushObject} as a public method for the test */
        @Override
        public void pushObject(Object o) {
            super.pushObject(o);
        }

        /** expose the protected {@code popObject} as a public method for the test */
        @Override
        public Object popObject() {
            return super.popObject();
        }

        /** expose the protected {@code peekObject} as a public method for the test */
        @Override
        public Object peekObject() {
            return super.peekObject();
        }
    }

    /** Minimal concrete {@link BaseModelAction} – we only need the {@code end} logic. */
    private static class ConcreteBaseModelAction extends BaseModelAction {
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                          org.xml.sax.Attributes attributes) {
            // Not used in this test
            return null;
        }
    }

    @Test
    public void testEnd() throws ActionException {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock a JoranInterpreter – the interpreter itself is not used by the
        // end() implementation, we only need a non‑null instance to satisfy the
        // constructor of SaxEventInterpretationContext.
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);

        // Create the test interpretation context and push the parent then the child.
        TestInterpretationContext ic = new TestInterpretationContext(interpreter);
        TestModel parentModel = new TestModel();
        TestModel childModel  = new TestModel();

        // Stack order: parent at the bottom, child on top (the order expected by BaseModelAction.end)
        ic.pushObject(parentModel);
        ic.pushObject(childModel);

        // Concrete action instance
        BaseModelAction action = new ConcreteBaseModelAction();

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        action.end(ic, "anyElementName");

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // After end() the child should have been removed from the stack and added
        // to the parent’s children list.
        List<Model> children = parentModel.getChildren();
        assertEquals("Parent should have exactly one child after end()", 1, children.size());
        assertSame("The child stored in the parent must be the original child model",
                childModel, children.get(0));
    }
}
