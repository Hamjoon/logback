package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelActionTest {

    private ImplicitModelAction action;
    private SaxEventInterpretationContext ctx;
    private Deque<Model> modelStack;

    @Before
    public void setUp() {
        // Spy the action so we can verify protected logging methods
        action = spy(new ImplicitModelAction());

        // Mock the interpretation context and simulate a simple model stack
        ctx = mock(SaxEventInterpretationContext.class);
        modelStack = new ArrayDeque<>();

        // pushModel – push onto our simulated stack
        doAnswer(invocation -> {
            Model m = invocation.getArgument(0);
            modelStack.push(m);
            return null;
        }).when(ctx).pushModel(any(Model.class));

        // popModel – pop from our simulated stack
        when(ctx.popModel()).thenAnswer(invocation -> {
            if (modelStack.isEmpty()) {
                return null;
            }
            return modelStack.pop();
        });

        // peekModel – look at the top of our simulated stack
        when(ctx.peekModel()).thenAnswer(invocation -> modelStack.peek());

        // isModelStackEmpty – delegate to our simulated stack
        when(ctx.isModelStackEmpty()).thenAnswer(invocation -> modelStack.isEmpty());

        // getCopyOfModelStack – not needed for the tests, return null
        when(ctx.getCopyOfModelStack()).thenReturn(null);
    }

    /**
     * Verify that begin() creates an ImplicitModel with the correct tag and class attribute
     * and pushes it onto the interpretation context.
     */
    @Test
    public void testBeginCreatesAndPushesModel() throws ActionException {
        String elementName = "myElement";
        String className = "com.example.MyClass";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);

        action.begin(ctx, elementName, attrs);

        // Capture the model that was pushed
        ArgumentCaptor<Model> captor = ArgumentCaptor.forClass(Model.class);
        verify(ctx).pushModel(captor.capture());

        Model pushed = captor.getValue();
        assertThat(pushed, instanceOf(ImplicitModel.class));
        assertEquals(elementName, pushed.getTag());
        assertEquals(className, ((ImplicitModel) pushed).getClassName());
    }

    /**
     * Verify that body() adds text to the current ImplicitModel.
     */
    @Test
    public void testBodyAddsTextToCurrentModel() throws ActionException {
        // Prepare a model by calling begin()
        String elementName = "elem";
        AttributesImpl attrs = new AttributesImpl();
        action.begin(ctx, elementName, attrs);

        // Retrieve the model that is now on top of the simulated stack
        Model current = modelStack.peek();
        assertNotNull(current);
        assertThat(current, instanceOf(ImplicitModel.class));

        String bodyText = "some body text";
        action.body(ctx, bodyText);

        assertEquals(bodyText, current.getBodyText());
    }

    /**
     * Verify that end() correctly matches the model on the stack, adds it as a sub‑model
     * to its parent, and pops the internal implicit‑model stack.
     */
    @Test
    public void testEndMatchesModelAndAddsToParent() throws ActionException {
        // Push a parent model first
        Model parent = mock(Model.class);
        ctx.pushModel(parent); // parent now on the simulated stack

        // Begin a new implicit model
        String childTag = "child";
        AttributesImpl attrs = new AttributesImpl();
        action.begin(ctx, childTag, attrs);

        // The child model should now be on top of the stack
        Model child = modelStack.peek();
        assertNotNull(child);
        assertEquals(childTag, child.getTag());

        // End the element
        action.end(ctx, childTag);

        // Verify that the child was popped from the internal stack
        assertTrue(action.currentImplicitModelStack.isEmpty());

        // Verify that the child was added to the parent as a sub‑model
        verify(parent).addSubModel(child);
    }

    /**
     * If the model popped from the interpretation context does not match the one
     * stored internally, an error should be logged and no further processing occurs.
     */
    @Test
    public void testEndMismatchedModelLogsError() throws ActionException {
        // Begin a model
        String tag = "mismatch";
        AttributesImpl attrs = new AttributesImpl();
        action.begin(ctx, tag, attrs);

        // Prepare a different model to be returned by popModel()
        Model differentModel = mock(Model.class);
        when(ctx.popModel()).thenReturn(differentModel);

        // Call end()
        action.end(ctx, tag);

        // Verify that an error was logged containing both model toString() values
        verify(action).addError(contains(action.currentImplicitModelStack.peek().toString()));
        verify(action).addError(contains(differentModel.toString()));

        // The internal stack should remain unchanged because we returned early
        assertEquals(1, action.currentImplicitModelStack.size());
    }

    /**
     * When there is no parent model after popping the implicit model, two warnings
     * should be emitted (parent not found and skipping addition).
     */
    @Test
    public void testEndNoParentLogsWarnings() throws ActionException {
        // Begin a model without having pushed any parent
        String tag = "orphan";
        AttributesImpl attrs = new AttributesImpl();
        action.begin(ctx, tag, attrs);

        // Ensure peekModel() will return null after pop (i.e., no parent)
        when(ctx.peekModel()).thenReturn(null);

        // End the element
        action.end(ctx, tag);

        // Verify the two expected warnings
        verify(action).addWarn(ErrorCodes.PARENT_MODEL_NOT_FOUND);
        verify(action).addWarn(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION);
    }
}
