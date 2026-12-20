package ch.qos.logback.core.joran.action;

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

    private ImportActionTestable action;
    private SaxEventInterpretationContext context;
    private Attributes attributes;

    /**
     * A tiny concrete subclass that exposes the protected methods of {@link ImportAction}
     * so that they can be invoked from the test code.
     */
    private static class ImportActionTestable extends ImportAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes atts) {
            return super.validPreconditions(ic, name, atts);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes atts) {
            return super.buildCurrentModel(ic, name, atts);
        }
    }

    @Before
    public void setUp() {
        // Create a mock Context – Context is a concrete class, so mocking it is allowed.
        Context mockContext = Mockito.mock(Context.class);
        // Create a mock SaxEventInterpreter – also a concrete class.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        // Build the interpretation context using the real constructor.
        context = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Mock Attributes – we will configure its behaviour in each test.
        attributes = Mockito.mock(Attributes.class);

        // Initialise the action under test.
        action = new ImportActionTestable();
    }

    @Test
    public void testBuildCurrentModelCreatesImportModelWithClassName() {
        // Arrange: the CLASS_ATTRIBUTE constant is defined in Action.
        String expectedClassName = "com.example.MyConfig";
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(expectedClassName);

        // Act
        Model model = action.callBuildCurrentModel(context, "import", attributes);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name should be set from the attribute", expectedClassName, importModel.getClassName());
    }

    @Test
    public void testValidPreconditionsReturnsTrueWhenClassAttributePresent() {
        // Arrange: provide a non‑null class attribute value.
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("some.Class");

        // Act
        boolean result = action.callValidPreconditions(context, "import", attributes);

        // Assert
        // The PreconditionValidator used inside ImportAction validates the presence of the
        // CLASS_ATTRIBUTE. When it is present the validator marks the pre‑conditions as valid.
        assertTrue("Preconditions should be valid when CLASS_ATTRIBUTE is present", result);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenClassAttributeMissing() {
        // Arrange: CLASS_ATTRIBUTE is missing (null).
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        // Act
        boolean result = action.callValidPreconditions(context, "import", attributes);

        // Assert
        // When the class attribute is missing the validator should flag the pre‑conditions as invalid.
        assertFalse("Preconditions should be invalid when CLASS_ATTRIBUTE is missing", result);
    }

    @Test
    public void testValidPreconditionsHandlesNullAttributesGracefully() {
        // Arrange: pass a null Attributes reference – this is a defensive test.
        // The implementation should not throw a NullPointerException; it should simply return false.
        // (The actual validator implementation treats a null attribute map as invalid.)
        // No stubbing required because the reference itself is null.

        // Act
        boolean result = action.callValidPreconditions(context, "import", null);

        // Assert
        assertFalse("Preconditions should be invalid when Attributes is null", result);
    }

    @Test
    public void testBuildCurrentModelHandlesMissingClassAttribute() {
        // Arrange: CLASS_ATTRIBUTE returns null.
        Mockito.when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        // Act
        Model model = action.callBuildCurrentModel(context, "import", attributes);

        // Assert
        assertNotNull("Model must still be created even if class attribute is missing", model);
        assertTrue("Model should be an ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when attribute is missing", importModel.getClassName());
    }
}
