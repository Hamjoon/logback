package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportActionTest {

    private SaxEventInterpretationContext interpretationContext;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // Context and SaxEventInterpreter are part of logback core but not needed for the logic we test.
        // We create simple Mockito mocks for them.
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Helper subclass exposing the protected methods of {@link ImportAction}
     * so they can be called directly from the test cases.
     */
    private static class TestableImportAction extends ImportAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }

        boolean exposeValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions_WithClassAttribute_ReturnsTrue() {
        // Arrange
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyClass");

        TestableImportAction action = new TestableImportAction();

        // Act
        boolean result = action.exposeValidPreconditions(interpretationContext, "import", attrs);

        // Assert
        assertTrue("validPreconditions should be true when CLASS attribute is present", result);
    }

    @Test
    public void testValidPreconditions_WithoutClassAttribute_ReturnsFalse() {
        // Arrange
        Attributes attrs = Mockito.mock(Attributes.class);
        // CLASS attribute missing → getValue returns null
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        TestableImportAction action = new TestableImportAction();

        // Act
        boolean result = action.exposeValidPreconditions(interpretationContext, "import", attrs);

        // Assert
        assertFalse("validPreconditions should be false when CLASS attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModel_CreatesImportModelWithClassName() {
        // Arrange
        String expectedClassName = "com.example.FooBar";
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(expectedClassName);

        TestableImportAction action = new TestableImportAction();

        // Act
        Model model = action.exposeBuildCurrentModel(interpretationContext, "import", attrs);

        // Assert
        assertThat("Model should be an instance of ImportModel", model, instanceOf(ImportModel.class));
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name should be set on ImportModel", expectedClassName, importModel.getClassName());
    }

    @Test
    public void testBegin_PushesImportModelWhenPreconditionsPass() throws ActionException {
        // Arrange
        String className = "com.example.ValidClass";
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(className);

        ImportAction action = new ImportAction();

        // Pre‑condition: stack must be empty before begin
        assertTrue("Model stack should start empty", interpretationContext.isModelStackEmpty());

        // Act
        action.begin(interpretationContext, "import", attrs);

        // Assert
        assertFalse("Model stack should contain a model after begin", interpretationContext.isModelStackEmpty());

        Model top = interpretationContext.peekModel();
        assertThat("Top model should be an ImportModel", top, instanceOf(ImportModel.class));

        ImportModel importModel = (ImportModel) top;
        assertEquals("ImportModel should have the class name from the attribute", className, importModel.getClassName());
    }

    @Test
    public void testBegin_DoesNotPushModelWhenPreconditionsFail() throws ActionException {
        // Arrange
        Attributes attrs = Mockito.mock(Attributes.class);
        // CLASS attribute missing → preconditions fail
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        ImportAction action = new ImportAction();

        // Act
        action.begin(interpretationContext, "import", attrs);

        // Assert
        assertTrue("Model stack must remain empty when preconditions are not met",
                interpretationContext.isModelStackEmpty());
    }

    @Test
    public void testEnd_PopsModelPushedByBegin() throws ActionException {
        // Arrange
        String className = "com.example.EndTest";
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(className);

        ImportAction action = new ImportAction();

        // Begin pushes a model
        action.begin(interpretationContext, "import", attrs);
        assertFalse("Stack should contain a model after begin", interpretationContext.isModelStackEmpty());

        // Act
        action.end(interpretationContext, "import");

        // Assert
        assertTrue("Stack should be empty after end", interpretationContext.isModelStackEmpty());
    }

    @Test
    public void testBody_IsNoOpAndDoesNotAlterStack() throws ActionException {
        // Arrange
        String className = "com.example.BodyTest";
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(className);

        ImportAction action = new ImportAction();

        // Begin to have a model on the stack
        action.begin(interpretationContext, "import", attrs);
        Model beforeBody = interpretationContext.peekModel();

        // Act
        action.body(interpretationContext, "some inner text");

        // Assert
        Model afterBody = interpretationContext.peekModel();
        assertSame("Calling body must not modify the model stack", beforeBody, afterBody);
    }
}
