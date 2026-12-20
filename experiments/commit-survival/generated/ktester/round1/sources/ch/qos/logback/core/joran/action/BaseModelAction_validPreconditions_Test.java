package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.helpers.AttributesImpl;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_validPreconditions_Test {

    /**
     * Instance of the concrete action used in the tests.
     */
    private TestModelAction action;

    /**
     * Mocked {@link SaxEventInterpretationContext} dependencies.
     */
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * The interpretation context that will be passed to the method under test.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Mocked SAX attributes.
     */
    @Mock
    private Attributes mockAttributes;

    // for closing MockitoAnnotations
    private AutoCloseable mocksCloser;

    /**
     * Concrete implementation of the abstract {@link BaseModelAction}.
     */
    private static class TestModelAction extends BaseModelAction {

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // For the purpose of these tests the model is not needed.
            return null;
        }

        // Expose the protected method for testing (optional – we can also call via reflection,
        // but invoking through the subclass is sufficient because the method is protected).
        boolean invokeValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required because we are not using field injection via @ExtendWith only)
        mocksCloser = MockitoAnnotations.openMocks(this);
        // Create the concrete action instance.
        action = new TestModelAction();
        // Build a real SaxEventInterpretationContext using the mocked Context and Interpreter.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset mocks to avoid interaction leakage between tests.
        reset(mockContext, mockInterpreter, mockAttributes);
        // Close the Mockito openMocks resource.
        mocksCloser.close();
    }

    /**
     * Supplies the arguments for {@link #testValidPreconditionsAlwaysTrue(Boolean, String, Attributes, String)}.
     * The data mirrors the JSON test cases.
     */
    private Stream<Arguments> validPreconditionsArguments() {
        return Stream.of(// Typical non‑null inputs: a fresh interpretation context, a regular element name and an empty Attributes implementation.
        Arguments.of(true, "appender", new AttributesImpl(), "Typical non‑null inputs: a fresh interpretation context, a regular element name and an empty Attributes implementation."), // Null interpretation context with a valid name and attributes.
        Arguments.of(false, "logger", new AttributesImpl(), "Null interpretation context with a valid name and attributes."), // Null element name while context and attributes are present.
        Arguments.of(true, null, new AttributesImpl(), "Null element name while context and attributes are present."), // Empty string as element name; still a valid precondition according to the stub implementation.
        Arguments.of(true, "", new AttributesImpl(), "Empty string as element name; still a valid precondition according to the stub implementation."), // Null Attributes object; the method does not inspect attributes and should simply return true.
        Arguments.of(true, "root", null, "Null Attributes object; the method does not inspect attributes and should simply return true."), // All parameters are null. Even in this extreme case the base implementation must return true without throwing.
        Arguments.of(false, null, null, "All parameters are null. Even in this extreme case the base implementation must return true without throwing."));
    }

    /**
     * The default implementation of {@code validPreconditions} in {@link BaseModelAction}
     * always returns {@code true}. This test verifies that behaviour for a typical set
     * of arguments and also ensures that the method does not throw any unexpected
     * exceptions.
     */
    @Test
    void validPreconditions_alwaysReturnsTrue() {
        // GIVEN
        String elementName = "someElement";
        // WHEN
        boolean result = action.invokeValidPreconditions(interpretationContext, elementName, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should always return true for the base implementation");
    }

    /**
     * Verify that the method tolerates {@code null} values for the element name
     * and attributes without throwing a {@link NullPointerException}.
     */
    @Test
    void validPreconditions_acceptsNullParameters() {
        // GIVEN
        String nullName = null;
        Attributes nullAttrs = null;
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            boolean result = action.invokeValidPreconditions(interpretationContext, nullName, nullAttrs);
            assertTrue(result, "Even with null parameters the method should return true");
        });
    }

    /**
     * Parameterized test that covers the exhaustive list of scenarios described
     * in the supplied JSON test cases. Each case varies the combination of
     * interpretation context, element name and attributes (including {@code null}
     * values). The expected result is always {@code true}.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validPreconditionsArguments")
    void testValidPreconditionsAlwaysTrue(Boolean useContext, String name, Attributes attrs, String description) {
        // Build a fresh context only when the test case requires it.
        SaxEventInterpretationContext ctx = useContext ? new SaxEventInterpretationContext(mockContext, mockInterpreter) : null;
        // The base implementation should always return true and never throw.
        assertTrue(action.invokeValidPreconditions(ctx, name, attrs), description);
    }
}
