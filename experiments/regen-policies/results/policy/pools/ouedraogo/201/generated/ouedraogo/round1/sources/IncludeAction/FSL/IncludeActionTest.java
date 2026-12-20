package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class IncludeActionTest {

    private IncludeAction includeAction;

    @Before
    public void setUp() {
        includeAction = new IncludeAction();
    }

    @After
    public void tearDown() {
        includeAction = null;
    }

    /**
     * Helper that uses reflection to call the protected {@code makeNewResourceModel}
     * method on {@link IncludeAction}.
     */
    private ResourceModel invokeMakeNewResourceModel() throws Exception {
        Method m = IncludeAction.class.getDeclaredMethod("makeNewResourceModel");
        m.setAccessible(true);
        return (ResourceModel) m.invoke(includeAction);
    }

    @Test
    public void testMakeNewResourceModelReturnsNonNull() throws Exception {
        ResourceModel model = invokeMakeNewResourceModel();
        assertNotNull("makeNewResourceModel should never return null", model);
    }

    @Test
    public void testMakeNewResourceModelReturnsIncludeModelInstance() throws Exception {
        ResourceModel model = invokeMakeNewResourceModel();
        assertTrue("Returned model must be an instance of IncludeModel",
                model instanceof IncludeModel);
    }

    @Test
    public void testMakeNewResourceModelCreatesNewInstanceEachCall() throws Exception {
        ResourceModel first = invokeMakeNewResourceModel();
        ResourceModel second = invokeMakeNewResourceModel();
        assertNotSame("Each invocation should produce a distinct object", first, second);
    }

    @Test
    public void testReturnedIncludeModelBehavesLikeResourceModel() throws Exception {
        ResourceModel model = invokeMakeNewResourceModel();
        // Verify that setters and getters defined in ResourceModel work on the IncludeModel instance
        model.setFile("testFile.xml");
        model.setUrl("http://example.com");
        model.setResource("classpath:myresource");
        model.setOptional("true");

        assertEquals("testFile.xml", model.getFile());
        assertEquals("http://example.com", model.getUrl());
        assertEquals("classpath:myresource", model.getResource());
        assertEquals("true", model.getOptional());
    }

    @Test
    public void testClassHierarchyIsCorrect() {
        // IncludeAction should directly extend ResourceAction
        assertEquals("IncludeAction must extend ResourceAction",
                ResourceAction.class, IncludeAction.class.getSuperclass());

        // ResourceAction itself extends Action (checked indirectly)
        assertTrue("ResourceAction must be a subclass of Action",
                Action.class.isAssignableFrom(ResourceAction.class));
    }

    @Test
    public void testBeginAndEndDoNotThrowWhenContextIsNull() {
        // The parent class ResourceAction implements begin/end.
        // We are not interested in the full parsing logic here,
        // only that the methods are callable without NPEs when a
        // minimal (mocked) context is supplied.
        SaxEventInterpretationContext mockContext = new SaxEventInterpretationContext();
        try {
            includeAction.begin(mockContext, "include", null);
            includeAction.end(mockContext, "include");
        } catch (ActionException e) {
            fail("begin/end should not throw ActionException for a plain context: " + e.getMessage());
        } catch (Throwable t) {
            fail("begin/end should not throw any exception for a plain context: " + t);
        }
    }
}
