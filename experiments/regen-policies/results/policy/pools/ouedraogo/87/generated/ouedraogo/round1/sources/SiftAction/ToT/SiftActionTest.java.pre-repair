package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SiftActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor of {@code SaxEventInterpretationContext} accepts a {@code Context}
     * and a {@code SaxEventInterpreter}. For the purpose of these unit tests the
     * two arguments are not used, therefore {@code null} is sufficient.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Invokes a protected method via reflection.
     *
     * @param action    the {@link SiftAction} instance
     * @param methodName name of the method
     * @param args      arguments to pass
     * @return the result of the invocation
     * @throws Exception if reflection fails
     */
    private Object invokeProtected(SiftAction action, String methodName, Object... args) throws Exception {
        Class<?>[] paramTypes = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            // primitive handling – not needed for current tests
            paramTypes[i] = args[i].getClass();
        }
        Method m = SiftAction.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(action, args);
    }

    @Test
    public void validPreconditions_shouldReturnTrueWhenNoAttributes() throws Exception {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        // Act
        boolean result = (Boolean) invokeProtected(action,
                "validPreconditions",
                ctx,
                "sift",
                emptyAttrs);

        // Assert
        assertTrue("validPreconditions must return true when there are no attributes", result);
    }

    @Test
    public void validPreconditions_shouldReturnFalseWhenAttributesPresent() throws Exception {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "someValue"); // one attribute

        // Act
        boolean result = (Boolean) invokeProtected(action,
                "validPreconditions",
                ctx,
                "sift",
                attrs);

        // Assert
        assertFalse("validPreconditions must return false when attributes are supplied", result);
    }

    @Test
    public void buildCurrentModel_shouldReturnSiftModelInstance() throws Exception {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        Model model = (Model) invokeProtected(action,
                "buildCurrentModel",
                ctx,
                "sift",
                new AttributesImpl());

        // Assert
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of SiftModel",
                model instanceof SiftModel);
        // The freshly created model should not be marked as skipped or handled
        assertFalse("New SiftModel should not be skipped", model.isSkipped());
        assertFalse("New SiftModel should not be handled", model.isHandled());
    }

    @Test
    public void buildCurrentModel_returnsDistinctInstancesOnEachCall() throws Exception {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        Model first = (Model) invokeProtected(action,
                "buildCurrentModel",
                ctx,
                "sift",
                new AttributesImpl());
        Model second = (Model) invokeProtected(action,
                "buildCurrentModel",
                ctx,
                "sift",
                new AttributesImpl());

        // Assert
        assertNotSame("Each call to buildCurrentModel must produce a new instance",
                first, second);
    }

    @Test
    public void validPreconditions_handlesNullAttributesGracefully() throws Exception {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act & Assert
        // The method contract in Logback treats a null Attributes object as having zero attributes.
        // We therefore expect it to return true rather than throwing NPE.
        boolean result = (Boolean) invokeProtected(action,
                "validPreconditions",
                ctx,
                "sift",
                (Attributes) null);
        assertTrue("validPreconditions should treat null Attributes as empty and return true", result);
    }
}
