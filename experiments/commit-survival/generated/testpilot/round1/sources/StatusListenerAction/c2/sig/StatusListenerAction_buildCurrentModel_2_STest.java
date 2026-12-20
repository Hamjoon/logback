package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link StatusListenerAction}.
 */
public class StatusListenerAction_buildCurrentModel_2_STest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method as public.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        String expectedClass = "ch.qos.logback.core.status.OnConsoleStatusListener";
        AttributesImpl attrs = new AttributesImpl();
        // the attribute name used by StatusListenerAction is "class"
        attrs.addAttribute("", "", "class", "CDATA", expectedClass);

        // Act
        Model model = action.callBuildCurrentModel(ctx, "statusListener", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be a StatusListenerModel", model, instanceOf(StatusListenerModel.class));

        // Retrieve the class name stored in the model (the API uses getClazz()).
        Object actualClassName;
        try {
            actualClassName = model.getClass().getMethod("getClazz").invoke(model);
        } catch (NoSuchMethodException nsme) {
            // Fallback to a private field named "className" if the getter is not present.
            java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
            f.setAccessible(true);
            actualClassName = f.get(model);
        }

        assertEquals("The class name stored in the model must match the attribute value",
                expectedClass, actualClassName);
    }
}
