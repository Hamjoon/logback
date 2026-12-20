package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ParamAction_validPreconditions_Test {

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    private TestableParamAction paramAction;

    // shadows the original implementation when the tests are executed.
    public static class PreconditionValidator {

        private final ParamAction action;

        private final SaxEventInterpretationContext ctx;

        private final String name;

        private final Attributes attrs;

        public PreconditionValidator(ParamAction action, SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            this.action = action;
            this.ctx = ctx;
            this.name = name;
            this.attrs = attrs;
            // expose the instance for the test to verify that the constructor was called
            lastInstance = this;
        }

        public void validateNameAttribute() {
            nameValidated = true;
        }

        public void validateValueAttribute() {
            valueValidated = true;
        }

        public boolean isValid() {
            return valid;
        }

        // -----------------------------------------------------------------
        // Test‑only static state – cleared before each test.
        // -----------------------------------------------------------------
        static PreconditionValidator lastInstance;

        static boolean nameValidated;

        static boolean valueValidated;

        static boolean valid = true;

        static void reset() {
            lastInstance = null;
            nameValidated = false;
            valueValidated = false;
            valid = true;
        }
    }

    /**
     * A concrete {@code ParamAction} that records warnings instead of logging them.
     */
    private static class TestableParamAction extends ParamAction {

        final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            // changed visibility to public to match ContextAware
            warnings.add(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the validator stub state.
        PreconditionValidator.reset();
        // Initialise the action under test.
        paramAction = new TestableParamAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no stray state leaks between tests.
        PreconditionValidator.reset();
        paramAction.warnings.clear();
    }

    private static Stream<Arguments> providePreconditionScenarios() {
        // Create generic mock objects for the non‑null cases.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);
        return Stream.of(Arguments.of("Valid preconditions – validator returns true", ctx, "param", attrs, true, false), Arguments.of("Valid preconditions – validator returns false", ctx, "param", attrs, false, false), Arguments.of("Null interpretation context", null, "param", attrs, null, true), Arguments.of("Null element name", ctx, null, attrs, null, true), Arguments.of("Null attributes", ctx, "param", null, null, true));
    }

    @Test
    void validPreconditionsReturnsTrueWhenValidatorIsValid() {
        // Arrange
        // force the stub to report a valid state
        PreconditionValidator.valid = true;
        String elementName = "param";
        // Act
        boolean result = paramAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
        // Assert
        assertTrue(result, "Method should return true when the validator reports valid");
        assertTrue(PreconditionValidator.nameValidated, "validateNameAttribute should have been invoked");
        assertTrue(PreconditionValidator.valueValidated, "validateValueAttribute should have been invoked");
        assertEquals(2, paramAction.warnings.size(), "Two deprecation warnings are expected");
        // The exact warning texts are defined in the production code.
        assertTrue(paramAction.warnings.get(0).contains("<param> element is deprecated"), "First warning should mention deprecation");
        assertTrue(paramAction.warnings.get(1).contains(CoreConstants.CODES_URL), "Second warning should contain the documentation URL");
    }

    @Test
    void validPreconditionsReturnsFalseWhenValidatorIsInvalid() {
        // Arrange
        // force the stub to report an invalid state
        PreconditionValidator.valid = false;
        String elementName = "param";
        // Act
        boolean result = paramAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
        // Assert
        assertFalse(result, "Method should return false when the validator reports invalid");
        assertTrue(PreconditionValidator.nameValidated, "validateNameAttribute should have been invoked");
        assertTrue(PreconditionValidator.valueValidated, "validateValueAttribute should have been invoked");
        assertEquals(2, paramAction.warnings.size(), "Even on failure the deprecation warnings should be emitted");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("providePreconditionScenarios")
    void validPreconditionsScenarios(String description, SaxEventInterpretationContext ctx, String elementName, Attributes attrs, Boolean validatorResult, boolean expectException) {
        if (!expectException && validatorResult != null) {
            PreconditionValidator.valid = validatorResult;
        }
        if (expectException) {
            assertThrows(NullPointerException.class, () -> paramAction.validPreconditions(ctx, elementName, attrs), "A NullPointerException is expected for null arguments");
        } else {
            boolean result = paramAction.validPreconditions(ctx, elementName, attrs);
            assertEquals(validatorResult, result, "Method should return the validator's validity flag");
            assertTrue(PreconditionValidator.nameValidated, "validateNameAttribute should have been invoked");
            assertTrue(PreconditionValidator.valueValidated, "validateValueAttribute should have been invoked");
            assertEquals(2, paramAction.warnings.size(), "Two deprecation warnings are expected");
            assertTrue(paramAction.warnings.get(0).contains("<param> element is deprecated"), "First warning should mention deprecation");
            assertTrue(paramAction.warnings.get(1).contains(CoreConstants.CODES_URL), "Second warning should contain the documentation URL");
        }
    }
}
