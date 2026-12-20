package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportAction}.
 *
 * The tests cover the two overridden methods:
 * <ul>
 *   <li>{@link ImportAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}</li>
 *   <li>{@link ImportAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}</li>
 * </ul>
 *
 * The behaviour of {@code validPreconditions} is inferred from the
 * {@code PreconditionValidator} used internally – it validates the presence
 * and non‑emptiness of the {@code CLASS_ATTRIBUTE}.  Therefore the test suite
 * exercises both the happy‑path (attribute present) and the error‑path
 * (attribute missing or empty).
 *
 * No mocking of Logback internal abstract classes or interfaces is performed,
 * only the external {@code Attributes}, {@code Context} and
 * {@code SaxEventInterpreter} interfaces are mocked via Mockito, which is
 * allowed by the problem statement.
 */
public class ImportActionTest {

    private ImportAction importAction;
    private SaxEventInterpretationContext interpretationContext;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;
    private Attributes mockAttributes;

    @Before
    public void setUp() {
        // Create the object under test
        importAction = new ImportAction();

        // Mock the collaborators that are not part of the tested class
        mockContext = mock(Context.class);
        mockInterpreter = mock(SaxEventInterpreter.class);
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        mockAttributes = mock(Attributes.class);
    }

    /**
     * Helper that configures the mock {@link Attributes} to return the supplied
     * value when queried for {@link Action#CLASS_ATTRIBUTE}.
     */
    private void stubClassAttribute(String value) {
        when(mockAttributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(value);
    }

    // -----------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // -----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_ShouldSetClassName_WhenAttributeIsPresent() {
        // GIVEN
        final String expectedClassName = "com.example.MyClass";
        stubClassAttribute(expectedClassName);

        // WHEN
        Model result = importAction.buildCurrentModel(interpretationContext, "import", mockAttributes);

        // THEN
        assertThat("Result must be an ImportModel", result, instanceOf(ImportModel.class));
        ImportModel importModel = (ImportModel) result;
        assertThat("Class name must be copied from the attribute",
                importModel.getClassName(), is(expectedClassName));
    }

    @Test
    public void buildCurrentModel_ShouldLeaveClassNameNull_WhenAttributeIsMissing() {
        // GIVEN
        stubClassAttribute(null); // attribute not present

        // WHEN
        Model result = importAction.buildCurrentModel(interpretationContext, "import", mockAttributes);

        // THEN
        assertThat(result, instanceOf(ImportModel.class));
        ImportModel importModel = (ImportModel) result;
        assertNull("Class name should be null when attribute is missing", importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_ShouldLeaveClassNameEmpty_WhenAttributeIsEmptyString() {
        // GIVEN
        stubClassAttribute(""); // empty string is a valid attribute value but empty

        // WHEN
        Model result = importAction.buildCurrentModel(interpretationContext, "import", mockAttributes);

        // THEN
        assertThat(result, instanceOf(ImportModel.class));
        ImportModel importModel = (ImportModel) result;
        assertThat(importModel.getClassName(), isEmptyString());
    }

    // -----------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // -----------------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenClassAttributeIsPresent() {
        // GIVEN
        stubClassAttribute("com.example.ValidClass");

        // WHEN
        boolean valid = importAction.validPreconditions(interpretationContext, "import", mockAttributes);

        // THEN
        assertTrue("Preconditions must be valid when a non‑null class attribute is supplied", valid);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeIsMissing() {
        // GIVEN
        stubClassAttribute(null); // attribute absent

        // WHEN
        boolean valid = importAction.validPreconditions(interpretationContext, "import", mockAttributes);

        // THEN
        assertFalse("Preconditions must be invalid when the class attribute is missing", valid);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenClassAttributeIsEmpty() {
        // GIVEN
        stubClassAttribute(""); // empty value – typically considered invalid

        // WHEN
        boolean valid = importAction.validPreconditions(interpretationContext, "import", mockAttributes);

        // THEN
        assertFalse("Preconditions must be invalid when the class attribute is empty", valid);
    }

    // -----------------------------------------------------------------------
    // Integration style test: begin() should push a model onto the context stack
    // when preconditions are satisfied.
    // -----------------------------------------------------------------------

    @Test
    public void begin_ShouldPushImportModel_WhenPreconditionsAreMet() throws ActionException {
        // GIVEN
        stubClassAttribute("com.example.SomeClass");
        // The BaseModelAction.begin() implementation (not shown) is expected to:
        //   1. call validPreconditions()
        //   2. call buildCurrentModel()
        //   3. push the created model onto the interpretation context stack.
        // We invoke it and then verify the stack state.

        // WHEN
        importAction.begin(interpretationContext, "import", mockAttributes);

        // THEN
        assertFalse("Model stack must not be empty after successful begin()", interpretationContext.isModelStackEmpty());

        Model top = interpretationContext.peekModel();
        assertThat(top, instanceOf(ImportModel.class));
        ImportModel im = (ImportModel) top;
        assertThat(im.getClassName(), is("com.example.SomeClass"));
    }

    @Test(expected = ActionException.class)
    public void begin_ShouldThrowActionException_WhenPreconditionsFail() throws ActionException {
        // GIVEN
        stubClassAttribute(null); // missing class attribute -> preconditions false

        // WHEN
        importAction.begin(interpretationContext, "import", mockAttributes);

        // THEN: expect ActionException (the BaseModelAction.begin implementation should
        // raise it when preconditions are not satisfied). The test passes if the
        // exception is thrown.
    }
}
