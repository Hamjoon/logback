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
 *
 * <p>This version is robust against the exact name of the accessor used by
 * {@link StatusListenerModel} to expose the configured class name.  Some Logback
 * releases expose it via {@code getClazz()}, others via {@code getClassName()}.
 * The test therefore tries both possibilities (first via reflection, then by
 * falling back to a field named {@code className}).</p>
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

        // Assert basic contract
        assertNotNull("Model should not be null", model);
        assertThat("Model should be a StatusListenerModel", model, instanceOf(StatusListenerModel.class));

        // Retrieve the class name stored in the model.
        // Try the public getter(s) first; if none are present, fall back to a private field.
        Object actualClassName = null;

        // 1) try getClazz()
        try {
            actualClassName = model.getClass()
                                   .getMethod("getClazz")
                                   .invoke(model);
        } catch (NoSuchMethodException ignored) {
            // 2) try getClassName()
            try {
                actualClassName = model.getClass()
                                       .getMethod("getClassName")
                                       .invoke(model);
            } catch (NoSuchMethodException ignored2) {
                // 3) try a field named "className"
                try {
                    java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
                    f.setAccessible(true);
                    actualClassName = f.get(model);
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    fail("Unable to retrieve the class name from the model: " + e);
                }
            }
        }

        assertNotNull("The class name retrieved from the model must not be null", actualClassName);
        assertEquals("The class name stored in the model must match the attribute value",
                     expectedClass, actualClassName);
    }
}
