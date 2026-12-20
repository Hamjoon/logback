package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SerializeModelActionTest {

    /**
     * Helper that invokes the protected {@code buildCurrentModel} method via reflection.
     *
     * @param action   the {@link SerializeModelAction} instance
     * @param name     the element name supplied to the action (can be any non‑null string)
     * @param attrs    the {@link Attributes} instance to be used
     * @return the {@link Model} produced by the action
     */
    private Model invokeBuildCurrentModel(SerializeModelAction action, String name, Attributes attrs) throws Exception {
        Method method = SerializeModelAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        method.setAccessible(true);
        // The interpretation context is not used by the implementation, so we can safely pass null.
        return (Model) method.invoke(action, null, name, attrs);
    }

    /**
     * Typical use‑case: the {@code file} attribute is present with a normal value.
     */
    @Test
    public void buildCurrentModel_withFileAttribute_returnsModelWithFileSet() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();

        AttributesImpl attrs = new AttributesImpl();
        // Action.FILE_ATTRIBUTE is a public static constant defined in the superclass.
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "output.xml");

        // act
        Model model = invokeBuildCurrentModel(action, "serialize", attrs);

        // assert
        assertTrue("Returned model should be an instance of SerializeModelModel", model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertEquals("The file attribute should be copied verbatim", "output.xml", smm.getFile());
    }

    /**
     * Edge case: the {@code file} attribute is missing. The resulting model should have a {@code null} file.
     */
    @Test
    public void buildCurrentModel_withoutFileAttribute_returnsModelWithNullFile() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        // act
        Model model = invokeBuildCurrentModel(action, "serialize", attrs);

        // assert
        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertNull("File property should be null when the attribute is absent", smm.getFile());
    }

    /**
     * Edge case: the {@code file} attribute is present but empty.
     */
    @Test
    public void buildCurrentModel_withEmptyFileAttribute_returnsModelWithEmptyFile() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "");

        // act
        Model model = invokeBuildCurrentModel(action, "serialize", attrs);

        // assert
        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertEquals("Empty attribute value should be retained as empty string", "", smm.getFile());
    }

    /**
     * Edge case: additional, unrelated attributes are present. They must be ignored.
     */
    @Test
    public void buildCurrentModel_withAdditionalAttributes_ignoresIrrelevantData() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "log.xml");
        attrs.addAttribute("", "", "someOther", "CDATA", "value");
        attrs.addAttribute("", "", "anotherOne", "CDATA", "123");

        // act
        Model model = invokeBuildCurrentModel(action, "serialize", attrs);

        // assert
        assertTrue(model instanceof SerializeModelModel);
        SerializeModelModel smm = (SerializeModelModel) model;
        assertEquals("log.xml", smm.getFile());
        // No way to check that the other attributes were ignored other than ensuring no exception was thrown.
    }

    /**
     * Error scenario: {@code null} is passed for the {@link Attributes} argument.
     * The implementation calls {@code attributes.getValue(...)} and therefore should
     * throw a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_withNullAttributes_throwsNPE() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();

        // act
        invokeBuildCurrentModel(action, "serialize", null);

        // assert is handled by the expected exception
    }

    /**
     * Verify that the method does not alter the supplied {@link Attributes} instance.
     */
    @Test
    public void buildCurrentModel_doesNotMutateAttributes() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", "unchanged.xml");

        // capture state before invocation
        int lengthBefore = attrs.getLength();
        String valueBefore = attrs.getValue(Action.FILE_ATTRIBUTE);

        // act
        Model model = invokeBuildCurrentModel(action, "serialize", attrs);

        // assert
        assertEquals("Attributes length must stay the same", lengthBefore, attrs.getLength());
        assertEquals("Attributes value must stay the same", valueBefore, attrs.getValue(Action.FILE_ATTRIBUTE));
        assertTrue(model instanceof SerializeModelModel);
    }
}
