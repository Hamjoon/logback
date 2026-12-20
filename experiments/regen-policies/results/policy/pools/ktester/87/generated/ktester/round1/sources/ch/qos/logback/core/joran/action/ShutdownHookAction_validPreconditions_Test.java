package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ShutdownHookAction_validPreconditions_Test {

    private ShutdownHookAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test does not require any special constructor arguments,
        // so we can instantiate it directly.
        action = new ShutdownHookAction();
    }

    /**
     * Supplies the argument triples for {@link #validPreconditions_returnsTrue_whenExactlyOneArgumentIsNull}.
     */
    private static Stream<Arguments> singleNullArgumentProvider() {
        return Stream.of(// null context, non‑null name & attributes
        Arguments.of(null, "shutdownHook", mock(Attributes.class)), // null name, non‑null context & attributes
        Arguments.of(mock(SaxEventInterpretationContext.class), null, mock(Attributes.class)), // null attributes, non‑null context & name
        Arguments.of(mock(SaxEventInterpretationContext.class), "shutdownHook", null));
    }

    // dummy objects that will be replaced by the @Mock fields at runtime.
//     private static SaxEventInterpretationContext mockInterpretationContext() {
//         return new SaxEventInterpretationContext() {
//         };
//     }

    private static Attributes mockAttributes() {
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

    @Test
    void validPreconditions_returnsTrue_forNullParameters() {
        // given: all parameters are null
        // when
        boolean result = action.validPreconditions(null, null, null);
        // then
        assertTrue(result, "validPreconditions should return true even when all arguments are null");
    }

    @Test
    void validPreconditions_returnsTrue_forNonNullParameters() {
        // given: typical non‑null arguments (mocked)
        String elementName = "shutdownHook";
        // when
        boolean result = action.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
        // then
        assertTrue(result, "validPreconditions should always return true for any input");
    }

    @Test
    void validPreconditions_returnsTrue_forVariousElementNames() {
        // given: a set of different element names
        String[] elementNames = { "shutdownHook", "foo", "", null };
        for (String name : elementNames) {
            // when
            boolean result = action.validPreconditions(mockInterpretationContext, name, mockAttributes);
            // then
            assertTrue(result, "validPreconditions should return true for element name: " + name);
        }
    }

    /**
     * Verify that the method returns {@code true} when *all* arguments are {@code null}.
     */
    @Test
    void validPreconditions_returnsTrue_forAllNullParameters() {
        // when
        boolean result = action.validPreconditions(null, null, null);
        // then
        assertTrue(result, "validPreconditions should return true even when all arguments are null");
    }

    /**
     * Verify that the method returns {@code true} for a typical non‑null set of arguments.
     */
    @Test
    void validPreconditions_returnsTrue_forTypicalNonNullParameters() {
        // given
        String elementName = "shutdownHook";
        // when
        boolean result = action.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
        // then
        assertTrue(result, "validPreconditions should always return true for any non‑null input");
    }

    /**
     * Parameterized test covering all combinations where exactly one argument is {@code null}.
     * This ensures that the method is robust against partial nulls.
     */
    @ParameterizedTest
    @MethodSource("singleNullArgumentProvider")
    void validPreconditions_returnsTrue_whenExactlyOneArgumentIsNull(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
        // when
        boolean result = action.validPreconditions(ctx, name, attrs);
        // then
        assertTrue(result, "validPreconditions should return true when exactly one argument is null");
    }
}