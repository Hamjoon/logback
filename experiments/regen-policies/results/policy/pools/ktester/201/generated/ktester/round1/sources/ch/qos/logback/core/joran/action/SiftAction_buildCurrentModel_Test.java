package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.helpers.AttributesImpl;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SiftAction_buildCurrentModel_Test {

    /**
     * The action under test – a concrete subclass that makes the protected
     *  method public for the test.
     */
    private TestableSiftAction siftAction;

    /**
     * Mocked collaborators required for constructing a {@link SaxEventInterpretationContext}.
     */
    @Mock
    private ch.qos.logback.core.Context mockContext;

    @Mock
    private ch.qos.logback.core.joran.spi.SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    /**
     * Instance of the interpretation context used in the test.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Subclass of {@link SiftAction} that exposes the protected
     * {@code buildCurrentModel} method as {@code public} so the test can invoke it.
     */
    private static class TestableSiftAction extends SiftAction {

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String localName, Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, localName, attributes);
        }
    }

    /**
     * A thin wrapper around {@link SaxEventInterpretationContext} that simply
     * forwards the constructor arguments.  This avoids importing the concrete
     * class directly in the test body (which would otherwise require a
     * qualified name for the package‑private constructor).
     */
    private static class SaxEventInterpretContextWrapper extends SaxEventInterpretationContext {

        SaxEventInterpretContextWrapper(ch.qos.logback.core.Context context, ch.qos.logback.core.joran.spi.SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }
    }

    /**
     * Custom subclass of {@link SaxEventInterpretContextWrapper} used to verify
     * that {@code buildCurrentModel} does not depend on the concrete type of the
     * interpretation context.
     */
    private static class CustomInterpretationContext extends SaxEventInterpretContextWrapper {

        // Example of additional state that the real implementation could hold.
        private final String extraInfo = "extra";

        CustomInterpretationContext(ch.qos.logback.core.Context context, ch.qos.logback.core.joran.spi.SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }

        public String getExtraInfo() {
            return extraInfo;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete testable action.
        siftAction = new TestableSiftAction();
        // Build a fresh interpretation context for each test.
        interpretationContext = new SaxEventInterpretContextWrapper(mockContext, mockInterpreter);
    }

    private static Stream<Arguments> provideStandardNullAndMockCases() {
        // Mocks are created lazily inside the test method using Mockito.
        return Stream.of(arguments("Standard case: all arguments non‑null", new SaxEventInterpretContextWrapper(mock(ch.qos.logback.core.Context.class), mock(ch.qos.logback.core.joran.spi.SaxEventInterpreter.class)), "sift", new AttributesImpl()), arguments("Edge case: all arguments null", null, null, null), arguments("Mixed case: mock context, empty localName, mock attributes", mock(SaxEventInterpretationContext.class), "", mock(Attributes.class)));
    }

    private static Stream<Arguments> provideAttributeIgnoranceCases() {
        // AttributesImpl containing several name/value pairs
        AttributesImpl attrsWithValues = new AttributesImpl();
        attrsWithValues.addAttribute("", "", "name1", "CDATA", "value1");
        attrsWithValues.addAttribute("", "", "name2", "CDATA", "value2");
        return Stream.of(arguments("Attributes implementation with several name/value pairs", attrsWithValues), arguments("Null Attributes argument", null));
    }

    private static Stream<Arguments> provideVariousLocalNameCases() {
        return Stream.of(arguments("Upper‑case localName", "SIFT"), arguments("Mixed‑case localName", "Sift"), arguments("Numeric string localName", "12345"), arguments("Special characters localName", "!@#$%"));
    }

    @Test
    void buildCurrentModel_returnsSiftModelInstance() {
        // GIVEN
        String localName = "sift";
        // WHEN
        Model result = siftAction.buildCurrentModel(interpretationContext, localName, mock(Attributes.class));
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof SiftModel, "The returned model should be an instance of SiftModel");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideStandardNullAndMockCases")
    void buildCurrentModel_variousInputs_returnSiftModel(String description, SaxEventInterpretationContext ctx, String localName, Attributes attrs) {
        // WHEN
        Model result = siftAction.buildCurrentModel(ctx, localName, attrs);
        // THEN
        assertNotNull(result, description + " – result must not be null");
        assertTrue(result instanceof SiftModel, description + " – result must be a SiftModel");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_returnsNewInstanceOnEachCall() {
        // GIVEN
        String localName = "sift";
        Attributes attrs = new AttributesImpl();
        // WHEN – call twice with identical arguments
        Model first = siftAction.buildCurrentModel(interpretationContext, localName, attrs);
        Model second = siftAction.buildCurrentModel(interpretationContext, localName, attrs);
        // THEN – both are non‑null SiftModel objects and not the same reference
        assertAll(() -> assertNotNull(first, "First result must not be null"), () -> assertNotNull(second, "Second result must not be null"), () -> assertTrue(first instanceof SiftModel, "First result must be a SiftModel"), () -> assertTrue(second instanceof SiftModel, "Second result must be a SiftModel"), () -> assertNotSame(first, second, "Two invocations must return distinct objects"));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAttributeIgnoranceCases")
    void buildCurrentModel_ignoresAttributeContent(String description, Attributes attrs) {
        // WHEN
        Model result = siftAction.buildCurrentModel(interpretationContext, "sift", attrs);
        // THEN
        assertNotNull(result, description + " – result must not be null");
        assertTrue(result instanceof SiftModel, description + " – result must be a SiftModel");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: localName=''{1}'' – {0}")
    @MethodSource("provideVariousLocalNameCases")
    void buildCurrentModel_variousLocalNames(String description, String localName) {
        // WHEN
        Model result = siftAction.buildCurrentModel(interpretationContext, localName, new AttributesImpl());
        // THEN
        assertNotNull(result, description + " – result must not be null");
        assertTrue(result instanceof SiftModel, description + " – result must be a SiftModel");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildCurrentModel_withCustomInterpretationContext_returnsSiftModel() {
        // GIVEN – a custom subclass that adds extra state (not used by the method)
        CustomInterpretationContext customCtx = new CustomInterpretationContext(mockContext, mockInterpreter);
        String localName = "sift";
        // WHEN
        Model result = siftAction.buildCurrentModel(customCtx, localName, new AttributesImpl());
        // THEN
        assertNotNull(result, "Result must not be null for custom context");
        assertTrue(result instanceof SiftModel, "Result must be a SiftModel for custom context");
    }
}
