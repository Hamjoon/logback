package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

// <-- corrected import
@ExtendWith(MockitoExtension.class)
class DefinePropertyAction_validPreconditions_Test {

    private ContextBase context;

//     private StatusChecker checker;

    private DefinePropertyAction action;

    private SaxEventInterpretationContext ic;

    @Mock
    private SaxEventInterpreter // mocked dependency for the interpretation context
    saxEventInterpreter;

    @BeforeEach
    void setupBeforeEach() {
        // initialise Logback context
        context = new ContextBase();
        // create the action under test
        action = new DefinePropertyAction();
        // build the interpretation context used by the action
        ic = new SaxEventInterpretationContext(context, saxEventInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear any status messages that might have been added during a test
        context.getStatusManager().clear();
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with a fresh
     * {@link ContextBase} and a mocked {@link SaxEventInterpreter}.
     */
    private static SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(new ContextBase(), mock(SaxEventInterpreter.class));
    }

    /**
     * Helper that builds a mocked {@link Attributes} instance.
     *
     * @param classValue value (or exception) to be returned by {@code getValue("class")}
     * @param nameValue  value (or exception) to be returned by {@code getValue("name")}
     * @return a Mockito mock of {@link Attributes}
     */
    private static Attributes mockAttributes(Object classValue, Object nameValue) {
        Attributes attrs = mock(Attributes.class);
        // class attribute
        if (classValue instanceof RuntimeException) {
            when(attrs.getValue("class")).thenThrow((RuntimeException) classValue);
        } else {
            when(attrs.getValue("class")).thenReturn((String) classValue);
        }
        // name attribute
        if (nameValue instanceof RuntimeException) {
            when(attrs.getValue("name")).thenThrow((RuntimeException) nameValue);
        } else {
            when(attrs.getValue("name")).thenReturn((String) nameValue);
        }
        // any other attribute is ignored (returns null by default)
        return attrs;
    }

    /**
     * Supplies all test cases.  Each {@link Arguments} entry corresponds to a
     * group from the JSON specification.
     */
    private static Stream<Arguments> provideValidPreconditionsCases() {
        // reusable objects
        SaxEventInterpretationContext validIc = newInterpretationContext();
        return Stream.of(// All required attributes are valid
        Arguments.of("All required attributes are valid", validIc, "define", mockAttributes("com.example.Foo", "myProp"), true, null), // Missing class attribute
        Arguments.of("Missing class attribute", validIc, "define", mockAttributes(null, "myProp"), false, null), // Missing name attribute
        Arguments.of("Missing name attribute", validIc, "define", mockAttributes("com.example.Foo", null), false, null), // Both class and name attributes missing
        Arguments.of("Both class and name attributes missing", validIc, "define", mockAttributes(null, null), false, null), // Invalid attribute values (empty strings)
        Arguments.of("Invalid attribute values (empty strings)", validIc, "define", mockAttributes("", ""), false, null), // Null Attributes object
        Arguments.of("Null Attributes object", validIc, "define", null, false, null), // Validator throws RuntimeException (class validation)
        Arguments.of("Validator throws RuntimeException during class validation", validIc, "define", mockAttributes(new RuntimeException("boom"), "myProp"), null, RuntimeException.class), // Null interpretation context
        Arguments.of("Null interpretation context", null, "define", mockAttributes("com.example.Foo", "myProp"), false, null), // Null element name
        Arguments.of("Null element name", validIc, null, mockAttributes("com.example.Foo", "myProp"), false, null), // Valid attributes with extra irrelevant attribute
        Arguments.of("Valid attributes with extra irrelevant attribute", validIc, "define", mockAttributes("com.example.Foo", "myProp"), true, null), // Class attribute present, name attribute empty string
        Arguments.of("Class attribute present, name attribute empty string", validIc, "define", mockAttributes("com.example.Foo", ""), false, null), // Class attribute empty string, name attribute present
        Arguments.of("Class attribute empty string, name attribute present", validIc, "define", mockAttributes("", "myProp"), false, null), // Attributes with whitespace‑only values
        Arguments.of("Attributes with whitespace‑only values", validIc, "define", mockAttributes("   ", "\t\n"), false, null), // Valid attributes but values contain leading/trailing spaces
        Arguments.of("Valid attributes but values contain leading/trailing spaces", validIc, "define", mockAttributes(" com.example.Foo ", " myProp "), false, null), // Attributes return null for class attribute value
        Arguments.of("Attributes return null for class attribute value", validIc, "define", mockAttributes(null, "myProp"), false, null), // Validator throws RuntimeException during name validation
        Arguments.of("Validator throws RuntimeException during name validation", validIc, "define", mockAttributes("com.example.Foo", new RuntimeException("boom")), null, RuntimeException.class), // Element name different from expected "define"
        Arguments.of("Element name different from expected \"define\"", validIc, "property", mockAttributes("com.example.Foo", "myProp"), true, null), // Malformed class attribute value (invalid Java class name) -> IllegalArgumentException
        Arguments.of("Malformed class attribute value (invalid Java class name)", validIc, "define", mockAttributes("com.example..Foo", "myProp"), null, IllegalArgumentException.class), // Malformed name attribute value (contains illegal characters) -> IllegalArgumentException
        Arguments.of("Malformed name attribute value (contains illegal characters)", validIc, "define", mockAttributes("com.example.Foo", "my prop!"), null, IllegalArgumentException.class), // Attributes.getValue throws RuntimeException during class validation
        Arguments.of("Attributes.getValue throws RuntimeException during class validation", validIc, "define", mockAttributes(new RuntimeException("boom"), "myProp"), null, RuntimeException.class), // Attributes.getValue throws RuntimeException during name validation
        Arguments.of("Attributes.getValue throws RuntimeException during name validation", validIc, "define", mockAttributes("com.example.Foo", new RuntimeException("boom")), null, RuntimeException.class), // PreconditionValidator constructor throws IllegalArgumentException when interpretation context is null
        Arguments.of("PreconditionValidator constructor throws IllegalArgumentException when interpretation context is null", null, "define", mockAttributes("com.example.Foo", "myProp"), null, IllegalArgumentException.class), // PreconditionValidator constructor throws IllegalArgumentException when element name is null
        Arguments.of("PreconditionValidator constructor throws IllegalArgumentException when element name is null", validIc, null, mockAttributes("com.example.Foo", "myProp"), null, IllegalArgumentException.class));
    }

    @Test
    void validPreconditionsWhenAllAttributesPresent() {
        // given
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("class")).thenReturn("ch.qos.logback.core.util.SomeClass");
        when(attrs.getValue("name")).thenReturn("myProp");
        // when
        boolean result = action.validPreconditions(ic, "define", attrs);
        // then
        assertTrue(result, "validPreconditions should return true when both attributes are present");
        // ensure no error status has been recorded
        assertTrue(context.getStatusManager().getCopyOfStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be present for a valid configuration");
    }

    @Test
    void validPreconditionsFailsWhenNameMissing() {
        // given
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("class")).thenReturn("ch.qos.logback.core.util.SomeClass");
        // missing name attribute
        when(attrs.getValue("name")).thenReturn(null);
        // when
        boolean result = action.validPreconditions(ic, "define", attrs);
        // then
        assertFalse(result, "validPreconditions should return false when the name attribute is missing");
        assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Missing attribute [name] in element [define]")), "Expected error status about missing name attribute");
    }

