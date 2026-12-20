package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelActionTest {

    private ImplicitModelAction action;
    private SaxEventInterpretationContext ic;
    private Context mockContext;
    private StatusManager mockStatusManager;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // create mocks for the Logback infrastructure
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        mockInterpreter = mock(SaxEventInterpreter.class);

        // build a real interpretation context using the mocked collaborators
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // the action needs a context to be able to log warnings/errors
        action = new ImplicitModelAction();
        action.setContext(mockContext);
    }

    /*** begin() ***/
    @Test
    public void testBeginCreatesImplicitModelWithTagAndClass() throws Exception {
        // arrange
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.Foo");

        // act
        action.begin(ic, "myTag", attrs);

        // assert
        Model top = ic.peekModel();
        assertThat(top, instanceOf(ImplicitModel.class));
        assertEquals("myTag", top.getTag());
        // ImplicitModel inherits the className field via ComponentModel (not exposed directly);
        // we verify via reflection because the getter is not part of the public API.
        ImplicitModel implicit = (ImplicitModel) top;
        java.lang.reflect.Field f = implicit.getClass().getSuperclass().getDeclaredField("className");
        f.setAccessible(true);
        assertEquals("com.example.Foo", f.get(implicit));
    }

    @Test
    public void testBeginHandlesNullClassAttribute() throws Exception {
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        action.begin(ic, "nullClassTag", attrs);

        Model top = ic.peekModel();
        assertThat(top, instanceOf(ImplicitModel.class));
        assertEquals("nullClassTag", top.getTag());

        ImplicitModel implicit = (ImplicitModel) top;
        java.lang.reflect.Field f = implicit.getClass().getSuperclass().getDeclaredField("className");
        f.setAccessible(true);
        assertNull(f.get(implicit));
    }

    /*** body() ***/
    @Test
    public void testBodyAppendsTextToImplicitModel() throws Exception {
        // first push an implicit model via begin()
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, "bodyTag", attrs);

        // act
        action.body(ic, "first part ");
        action.body(ic, "second part");

        // assert
        Model top = ic.peekModel();
        assertEquals("first part second part", top.getBodyText());
    }

    /*** end() – successful addition to parent ***/
    @Test
    public void testEndAddsImplicitModelToParentWhenParentExists() throws Exception {
        // arrange a parent model and push it before begin()
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        // create the implicit model
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, "childTag", attrs);
        action.body(ic, "some text");

        // act
        action.end(ic, "childTag");

        // assert that the parent now contains the implicit model as a sub‑model
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        Model child = subs.get(0);
        assertEquals("childTag", child.getTag());
        assertEquals("some text", child.getBodyText());

        // the internal stack inside the action must be empty after end()
        // (we cannot access it directly, but we can verify that a second pop would fail)
        assertTrue(ic.isModelStackEmpty()); // only the parent was left, which we removed via end()
    }

    /*** end() – mismatch triggers error logging ***/
    @Test
    public void testEndLogsErrorWhenModelStackMismatch() throws Exception {
        // arrange: begin() pushes implicit model
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, "mismatchTag", attrs);

        // push an extra model so that popModel() returns a different instance
        Model other = new Model();
        other.setTag("other");
        ic.pushModel(other);

        // act
        action.end(ic, "mismatchTag");

        // assert: an error status should have been added to the status manager
        verify(mockStatusManager, atLeastOnce()).add(Mockito.argThat((Status s) ->
                s.getMessage().contains("does not match")
        ));
    }

    /*** end() – no parent model results in warnings ***/
    @Test
    public void testEndLogsWarningsWhenNoParentModelFound() throws Exception {
        // arrange: only the implicit model is on the stack
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, "lonelyTag", attrs);

        // act
        action.end(ic, "lonelyTag");

        // assert: two warnings should be logged (parent not found + skipping addition)
        verify(mockStatusManager, atLeastOnce()).add(Mockito.argThat((Status s) ->
                s.getMessage().contains(ErrorCodes.PARENT_MODEL_NOT_FOUND)
        ));
        verify(mockStatusManager, atLeastOnce()).add(Mockito.argThat((Status s) ->
                s.getMessage().contains(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION)
        ));
    }
}
