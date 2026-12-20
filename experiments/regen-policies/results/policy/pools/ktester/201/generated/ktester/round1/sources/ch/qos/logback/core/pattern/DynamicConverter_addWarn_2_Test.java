package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addWarn_2_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock that will replace the internal cab
    mockCab;

    /**
     * Concrete subclass used only for testing – the {@code convert} method is irrelevant here.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // not relevant for this test
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create the concrete converter instance
        converter = new TestDynamicConverter();
        // Replace the default ContextAwareBase (field name: cab) with the Mockito mock
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    /**
     * Supplies all delegation test cases (both the original JSON “delegation tests”
     * and the “edge case tests”) where the internal {@code cab} is a valid mock.
     */
    private static Stream<Arguments> provideDelegationCases() {
        return Stream.of(// --- delegation tests -------------------------------------------------
        Arguments.of("Simple warning message", new IllegalArgumentException("invalid arg")), Arguments.of("Warning with null throwable", null), Arguments.of(null, new RuntimeException("runtime")), Arguments.of(null, null), // --- edge case tests --------------------------------------------------
        // empty string
        Arguments.of("", new IllegalStateException("state error")), // whitespace‑only
        Arguments.of("   ", null), // format‑like literal
        Arguments.of("%s %d %n", new RuntimeException("format test")), // 10,000‑character message
        Arguments.of(generateLongString(), new Exception("large message")));
    }

    /**
     * Generates a {@code String} consisting of 10 000 consecutive {@code 'a'} characters.
     * Used to test that extremely long messages are passed through unchanged.
     */
    private static String generateLongString() {
        char[] chars = new char[10_000];
        java.util.Arrays.fill(chars, 'a');
        return new String(chars);
    }

//     @Test
//     void addWarn_delegatesToContextAwareBase() {
//         // when
//         converter.addWarn(msg, ex);
//         // then – the mock must receive exactly one call with the same arguments
//         verify(mockCab, times(1)).addWarn(msg, ex);
//         // reset the mock for the next iteration
//         reset(mockCab);
//     }

    /**
     * Simulates a corrupted state where the internal {@code cab} reference is
     * {@code null}. The method is expected to throw a {@link NullPointerException}
     * because it attempts to invoke {@code addWarn} on a {@code null} reference.
     */
    @Test
    void addWarn_whenCabIsNull_throwsNullPointerException() throws Exception {
        // corrupt the internal state via reflection
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, null);
        // then – a NPE must be thrown
        assertThrows(NullPointerException.class, () -> converter.addWarn("Message after cab is null", new Exception("test")));
    }
}