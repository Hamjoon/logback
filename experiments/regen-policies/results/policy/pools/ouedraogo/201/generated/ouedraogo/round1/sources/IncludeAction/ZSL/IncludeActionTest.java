package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IncludeActionTest {

    /**
     * A thin wrapper that makes the protected {@code makeNewResourceModel()}
     * method visible for testing.
     */
    private static class TestableIncludeAction extends IncludeAction {
        public ResourceModel invokeMakeNewResourceModel() {
            return super.makeNewResourceModel();
        }
    }

    @Test
    public void testMakeNewResourceModelReturnsIncludeModel() {
        TestableIncludeAction action = new TestableIncludeAction();
        ResourceModel model = action.invokeMakeNewResourceModel();

        // The returned model must be non‑null
        assertNotNull("makeNewResourceModel() should not return null", model);

        // It must be an instance of IncludeModel
        assertThat(model, instanceOf(IncludeModel.class));

        // And it must also be assignable to ResourceModel (by inheritance)
        assertTrue(model instanceof ResourceModel);
    }

    @Test
    public void testIncludeModelPropertySettersAndGetters() {
        IncludeModel includeModel = new IncludeModel();

        // Verify default values are null
        assertNull(includeModel.getOptional());
        assertNull(includeModel.getFile());
        assertNull(includeModel.getUrl());
        assertNull(includeModel.getResource());

        // Set each property and verify the getter returns the same value
        includeModel.setOptional("true");
        includeModel.setFile("someFile.xml");
        includeModel.setUrl("http://example.com/config.xml");
        includeModel.setResource("classpath:default.xml");

        assertEquals("true", includeModel.getOptional());
        assertEquals("someFile.xml", includeModel.getFile());
        assertEquals("http://example.com/config.xml", includeModel.getUrl());
        assertEquals("classpath:default.xml", includeModel.getResource());
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        IncludeAction action = new IncludeAction();
        String description = action.toString();

        assertNotNull("toString() should never return null", description);
        // The default implementation in ContextAwareBase includes the class name;
        // we check that the simple class name appears somewhere in the string.
        assertThat(description, containsString(IncludeAction.class.getSimpleName()));
    }

    @Test
    public void testClassHierarchy() {
        IncludeAction action = new IncludeAction();

        // Direct inheritance checks
        assertTrue("IncludeAction should be an instance of ResourceAction",
                action instanceof ResourceAction);
        assertTrue("IncludeAction should be an instance of Action",
                action instanceof Action);
        // Indirect inheritance from ContextAwareBase
        assertTrue("IncludeAction should be an instance of ContextAwareBase",
                action instanceof ContextAwareBase);
    }
}
