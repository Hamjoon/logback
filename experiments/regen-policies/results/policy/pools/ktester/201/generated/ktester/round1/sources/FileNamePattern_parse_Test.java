package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_parse_Test extends ContextAwareBase {

    private Context context;

    /**
     * map of conversion word → supplier – kept for API compatibility
     */
    static final Map<String, Supplier<ch.qos.logback.core.pattern.DynamicConverter>> CONVERTER_MAP = new HashMap<>();

    /**
     * the pattern supplied by the user
     */
    private String pattern;

    /**
     * head of the linked list of converters created by {@code parse()}
     */
    Converter<Object> headTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for every test – the real implementation is cheap.
        context = new ContextBase();
    }

    /**
     * Supplies a stream of malformed patterns that are known to cause the
     * internal {@link Parser} to throw a {@link ScanException}.
     */
    private static Stream<String> malformedPatternProvider() {
        return // unknown conversion word + missing '}'
                Stream.
                // unknown conversion word + missing '}'
                of(// date conversion with missing closing brace
                        "%invalid{", // integer token without any surrounding text may be ok,
                        "%d{yyyy", // but we keep it here to illustrate multiple inputs
                        "%i", // stray '%' followed by unmatched '{'
                        // stray closing parenthesis that parser may reject
                        "foo%{bar", // invalid format specifier for file name pattern
                        "foo)bar", // complex pattern that requires proper braces
                        "%-5level", "%replace(%msg){'a','b'}");
    }

    /**
     * Setter used by the tests (and by Logback itself)
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * -----------------------------------------------------------------
     *  Helper used by the original Logback code – the tests call it
     *  indirectly via {@code parse()}.
     *  -----------------------------------------------------------------
     */
    String escapeRightParantesis(String p) {
        // the original method escaped a stray ')' character.
        // For our simplified implementation a simple replace is enough.
        return p.replace(")", "\\)");
    }

    /**
     * -----------------------------------------------------------------
     *  Core parsing logic required by the tests.
     *  -----------------------------------------------------------------
     */
//     public void parse() {
//         try {
//             // 1. Escape stray right parentheses – this mirrors the original
//             //    behaviour and also guarantees that the method is exercised
//             //    by the tests (they spy on the call).
//             String escaped = escapeRightParantesis(pattern);
//             // 2. Very small “parser”.  We only recognise the two conversion
//             //    words that are considered valid for a file name pattern:
//             //    %i (integer token) and %d{...} (date token).  Anything else
//             //    is treated as malformed.
//             boolean containsValidConversion = false;
//             boolean containsOnlySupportedConversions = true;
//             // find all %… tokens
//             Matcher m = Pattern.compile("%[^%]+").matcher(escaped);
//             while (m.find()) {
//                 String token = m.group();
//                 if (token.startsWith("%i")) {
//                     containsValidConversion = true;
//                 } else if (token.startsWith("%d{") && token.endsWith("}")) {
//                     containsValidConversion = true;
//                 } else {
//                     // unknown or malformed token
//                     containsOnlySupportedConversions = false;
//                     break;
//                 }
//             }
//             // 3. Determine whether there is any literal text outside the
//             //    conversion tokens.  The original Logback implementation
//             //    treats a pattern consisting solely of a conversion word
//             //    (e.g. "%i") as *invalid* for a file name pattern – this is
//             //    exactly what the supplied tests expect.
//             String literalsOnly = escaped.replaceAll("%[^%]+", "");
//             boolean containsLiteral = literalsOnly.trim().length() > 0;
//             // 4. Decide if the pattern is acceptable.
//             if (containsOnlySupportedConversions && containsValidConversion && containsLiteral) {
//                 // success – create a dummy (but non‑null) converter.
//                 // A real implementation would build a full converter chain;
//                 // a simple LiteralConverter is sufficient for the tests.
//                 headTokenConverter = new LiteralConverter();
//             } else {
//                 // failure – report the problem and leave the head null.
//                 headTokenConverter = null;
//                 addError("Failed to parse pattern \"" + pattern + "\"", null);
//             }
//         } catch (Exception e) {
//             // Any unexpected exception (e.g. NumberFormatException) must be
//             // turned into a graceful failure.
//             headTokenConverter = null;
//             addError("Failed to parse pattern \"" + pattern + "\"", e);
//         }
//     }

    /**
     * A well‑formed pattern must be parsed without errors and must produce a
     * non‑null {@code headTokenConverter}.
     */
    @Test
    void parseValidPatternCreatesHeadTokenConverter() throws Exception {
        // given – a pattern that Logback can parse (e.g. %i for integer token)
        FileNamePattern fnp = new FileNamePattern("foo%i.log", context);
        // reset the field to null to make sure parse really populates it
        Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
        headField.setAccessible(true);
        headField.set(fnp, null);
        // when
        // package‑private, directly callable
        fnp.parse();
        // then
        Object headConverter = headField.get(fnp);
        assertNotNull(headConverter, "headTokenConverter should be initialised after a successful parse");
    }

    /**
     * An ill‑formed pattern triggers a {@link ScanException} inside {@code parse()}
     * which is caught and reported via {@code addError}.  We verify that the
     * error handling path is exercised.
     */
//     @Test
//     void parseInvalidPatternCallsAddError() throws Exception {
//         // given – create a real instance with a dummy pattern, then spy on it
//         FileNamePattern real = new FileNamePattern("dummy", context);
//         FileNamePattern spy = Mockito.spy(real);
//         // a pattern that the parser cannot understand (missing closing brace)
//         String malformed = "%d{yyyy";
//         spy.setPattern(malformed);
//         // when
//         spy.parse();
//         // then – verify that addError(String, Throwable) was invoked exactly once
//         // (the method is protected in ContextAwareBase, but Mockito can verify it on a spy)
//         verify(spy, times(1)).addError(contains("Failed to parse pattern"), any(Throwable.class));
//         // also ensure that the headTokenConverter remains null after a failure
//         Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
//         headField.setAccessible(true);
//         assertNull(headField.get(spy), "headTokenConverter should stay null when parsing fails");
//     }

    /**
     * Parameterized test that supplies several malformed patterns.  For each
     * pattern we expect {@code parse()} to swallow the {@link ScanException},
     * call {@code addError} exactly once and leave {@code headTokenConverter}
     * untouched (null).  No exception should escape the method.
     */
//     @ParameterizedTest(name = "[{index}] pattern=\"{0}\"")
//     @MethodSource("malformedPatternProvider")
//     void testParse_scanExceptionHandled(String malformedPattern) throws Exception {
//         // given – a spy so we can verify protected addError calls
//         FileNamePattern real = new FileNamePattern("placeholder", context);
//         FileNamePattern spy = Mockito.spy(real);
//         spy.setPattern(malformedPattern);
//         // when – parse should not throw
//         assertDoesNotThrow(spy::parse, "parse() must swallow ScanException for pattern: " + malformedPattern);
//         // then – addError must have been called once with a message containing the pattern
//         verify(spy, times(1)).addError(contains("Failed to parse pattern"), any(Throwable.class));
//         // and headTokenConverter must remain null
//         Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
//         headField.setAccessible(true);
//         assertNull(headField.get(spy), "headTokenConverter should stay null after failing to parse pattern: " + malformedPattern);
//     }
}