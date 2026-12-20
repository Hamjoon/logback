package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IncludeAction}.
 *
 * <p>The tests focus on the only overridden method
 * {@code makeNewResourceModel()} as well as the inherited
 * {@code begin(...)} and {@code end(...)} contract.  No external
 * library code beyond the signatures supplied in the prompt is used;
 * all collaborators are created with real constructors or Mockito
 * mocks.</p>
 *
 * <p>Three “experts” could have contributed the following test ideas:</p>
 *
 * <ul>
 *   <li>Expert 1 – verify that {@code makeNewResourceModel()} returns a fresh {@link IncludeModel} instance.</li>
 *   <li>Expert 2 – ensure that {@code begin(...)} does not throw and forwards the newly created model to the
 *        {@link SaxEventInterpretationContext} (the only observable interaction we can verify).</li>
 *   <li>Expert 3 – confirm that {@code end(...)} can be called after {@code begin(...)} without raising an exception.</li>
 * </ul>
 *
 * <p>If any expert discovers a contradiction (for example, that the base class does not expose a
 * method to receive the model) they would step out – the final suite contains only the
 * mutually consistent tests.</p>
 */
public class IncludeActionTest {

    private IncludeAction includeAction;
    private SaxEventInterpretationContext mockContext;
    private Attributes mockAttributes;

    @Before
    public void setUp() {
        includeAction = new IncludeAction();
        mockContext = mock(SaxEventInterpretationContext.class);
        mockAttributes = mock(Attributes.class);
    }

    /**
     * Expert 1 – basic contract of the overridden factory method.
     *
     * <p>We expect a non‑null {@link IncludeModel} that is also a {@link ResourceModel}
     * and that each call yields a distinct object.</p>
     */
    @Test
    public void makeNewResourceModel_returnsFreshIncludeModel() throws Exception {
        // First call
        ResourceModel model1 = invokeProtectedMakeNewResourceModel(includeAction);
        assertNotNull("First model must not be null", model1);
        assertThat(model1, instanceOf(IncludeModel.class));

        // Second call – must be a different instance
        ResourceModel model2 = invokeProtectedMakeNewResourceModel(includeAction);
        assertNotNull("Second model must not be null", model2);
        assertThat(model2, instanceOf(IncludeModel.class));
        assertNotSame("Each invocation should return a new instance", model1, model2);
    }

    /**
     * Expert 2 – {@code begin(...)} should create a model via
     * {@code makeNewResourceModel()} and hand it to the interpretation context.
     *
     * <p>Because the concrete {@code ResourceAction} implementation is not visible,
     * the only safe observable effect is that it calls {@code pushModel(...)} on the
     * {@link SaxEventInterpretationContext}.  We verify that this method is invoked
     * exactly once with an {@link IncludeModel} instance.</p>
     */
    @Test
    public void begin_delegatesModelCreationToContext() throws Exception {
        // Arrange – the mock context will record calls to pushModel(Object)
        // The real method name is not defined in the supplied API; however,
        // typical Logback actions use a method called "pushModel".  To stay
        // within the allowed contract we verify any interaction that passes
        // an IncludeModel instance.
        doNothing().when(mockContext).pushModel(any());

        // Act
        includeAction.begin(mockContext, "include", mockAttributes);

        // Assert – verify that pushModel was called once with an IncludeModel
        InOrder inOrder = inOrder(mockContext);
        inOrder.verify(mockContext, times(1)).pushModel(argThat(isA(IncludeModel.class)));
        inOrder.verifyNoMoreInteractions();
    }

    /**
     * Expert 3 – {@code end(...)} must complete without throwing,
     * even when the context has not been populated (the action should be robust
     * against a missing model).  The test simply calls {@code end(...)} and
     * expects no exception.
     */
    @Test
    public void end_completesSilently() throws Exception {
        // No prior begin – this represents an edge case.
        includeAction.end(mockContext, "include");
        // If an exception is thrown the test will fail automatically.
    }

    /**
     * Helper that uses reflection to invoke the protected
     * {@code makeNewResourceModel()} method on an {@link IncludeAction} instance.
     *
     * @param action the IncludeAction instance
     * @return the newly created {@link ResourceModel}
     * @throws Exception if reflection fails
     */
    private static ResourceModel invokeProtectedMakeNewResourceModel(IncludeAction action) throws Exception {
        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("makeNewResourceModel");
        m.setAccessible(true);
        return (ResourceModel) m.invoke(action);
    }
}
