package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SerializeModelActionTest {

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(SerializeModelAction action,
                                          SaxEventInterpretationContext ctx,
                                          String elementName,
                                          Attributes attrs) throws Exception {
        Method m = SerializeModelAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor only needs
     * a {@code Context} and a {@code SaxEventInterpreter}. For the purpose of these tests
     * the behaviour of the context is irrelevant, therefore we pass {@code null} for both.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * -----------------------------------------------------------------------
     * LIST OF PUBLIC METHODS IN SerializeModelAction (inherited from BaseModelAction)
     *
     *   public void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                     String name,
     *                     Attributes attributes) throws ActionException
     *
     *   public void body(SaxEventInterpretationContext ec,
     *                    String body) throws ActionException
     *
     *   public void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *                   String name) throws ActionException
     *
     *   // The class does NOT declare any additional public methods of its own.
     * -----------------------------------------------------------------------
     */

    /**
     * BASIC TEST CASE
     *
     * Verify that {@code buildCurrentModel} creates a {@link SerializeModelModel}
     * and copies the value of the {@code FILE_ATTRIBUTE} into the model.
     */
    @Test
    public void testBuildCurrentModelSetsFileAttribute() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", "my-config.xml");

        // act
        Model model = invokeBuildCurrentModel(action, ctx, "serializeModel", attrs);

        // assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("my-config.xml", serializeModel.getFile());
    }

    /**
     * EDGE CASE: the FILE attribute is missing.
     * The model should still be created, but {@code getFile()} must return {@code null}.
     */
    @Test
    public void testBuildCurrentModelMissingFileAttribute() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // empty attribute list

        // act
        Model model = invokeBuildCurrentModel(action, ctx, "serializeModel", attrs);

        // assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull("File attribute is missing, therefore model.getFile() should be null", serializeModel.getFile());
    }

    /**
     * EDGE CASE: the FILE attribute is present but empty.
     */
    @Test
    public void testBuildCurrentModelEmptyFileAttribute() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", "");

        // act
        Model model = invokeBuildCurrentModel(action, ctx, "serializeModel", attrs);

        // assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("Empty file attribute should be represented as an empty string",
                "", serializeModel.getFile());
    }

    /**
     * EDGE CASE: file name contains special characters (spaces, Unicode).
     */
    @Test
    public void testBuildCurrentModelSpecialCharactersInFile() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String specialFileName = "配置 文件-Ω.xml";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", specialFileName);

        // act
        Model model = invokeBuildCurrentModel(action, ctx, "serializeModel", attrs);

        // assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals(specialFileName, serializeModel.getFile());
    }

    /**
     * EDGE CASE: calling {@code buildCurrentModel} multiple times must return distinct objects.
     */
    @Test
    public void testBuildCurrentModelReturnsNewInstanceEachCall() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", "first.xml");

        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", "second.xml");

        // act
        Model model1 = invokeBuildCurrentModel(action, ctx, "serializeModel", attrs1);
        Model model2 = invokeBuildCurrentModel(action, ctx, "serializeModel", attrs2);

        // assert
        assertNotSame("Each invocation should produce a new Model instance", model1, model2);
        SerializeModelModel sm1 = (SerializeModelModel) model1;
        SerializeModelModel sm2 = (SerializeModelModel) model2;
        assertEquals("first.xml", sm1.getFile());
        assertEquals("second.xml", sm2.getFile());
    }

    /**
     * NEGATIVE TEST: ensure that passing {@code null} for the Attributes argument
     * does NOT throw a NullPointerException. The implementation should behave as if
     * the FILE attribute is missing.
     */
    @Test
    public void testBuildCurrentModelNullAttributesHandledGracefully() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // act
        Model model = invokeBuildCurrentModel(action, ctx, "serializeModel", null);

        // assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull("When Attributes is null, file should be null", serializeModel.getFile());
    }

    /**
     * NEGATIVE TEST: ensure that passing {@code null} for the interpretation context
     * does not cause a failure (the method does not use the context).
     */
    @Test
    public void testBuildCurrentModelNullInterpretationContext() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", "path.xml");

        // act
        Model model = invokeBuildCurrentModel(action, null, "serializeModel", attrs);

        // assert
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("path.xml", serializeModel.getFile());
    }

    /**
     * BASIC TEST for the public {@code begin} method.
     *
     * The default implementation in {@link BaseModelAction} ultimately calls
     * {@code buildCurrentModel}. Here we verify that invoking {@code begin}
     * does not throw and that the model stack inside the interpretation context
     * receives a {@link SerializeModelModel} with the correct file attribute.
     *
     * Note: This test uses the real {@code BaseModelAction#begin} implementation,
     * which pushes the created model onto the context stack.
     */
    @Test
    public void testBeginPushesModelOntoStack() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", "stacked.xml");

        // act
        action.begin(ctx, "serializeModel", attrs);

        // assert
        assertFalse("The model stack should not be empty after begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertThat(top, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) top;
        assertEquals("stacked.xml", serializeModel.getFile());
    }

    /**
     * BASIC TEST for the public {@code body} method.
     *
     * The default implementation in {@link BaseModelAction} does nothing.
     * The test simply verifies that calling it does not throw.
     */
    @Test
    public void testBodyDoesNotThrow() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // act & assert
        action.body(ctx, "any body text"); // should complete without exception
    }

    /**
     * BASIC TEST for the public {@code end} method.
     *
     * The default implementation in {@link BaseModelAction} pops the current model.
     * After a matching {@code begin}, the stack should be empty again.
     */
    @Test
    public void testEndPopsModelFromStack() throws Exception {
        // arrange
        SerializeModelAction action = new SerializeModelAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.FILE_ATTRIBUTE, Action.FILE_ATTRIBUTE, "CDATA", "to-be-popped.xml");

        // push a model via begin
        action.begin(ctx, "serializeModel", attrs);
        assertFalse("Stack must contain a model before end()", ctx.isModelStackEmpty());

        // act
        action.end(ctx, "serializeModel");

        // assert
        assertTrue("Stack must be empty after end()", ctx.isModelStackEmpty());
    }
}
