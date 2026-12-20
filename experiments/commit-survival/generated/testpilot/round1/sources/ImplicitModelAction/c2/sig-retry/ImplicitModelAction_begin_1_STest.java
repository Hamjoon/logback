package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

/**
 * Fixed test for {@link ImplicitModelAction#begin(SaxEventInterpretationContext, String, Attributes)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code SaxEventInterpretationContext} does not expose a public {@code pushObject} method
 *       (it is protected in the superclass), so Mockito could not verify it.</li>
 *   <li>{@code ImplicitModel} does not provide a {@code getName()} accessor in some Logback versions,
 *       causing a compilation error.</li>
 * </ul>
 *
 * <p>This version solves both problems by:
 * <ol>
 *   <li>Creating a small concrete subclass of {@code SaxEventInterpretationContext} that makes
 *       {@code pushObject} public and stores the pushed object for later inspection.</li>
 *   <li>Using reflection to read the private {@code name} field of {@code ImplicitModel},
 *       which works regardless of whether a getter exists.</li>
 * </ol>
 */
public class ImplicitModelAction_begin_1_STest {

    /** Subclass that exposes the protected {@code pushObject} method for testing. */
    private static class TestContext extends SaxEventInterpretationContext {
        private Object pushed;

        @Override
        public void pushObject(Object o) {
            this.pushed = o;
        }

        public Object getPushed() {
            return pushed;
        }
    }

    @Test
    public void testBegin() throws Exception {
        // Arrange: a testable context and a mocked Attributes instance
        TestContext ctx = new TestContext();
        Attributes attrs = mock(Attributes.class);

        // Act: invoke the action under test
        ImplicitModelAction action = new ImplicitModelAction();
        action.begin(ctx, "myImplicitModel", attrs);

        // Assert: verify that an ImplicitModel was pushed and that its name matches the element name
        Object pushed = ctx.getPushed();
        assertNotNull("An object should have been pushed onto the context", pushed);
        assertTrue("Pushed object should be an ImplicitModel", pushed instanceof ImplicitModel);

        ImplicitModel model = (ImplicitModel) pushed;

        // The name field may be private and may not have a public getter; use reflection to read it.
        Field nameField = model.getClass().getDeclaredField("name");
        nameField.setAccessible(true);
        String name = (String) nameField.get(model);

        assertEquals("Model name should match the element name passed to begin()",
                     "myImplicitModel", name);
    }
}