    @Test
    void validPreconditionsFailsWhenClassMissing() {
        // given
        Attributes attrs = mock(Attributes.class);
        // missing class attribute
        when(attrs.getValue("class")).thenReturn(null);
        when(attrs.getValue("name")).thenReturn("myProp");
        // when
        boolean result = action.validPreconditions(ic, "define", attrs);
        // then
        assertFalse(result, "validPreconditions should return false when the class attribute is missing");
        assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Missing attribute [class] in element [define]")), "Expected error status about missing class attribute");
    }

    /**
     * Parameterised test that runs every scenario described in the JSON document.
     *
     * @param description      human‑readable description of the scenario
     * @param ic               the {@link SaxEventInterpretationContext} to pass (may be {@code null})
     * @param elementName      the XML element name (may be {@code null})
     * @param attributes       the {@link Attributes} instance (may be {@code null})
     * @param expectedResult   expected boolean result (ignored when an exception is expected)
     * @param expectedException expected exception type (or {@code null} if no exception)
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideValidPreconditionsCases")
    void testValidPreconditions(String description, SaxEventInterpretationContext ic, String elementName, Attributes attributes, Boolean expectedResult, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // The method is expected to throw – verify the exact type.
            Throwable thrown = assertThrows(expectedException, () -> action.validPreconditions(ic, elementName, attributes), description);
            // optional: log the exception for debugging
            System.out.println("Caught expected exception: " + thrown);
        } else {
            // Normal boolean outcome
            boolean result = action.validPreconditions(ic, elementName, attributes);
            assertEquals(expectedResult, result, description);
            if (Boolean.TRUE.equals(result)) {
                // No error status should have been recorded.
                assertTrue(context.getStatusManager().getCopyOfStatusList().stream().noneMatch(s -> s.getLevel() == Status.ERROR), "No error status should be present for a valid configuration");
            } else {
                // At least one error status must have been recorded.
                assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR), "An error status should be present for an invalid configuration");
            }
        }
    }
}