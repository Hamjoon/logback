package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link SerializeModelAction}.
 *
 * The tests exercise the protected {@code buildCurrentModel} method (via reflection),
 * as well as the public lifecycle methods inherited from {@link BaseModelAction}
 * (begin, body, end). Real objects are used – no custom stubs or subclassing of
 * library classes other than what the API provides.
 */
public class SerializeModelActionTest {

    private SerializeModelAction action;
    private SaxEventInterpretationContext interpretationContext;
    private Attributes attributes;

    @Before
    public void setUp() {
        // Create the action under test
        action = new SerializeModelAction();

        // Build a minimal Context + Interpreter required by the interpretation context
        Context context = new Context();                     // assumes a public no‑arg ctor
        SaxEventInterpreter interpreter = new SaxEventInterpreter(); // assumes a public no‑arg ctor
        interpretationContext = new SaxEventInterpretationContext(context, interpreter);

        // Mock the SAX Attributes object
        attributes = Mockito.mock(Attributes.class);
        // By default return null for any attribute; individual tests will override as needed
        Mockito.when(attributes.getValue(Mockito.anyString())).thenReturn(null);
    }

    /**
     * Helper that invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(String elementName, Attributes attrs) throws Exception {
        java.lang.reflect.Method method = SerializeModelAction.class
                .getDeclaredMethod("buildCurrentModel",
                        SaxEventInterpretationContext.class,
                        String.class,
                        Attributes.class);
        method.setAccessible(true);
        return (Model) method.invoke(action, interpretationContext, elementName, attrs);
    }

    @Test
    public void testBuildCurrentModelCreatesSerializeModelModelAndSetsFile() throws Exception {
        // Arrange – attribute contains a file name
        final String expectedFile = "my-config.xml";
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn(expectedFile);

        // Act
        Model model = invokeBuildCurrentModel("serialize", attributes);

        // Assert – the returned model must be a SerializeModelModel with the correct file set
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("File attribute should be transferred to the model",
                expectedFile, serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelHandlesMissingFileAttributeGracefully() throws Exception {
        // Arrange – attributes return null for FILE_ATTRIBUTE (default behaviour)

        // Act
        Model model = invokeBuildCurrentModel("serialize", attributes);

        // Assert – model is still created and its file property is null
        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertNull("Missing file attribute should result in a null file property", serializeModel.getFile());
    }

    @Test
    public void testBeginPushesModelOntoStackWithCorrectFile() throws ActionException {
        // Arrange
        final String fileName = "target.xml";
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn(fileName);

        // Act
        action.begin(interpretationContext, "serialize", attributes);

        // Assert – the model stack now contains a SerializeModelModel with the expected file
        assertFalse("Model stack should not be empty after begin()", interpretationContext.isModelStackEmpty());
        Model top = interpretationContext.peekModel();
        assertThat(top, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) top;
        assertEquals("File attribute should be stored in the model pushed by begin()", fileName, serializeModel.getFile());
    }

    @Test
    public void testEndPopsModelFromStack() throws ActionException {
        // Arrange – push a model via begin()
        final String fileName = "pop-test.xml";
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn(fileName);
        action.begin(interpretationContext, "serialize", attributes);
        assertFalse("Pre‑condition: stack must contain a model before end()", interpretationContext.isModelStackEmpty());

        // Act
        action.end(interpretationContext, "serialize");

        // Assert – stack should be empty after end()
        assertTrue("Model stack should be empty after end()", interpretationContext.isModelStackEmpty());
    }

    @Test
    public void testBodyDoesNotAlterModel() throws ActionException {
        // Arrange – initialise a model on the stack
        final String fileName = "body-test.xml";
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn(fileName);
        action.begin(interpretationContext, "serialize", attributes);
        Model beforeBody = interpretationContext.peekModel();

        // Act – call body with arbitrary text
        action.body(interpretationContext, "some body text that should be ignored");

        // Assert – the model instance is unchanged (same reference, same file)
        Model afterBody = interpretationContext.peekModel();
        assertSame("Body processing must not replace the model on the stack", beforeBody, afterBody);
        assertEquals("File value must remain unchanged after body()", fileName,
                ((SerializeModelModel) afterBody).getFile());
    }

    @Test
    public void testFullLifecycleDoesNotThrow() throws ActionException {
        // This test runs the full typical lifecycle (begin → body → end) ensuring that
        // no unexpected exceptions are thrown and the stack ends up empty.
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn("full-cycle.xml");

        // begin
        action.begin(interpretationContext, "serialize", attributes);
        assertFalse("Stack should contain a model after begin()", interpretationContext.isModelStackEmpty());

        // body (optional)
        action.body(interpretationContext, "irrelevant body");

        // end
        action.end(interpretationContext, "serialize");
        assertTrue("Stack must be empty after end()", interpretationContext.isModelStackEmpty());
    }
}
