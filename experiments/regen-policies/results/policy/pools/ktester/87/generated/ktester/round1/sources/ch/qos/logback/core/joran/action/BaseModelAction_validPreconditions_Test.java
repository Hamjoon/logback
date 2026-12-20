package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_validPreconditions_Test {

    // --------------------------------------------------------------------- //
    @Mock
    SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    Attributes mockAttributes;

    /**
     * Instance of the concrete test subclass.
     */
    private TestModelAction testAction;

    /**
     * Concrete subclass used only for testing the protected behaviour.
     */
    private static class TestModelAction extends BaseModelAction {

        @Override
        public void begin(SaxEventInterpretationContext saxEventInterpretationContext, String name, Attributes attributes) throws ActionException {
            // No‑op for the test
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            // No‑op for the test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // Return a dummy model – null is acceptable for the purpose of this test
            return null;
        }

        @Override
        public void end(SaxEventInterpretationContext saxEventInterpretationContext, String name) throws ActionException {
            // No‑op for the test
        }

        /**
         * Expose the protected method for test code.
         */
        boolean invokeValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        testAction = new TestModelAction();
    }

    /**
     * Provides the cases from the “always returns true” group.
     */
    static Stream<Arguments> alwaysTrueCases() {
        // 1. All arguments null
        Arguments case1 = Arguments.of("All arguments are null – the method should still return true and not throw any exception.", null, null, null);
        // 2. Empty name, valid context, null attributes
        SaxEventInterpretationContext ctx2 = mock(SaxEventInterpretationContext.class);
        Arguments case2 = Arguments.of("Empty element name with a valid context and no attributes – verify the method returns true.", ctx2, "", null);
        // 3. Typical non‑empty name with a mock Attributes (no behaviour needed)
        SaxEventInterpretationContext ctx3 = mock(SaxEventInterpretationContext.class);
        Attributes attrs3 = mock(Attributes.class);
        Arguments case3 = Arguments.of("Typical non‑empty name and a mock Attributes object – method must still return true.", ctx3, "appender", attrs3);
        // 4. Context object whose toString() throws an exception
        // Create a concrete subclass that overrides toString() to throw.
        SaxEventInterpretationContext ctx4 = new SaxEventInterpretationContext(null, null) {

            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        Attributes attrs4 = mock(Attributes.class);
        // arbitrary, not used
        when(attrs4.getLength()).thenReturn(5);
        Arguments case4 = Arguments.of("Context object throws on toString(); validPreconditions should simply return true without interacting with the parameters.", ctx4, "logger", attrs4);
        // 5. Very long (≈10 000) element name containing illegal XML characters
        SaxEventInterpretationContext ctx5 = new SaxEventInterpretationContext(null, null);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append("<invalid>");
        }
        Arguments case5 = Arguments.of("Name containing characters that would be illegal in XML is still accepted because the method does not validate the content.", ctx5, sb.toString(), null);
        return Stream.of(case1, case2, case3, case4, case5);
    }

    /**
     * Provides the cases from the “attribute edge cases” group.
     */
    static Stream<Arguments> attributeEdgeCases() {
        // 1. Attributes reports zero attributes
        SaxEventInterpretationContext ctx1 = mock(SaxEventInterpretationContext.class);
        Attributes attrs1 = mock(Attributes.class);
        when(attrs1.getLength()).thenReturn(0);
        Arguments case1 = Arguments.of("Attributes object reports zero attributes; method should still return true.", ctx1, "configuration", attrs1);
        // 2. Attributes.getLength() throws RuntimeException
        SaxEventInterpretationContext ctx2 = mock(SaxEventInterpretationContext.class);
        Attributes attrs2 = mock(Attributes.class);
        when(attrs2.getLength()).thenThrow(new RuntimeException("boom"));
        Arguments case2 = Arguments.of("Attributes mock throws an exception on getLength(); validPreconditions must ignore it and return true.", ctx2, "root", attrs2);
        // 3. Whitespace‑only element name, null attributes
        SaxEventInterpretationContext ctx3 = mock(SaxEventInterpretationContext.class);
        Arguments case3 = Arguments.of("Element name consists only of whitespace; method does not validate content and returns true.", ctx3, "   ", null);
        // 4. Very long element name (≈10 000 characters) with a real context
        SaxEventInterpretationContext ctx4 = new SaxEventInterpretationContext(null, null);
        // approx 10 000 characters
        String longName = "%s".repeat(2000);
        Arguments case4 = Arguments.of("Very long element name (≈10 000 characters) – method should still return true without processing length.", ctx4, longName, null);
        return Stream.of(case1, case2, case3, case4);
    }

    @Test
    void validPreconditions_returnsTrue_forTypicalArguments() {
        // GIVEN
        String elementName = "sampleElement";
        // WHEN
        boolean result = testAction.invokeValidPreconditions(mockInterpretationContext, elementName, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should always return true for the default implementation");
    }

    @Test
    void validPreconditions_returnsTrue_whenArgumentsAreNull() {
        // GIVEN
        // All arguments are deliberately set to null to verify null‑safety.
        // WHEN
        boolean result = testAction.invokeValidPreconditions(null, null, null);
        // THEN
        assertTrue(result, "validPreconditions should return true even when supplied with null arguments");
    }

    /**
     * Group: “validPreconditions - always returns true”.
     * The method is expected to return {@code true} for every combination of arguments,
     * regardless of their content or any side‑effects they might have.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("alwaysTrueCases")
    void validPreconditions_alwaysReturnsTrue(String description, SaxEventInterpretationContext intercon, String name, Attributes attributes) {
        // WHEN
        boolean result = testAction.invokeValidPreconditions(intercon, name, attributes);
        // THEN
        assertTrue(result, description);
    }

    /**
     * Group: “validPreconditions - attribute edge cases”.
     * Even pathological {@link Attributes} implementations must not affect the outcome.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("attributeEdgeCases")
    void validPreconditions_attributeEdgeCases(String description, SaxEventInterpretationContext intercon, String name, Attributes attributes) {
        // WHEN
        boolean result = testAction.invokeValidPreconditions(intercon, name, attributes);
        // THEN
        assertTrue(result, description);
    }
}
