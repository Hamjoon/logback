package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelActionTest {

    private SerializeModelAction action;
    private Attributes attributes;

    @Before
    public void setUp() {
        action = new SerializeModelAction();
        attributes = Mockito.mock(Attributes.class);
    }

    @After
    public void tearDown() {
        action = null;
        attributes = null;
    }

    /**
     * Helper that invokes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(String elementName) throws Exception {
        Method method = SerializeModelAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        method.setAccessible(true);
        // The SaxEventInterpretationContext argument is not used by the implementation,
        // therefore we can safely pass {@code null}.
        return (Model) method.invoke(action, (SaxEventInterpretationContext) null, elementName, attributes);
    }

    @Test
    public void testBuildCurrentModelSetsFileAttributeWhenPresent() throws Exception {
        String expectedFile = "target/config.xml";
        // Mock the attributes to return the expected file name for the FILE_ATTRIBUTE key.
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn(expectedFile);

        Model model = invokeBuildCurrentModel("serializeModel");

        // Verify that the returned model is a SerializeModelModel instance.
        assertThat(model, instanceOf(SerializeModelModel.class));

        SerializeModelModel serializeModel = (SerializeModelModel) model;
        // The file attribute should be set exactly to the value supplied by the Attributes mock.
        assertEquals("File attribute should be transferred to the model", expectedFile, serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelHandlesMissingFileAttributeGracefully() throws Exception {
        // When the attribute is missing the underlying call returns {@code null}.
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn(null);

        Model model = invokeBuildCurrentModel("serializeModel");

        assertThat(model, instanceOf(SerializeModelModel.class));

        SerializeModelModel serializeModel = (SerializeModelModel) model;
        // The model's file property should be {@code null} when the attribute is absent.
        assertNull("File attribute missing should result in null file property", serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelWithEmptyFileAttribute() throws Exception {
        // An empty string is a legitimate value that should be preserved.
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn("");

        Model model = invokeBuildCurrentModel("serializeModel");

        assertThat(model, instanceOf(SerializeModelModel.class));

        SerializeModelModel serializeModel = (SerializeModelModel) model;
        assertEquals("Empty file attribute should be stored as empty string", "", serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelReturnsNewInstanceOnEachCall() throws Exception {
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn("file1.xml");
        Model first = invokeBuildCurrentModel("node");
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn("file2.xml");
        Model second = invokeBuildCurrentModel("node");

        // The two calls must produce distinct objects (no caching).
        assertNotSame("Each invocation should create a new model instance", first, second);
        // Both must be of the correct concrete type.
        assertThat(first, instanceOf(SerializeModelModel.class));
        assertThat(second, instanceOf(SerializeModelModel.class));
        // And the file values must correspond to the respective attribute values.
        assertEquals("file1.xml", ((SerializeModelModel) first).getFile());
        assertEquals("file2.xml", ((SerializeModelModel) second).getFile());
    }

    @Test
    public void testBuildCurrentModelIgnoresOtherAttributes() throws Exception {
        // Populate the mock with an unrelated attribute; it should have no effect.
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn("myfile.xml");
        Mockito.when(attributes.getValue("someOtherAttribute")).thenReturn("someValue");

        Model model = invokeBuildCurrentModel("node");

        assertThat(model, instanceOf(SerializeModelModel.class));
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        // Only the FILE_ATTRIBUTE is considered; other attributes are ignored.
        assertEquals("myfile.xml", serializeModel.getFile());
    }

    @Test
    public void testBuildCurrentModelDoesNotSetTagOrLineNumber() throws Exception {
        Mockito.when(attributes.getValue(Action.FILE_ATTRIBUTE)).thenReturn("config.xml");

        Model model = invokeBuildCurrentModel("node");

        // The base Model implementation defaults tag and line number to null/0.
        assertNull("Tag should be null by default", model.getTag());
        assertEquals("Line number should be 0 by default", 0, model.getLineNumber());
    }
}
