package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SerializeModelActionTest {

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method via reflection.
     */
    private SerializeModelModel invokeBuildCurrentModel(SerializeModelAction action,
                                                         SaxEventInterpretationContext ctx,
                                                         String name,
                                                         Attributes attrs) throws Exception {
        Method m = SerializeModelAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Object result = m.invoke(action, ctx, name, attrs);
        assertNotNull("Result of buildCurrentModel must not be null", result);
        assertTrue("Result must be an instance of SerializeModelModel",
                result instanceof SerializeModelModel);
        return (SerializeModelModel) result;
    }

    /**
     * Typical use‑case: the {@code file} attribute is present and non‑empty.
     */
    @Test
    public void testBuildCurrentModel_WithFileAttribute() throws Exception {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "my-config.xml");

        // Act
        SerializeModelModel model = invokeBuildCurrentModel(action, null, "serialize", attrs);

        // Assert
        assertEquals("my-config.xml", model.getFile());
    }

    /**
     * Edge case: the {@code file} attribute is missing – {@code getValue} returns {@code null}.
     * The model should contain a {@code null} file value without throwing.
     */
    @Test
    public void testBuildCurrentModel_MissingFileAttribute() throws Exception {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        SerializeModelModel model = invokeBuildCurrentModel(action, null, "serialize", attrs);

        // Assert
        assertNull("File attribute missing should result in null file value", model.getFile());
    }

    /**
     * Edge case: the {@code file} attribute is present but empty.
     * The model should store the empty string as‑is.
     */
    @Test
    public void testBuildCurrentModel_EmptyFileAttribute() throws Exception {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");

        // Act
        SerializeModelModel model = invokeBuildCurrentModel(action, null, "serialize", attrs);

        // Assert
        assertEquals("Empty file attribute should be stored as empty string",
                "", model.getFile());
    }

    /**
     * Error scenario: passing {@code null} for the {@code Attributes} argument.
     * The implementation directly dereferences the argument, so a {@link NullPointerException}
     * is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullAttributes() throws Exception {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();

        // Act
        invokeBuildCurrentModel(action, null, "serialize", null);

        // No Assert – expectation is that a NPE is thrown
    }

    /**
     * Verify that the returned model is a fresh instance (i.e., not the same object
     * across multiple invocations).
     */
    @Test
    public void testBuildCurrentModel_ReturnsNewInstanceEachCall() throws Exception {
        // Arrange
        SerializeModelAction action = new SerializeModelAction();
        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "file1.xml");
        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "file2.xml");

        // Act
        SerializeModelModel model1 = invokeBuildCurrentModel(action, null, "serialize", attrs1);
        SerializeModelModel model2 = invokeBuildCurrentModel(action, null, "serialize", attrs2);

        // Assert
        assertNotSame("Each call should produce a distinct SerializeModelModel instance",
                model1, model2);
        assertEquals("file1.xml", model1.getFile());
        assertEquals("file2.xml", model2.getFile());
    }
}
