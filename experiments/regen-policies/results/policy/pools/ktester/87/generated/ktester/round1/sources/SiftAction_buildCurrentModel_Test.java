package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftAction_buildCurrentModel_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    // ----- Objects under test -----------------------------------------------
    private SaxEventInterpretationContext interpretationContext;

    private SiftAction siftAction;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real SaxEventInterpretationContext using the mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // The class under test – SiftAction – can be instantiated directly.
        siftAction = new SiftAction();
    }

    /**
     * Supplies combinations of arguments for the parameterized test.
     * <ul>
     *   <li>localName: null, empty string, typical value</li>
     *   <li>attributes: null, mock instance</li>
     *   <li>interpretationContext: null, real instance</li>
     * </ul>
     */
    private static Stream<Arguments> provideParameters() {
        // Re‑use a real SaxEventInterpretationContext created with dummy mocks.
        // The actual mocks are not needed for the method logic, but they allow us
        // to construct a valid context object.
        // not used, can be null
        Context dummyContext = null;
        // not used, can be null
        SaxEventInterpreter dummyInterpreter = null;
        SaxEventInterpretationContext realCtx = new SaxEventInterpretationContext(dummyContext, dummyInterpreter);
        return Stream.of(Arguments.of(null, null, null), Arguments.of(null, null, realCtx), Arguments.of(null, mockAttributesStatic(), null), Arguments.of("", null, null), Arguments.of("", mockAttributesStatic(), realCtx), Arguments.of("sift", null, null), Arguments.of("sift", mockAttributesStatic(), realCtx));
    }

    /**
     * Helper to provide a static mock {@link Attributes} instance for the
     * {@code provideParameters} method. Using a static method avoids the need
     * for Mockito injection in a static context.
     */
    private static Attributes mockAttributesStatic() {
        // Simple stub implementation – no behaviour required.
        return new Attributes() {

            @Override
            public int getLength() {
                return 0;
            }

            @Override
            public String getURI(int index) {
                return null;
            }

            @Override
            public String getLocalName(int index) {
                return null;
            }

            @Override
            public String getQName(int index) {
                return null;
            }

            @Override
            public String getType(int index) {
                return null;
            }

            @Override
            public String getValue(int index) {
                return null;
            }

            @Override
            public int getIndex(String uri, String localName) {
                return -1;
            }

            @Override
            public int getIndex(String qName) {
                return -1;
            }

            @Override
            public String getType(String uri, String localName) {
                return null;
            }

            @Override
            public String getType(String qName) {
                return null;
            }

            @Override
            public String getValue(String uri, String localName) {
                return null;
            }

            @Override
            public String getValue(String qName) {
                return null;
            }
        };
    }

    // ------------------------------------------------------------------------
    @Test
    void testBuildCurrentModelReturnsSiftModel() {
        // GIVEN – the local name and attributes (attributes are not used by the method,
        // but we provide a mock to satisfy the signature)
        String localName = "sift";
        // WHEN – the method under test is invoked
        Model result = siftAction.buildCurrentModel(interpretationContext, localName, mockAttributes);
        // THEN – a non‑null SiftModel instance must be returned
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof SiftModel, "The returned model should be an instance of SiftModel");
    }

    /**
     * Parameterized test that exercises the method with a matrix of possible
     * argument values, including {@code null}s. The method does not depend on
     * any of the arguments, so all combinations should succeed and yield a
     * fresh {@link SiftModel}.
     */
    @ParameterizedTest(name = "[{index}] localName={0}, attributes={1}, context={2}")
    @MethodSource("provideParameters")
    void testBuildCurrentModelWithVariousInputs(String localName, Attributes attributes, SaxEventInterpretationContext ctx) {
        // WHEN
        Model result = siftAction.buildCurrentModel(ctx, localName, attributes);
        // THEN – result must be a new SiftModel each time
        assertNotNull(result, "Result should never be null");
        assertTrue(result instanceof SiftModel, "Result should be an instance of SiftModel");
    }

    /**
     * Verifies that each invocation creates a distinct object (i.e. the method
     * does not cache or reuse a previously created model).
     */
    @Test
    void testEachInvocationCreatesNewInstance() {
        // GIVEN – same arguments for two consecutive calls
        String localName = "sift";
        // WHEN – invoke twice
        Model first = siftAction.buildCurrentModel(interpretationContext, localName, mockAttributes);
        Model second = siftAction.buildCurrentModel(interpretationContext, localName, mockAttributes);
        // THEN – the two returned instances must be different objects
        assertNotSame(first, second, "Each call to buildCurrentModel should return a new SiftModel instance");
    }
}
