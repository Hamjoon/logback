package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;


import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Unit tests for {@link SequenceNumberGeneratorAction}.
 *
 * <p>
 * The class under test only contains two protected methods:
 * <ul>
 *   <li>{@code buildCurrentModel}</li>
 *   <li>{@code validPreconditions}</li>
 * </ul>
 * Both methods are exercised via reflection because they are not part of the
 * public API.  The tests focus on the contract expressed in the source code:
 * <ul>
 *   <li>The model created must be a {@link SequenceNumberGeneratorModel}.</li>
 *   <li>The {@code class} attribute (identified by {@link Action#CLASS_ATTRIBUTE})
 *       must be copied into the model via {@code setClassName}.</li>
 *   <li>If the attribute is missing the model’s class name must be {@code null}.</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source
 * or in the listed dependency signatures are used – no external mocking
 * frameworks or library classes beyond those listed are employed.
 */
public class SequenceNumberGeneratorActionTest {

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method via
     * reflection.
     *
     * @param action     the action instance
     * @param attrs      the attributes to pass
     * @return the created {@link Model}
     * @throws Exception if reflection fails
     */
    private Model invokeBuildCurrentModel(SequenceNumberGeneratorAction action,
                                           Attributes attrs) throws Exception {
        Method m = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        Attributes.class);
        m.setAccessible(true);
        // The interpretation context is not used by the implementation,
        // therefore we can safely pass {@code null}.
        return (Model) m.invoke(action, (Object) null, "sequenceNumberGenerator", attrs);
    }

    /**
     * Helper to retrieve the value that was set via {@code setClassName}
     * on a {@link SequenceNumberGeneratorModel}.  The getter is not part of
     * the public API, so we use reflection.
     *
     * @param model the model instance
     * @return the class name stored in the model, or {@code null}
     * @throws Exception if reflection fails
     */
    private String getClassNameFromModel(SequenceNumberGeneratorModel model) throws Exception {
        // The concrete model inherits a method {@code getClassName()} from
        // {@link ComponentModel}.  It is not listed in the supplied signatures,
        // therefore we obtain it reflectively.
        Method getter = model.getClass().getMethod("getClassName");
        return (String) getter.invoke(model);
    }

    /**
     * Verify that {@code buildCurrentModel} creates a {@link SequenceNumberGeneratorModel}
     * and correctly copies the {@code class} attribute.
     */
    @Test
    public void testBuildCurrentModel_WithClassAttribute() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyGenerator");

        // Act
        Model model = invokeBuildCurrentModel(action, attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of SequenceNumberGeneratorModel",
                model, instanceOf(SequenceNumberGeneratorModel.class));

        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        String className = getClassNameFromModel(sngModel);
        assertEquals("Class name must be copied from the attribute",
                "com.example.MyGenerator", className);
    }

    /**
     * Verify that when the {@code class} attribute is missing the model’s
     * class name is {@code null}.
     */
    @Test
    public void testBuildCurrentModel_WithoutClassAttribute() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        Model model = invokeBuildCurrentModel(action, attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of SequenceNumberGeneratorModel",
                model, instanceOf(SequenceNumberGeneratorModel.class));

        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        String className = getClassNameFromModel(sngModel);
        assertNull("Class name should be null when the attribute is absent", className);
    }

    /**
     * Verify that {@code buildCurrentModel} does not depend on the
     * {@link SaxEventInterpretationContext} argument – passing {@code null}
     * must not cause a {@link NullPointerException}.
     */
    @Test
    public void testBuildCurrentModel_NullInterpretationContext() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "org.example.Generator");

        // Use reflection to call the method directly with a null context.
        Method m = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        Attributes.class);
        m.setAccessible(true);

        // Act
        Model model = (Model) m.invoke(action, (Object) null, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotNull("Model should be created even when context is null", model);
        assertThat(model, instanceOf(SequenceNumberGeneratorModel.class));
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        String className = getClassNameFromModel(sngModel);
        assertEquals("Class name should still be set correctly", "org.example.Generator", className);
    }

    /**
     * The {@code validPreconditions} method delegates to {@link PreconditionValidator},
     * which is not part of the supplied source.  Nevertheless, we can verify that the
     * method is reachable and returns a boolean without throwing an exception when
     * a well‑formed attribute set is supplied.
     *
     * <p>This test does not assert the actual boolean value (as its semantics depend
     * on the hidden validator) but guarantees that the method executes safely.
     */
    @Test
    public void testValidPreconditions_InvocationDoesNotThrow() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "dummy.Class");

        Method m = SequenceNumberGeneratorAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class,
                        String.class,
                        Attributes.class);
        m.setAccessible(true);

        // Act & Assert – simply ensure no exception propagates.
        try {
            Object result = m.invoke(action, (Object) null, "sequenceNumberGenerator", attrs);
            assertTrue("Result should be a Boolean", result instanceof Boolean);
        } catch (Exception e) {
            fail("validPreconditions threw an unexpected exception: " + e);
        }
    }
}
