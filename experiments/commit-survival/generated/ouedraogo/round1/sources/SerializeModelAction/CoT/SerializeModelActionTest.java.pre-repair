package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SerializeModelAction}.
 *
 * The tests focus on the protected {@code buildCurrentModel} method because it is the
 * only behaviour added by {@code SerializeModelAction}.  The method is exercised
 * via reflection so that we can call it directly without needing to rely on the
 * (unavailable) implementation of {@link BaseModelAction}.
 *
 * The test suite covers:
 * <ul>
 *   <li>normal operation – the {@code file} attribute is present and non‑null</li>
 *   <li>absence of the {@code file} attribute – the model should contain {@code null}</li>
 *   <li>empty string as attribute value</li>
 *   <li>multiple invocations return distinct model instances</li>
 *   <li>handling of a {@code null} {@link Attributes} argument (expected NPE)</li>
 * </ul>
 */
public class SerializeModelActionTest {

    /**
     * Helper that uses reflection to invoke the protected {@code buildCurrentModel}
     * method.
     */
    private Model invokeBuildCurrentModel(SerializeModelAction action,
                                          SaxEventInterpretationContext ctx,
                                          String elementName,
                                          Attributes attrs) throws Exception {
        Method method = SerializeModelAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        Attributes.class);
        method.setAccessible(true);
        return (Model) method.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Returns a fresh {@link SerializeModelAction} instance.
     */
    private SerializeModelAction newAction() {
        return new SerializeModelAction();
    }

    /**
     * Creates an {@link Attributes} instance containing a single attribute
     * whose qualified name is {@link Action#FILE_ATTRIBUTE}.
     *
     * @param value the attribute value (may be {@code null})
     * @return an {@link Attributes} implementation with the given value
     */
    private Attributes attributesWithFile(String value) {
        AttributesImpl attrs = new AttributesImpl();
        // The Action class defines FILE_ATTRIBUTE as a static constant.
        // Namespace URI, local name and type are not relevant for this test.
        attrs.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA",
                value == null ? "" : value);
        return attrs;
    }

    @Test
    public void buildCurrentModel_setsFileAttribute_whenPresent() throws Exception {
        SerializeModelAction action = newAction();
        String expectedFile = "my-config.xml";
        Attributes attrs = attributesWithFile(expectedFile);

        Model model = invokeBuildCurrentModel(action, null, "serialize", attrs);

        assertTrue("Returned model should be a SerializeModelModel",
                model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("File attribute should be copied to the model",
                expectedFile, serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_setsFileAttribute_toNull_whenMissing() throws Exception {
        SerializeModelAction action = newAction();
        // No FILE_ATTRIBUTE – an empty AttributesImpl instance
        Attributes attrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, null, "serialize", attrs);

        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull("File attribute should be null when not supplied", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_handlesEmptyFileAttributeValue() throws Exception {
        SerializeModelAction action = newAction();
        Attributes attrs = attributesWithFile("");

        Model model = invokeBuildCurrentModel(action, null, "serialize", attrs);

        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("Empty string should be stored as empty string", "", serializeModel.getFile());
    }

    @Test
    public void buildCurrentModel_returnsDistinctInstances_onMultipleCalls() throws Exception {
        SerializeModelAction action = newAction();
        Attributes attrs = attributesWithFile("file1.xml");

        Model first = invokeBuildCurrentModel(action, null, "serialize", attrs);
        Model second = invokeBuildCurrentModel(action, null, "serialize", attrs);

        assertNotSame("Each call should produce a new model instance", first, second);
        // Both should contain the same file value
        assertEquals(((SerializeModelModel) first).getFile(),
                     ((SerializeModelModel) second).getFile());
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_throwsNPE_whenAttributesIsNull() throws Exception {
        SerializeModelAction action = newAction();
        // Pass a null Attributes reference – the implementation dereferences it,
        // so a NPE is expected.
        invokeBuildCurrentModel(action, null, "serialize", null);
    }
}
