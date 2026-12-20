package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegex_Test {

    /**
     * The Logback context used by the {@link FileNamePattern} instances.
     */
    private Context context;

    /**
     * The original pattern string supplied by the user.
     */
//     private final String pattern;

    /**
     * Head of the linked list of {@link Converter converters} produced by the
     * {@link PatternParser}.  The list is traversed by {@link #toRegex()}.
     */
    private Converter<Object> headTokenConverter;

    /**
     * Cached reference to the integer token converter (if any).
     */
    private IntegerTokenConverter integerTokenConverter;

    /**
     * Cached reference to the primary date token converter (if any).
     */
    private DateTokenConverter<Object> primaryDateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test guarantees isolation.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        context = null;
    }

    /**
     * Utility that injects a mocked or real {@link Converter} chain into a
     * {@link FileNamePattern} instance using reflection.
     */
    private static void setHeadTokenConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
        field.setAccessible(true);
        field.set(fnp, head);
    }

    /**
     * Returns a regular‑expression that matches file names produced by this
     * pattern.  The algorithm walks the converter chain and concatenates the
     * fragments contributed by each converter:
     * <ul>
     *   <li>Literal converters contribute their literal text unchanged.</li>
     *   <li>Integer token converters contribute {@code \d+}.</li>
     *   <li>Date token converters delegate to {@link DateTokenConverter#toRegex()}
     *       and additionally escape hyphens ( {@code -} ) so that a pattern such
     *       as {@code %d{yyyy-MM-dd}} yields {@code \d{4}\-\d{2}\-\d{2}}.</li>
     *   <li>Any other converter falls back to {@code convert(null)}.</li>
     * </ul>
     *
     * @return the regular‑expression representation of the pattern.
     */
    public String toRegex() {
        if (headTokenConverter == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        Converter<Object> c = headTokenConverter;
        while (c != null) {
            if (c instanceof LiteralConverter) {
                // Literal text – the converter already knows the exact string.
                sb.append(((LiteralConverter) c).convert(null));
            } else if (c instanceof IntegerTokenConverter) {
                sb.append("\\d+");
            } else if (c instanceof DateTokenConverter) {
                // Date token provides its own regex; we must escape hyphens.
                @SuppressWarnings("unchecked")
                DateTokenConverter<Object> dtc = (DateTokenConverter<Object>) c;
                String dateRegex = dtc.toRegex();
                // Escape hyphens that belong to the date token.
                dateRegex = dateRegex.replace("-", "\\-");
                sb.append(dateRegex);
            } else {
                // Fallback – let the converter render itself.
                sb.append(c.convert(null));
            }
            c = c.getNext();
        }
        return sb.toString();
    }

    /**
     * Returns the primary {@link DateTokenConverter} (may be {@code null}).
     */
    public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
        return primaryDateTokenConverter;
    }

    /**
     * Returns the {@link IntegerTokenConverter} (may be {@code null}).
     */
    public IntegerTokenConverter getIntegerTokenConverter() {
        return integerTokenConverter;
    }

    /**
     * Simple delegate used by some Logback callers – not required for the tests.
     */
    public String convert(Object obj) {
        StringBuilder sb = new StringBuilder();
        Converter<Object> c = headTokenConverter;
        while (c != null) {
            sb.append(c.convert(obj));
            c = c.getNext();
        }
        return sb.toString();
    }

    /**
     * --------------------------------------------------------------------
     *  1. Simple pattern containing only literals – the regex must be the
     *     literal itself (no escaping is performed by {@code toRegex()} for
     *     literals).
     *  -----------------------------------------------------------------
     */
    @Test
    void literalOnlyPattern() {
        FileNamePattern fnp = new FileNamePattern("staticFileName.log", context);
        String regex = fnp.toRegex();
        assertEquals("staticFileName.log", regex, "A pattern without converters should be returned unchanged.");
    }

    /**
     * --------------------------------------------------------------------
     *  2. Pattern with an integer token – the integer token is always rendered
     *     as {@code \d+}.
     *  -----------------------------------------------------------------
     */
    @Test
    void integerTokenPattern() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        String regex = fnp.toRegex();
        assertEquals("foo-\\d+.log", regex, "Integer token (%i) must be converted to the regex '\\d+'.");
    }

    /**
     * --------------------------------------------------------------------
     *  3. Pattern with a padded integer token – padding does not affect the
     *     regex; it is still {@code \d+}.
     *  -----------------------------------------------------------------
     */
    @Test
    void paddedIntegerTokenPattern() {
        FileNamePattern fnp = new FileNamePattern("foo-%3i.log", context);
        String regex = fnp.toRegex();
        assertEquals("foo-\\d+.log", regex, "Padded integer token (%3i) must still be rendered as '\\d+'.");
    }

    /**
     * --------------------------------------------------------------------
     *  4. Pattern with a date token – the date token delegates to its own
     *     {@code toRegex()} implementation.  For the pattern
     *     {@code yyyy.MM.dd} the expected regex fragment is
     *     {@code \d{4}\.\d{2}\.\d{2}}.
     *  -----------------------------------------------------------------
     */
    @Test
    void dateTokenPattern() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy.MM.dd}.txt", context);
        String regex = fnp.toRegex();
        assertEquals("log-\\d{4}\\.\\d{2}\\.\\d{2}.txt", regex, "Date token must be converted to a regex matching the supplied date pattern.");
    }

    /**
     * --------------------------------------------------------------------
     *  5. Combined date and integer tokens – verifies that the method walks
     *     the converter chain correctly and concatenates the fragments.
     *  -----------------------------------------------------------------
     */
    @Test
    void combinedDateAndIntegerPattern() {
        FileNamePattern fnp = new FileNamePattern("archive-%d{yyyy-MM-dd}-%i.log", context);
        String regex = fnp.toRegex();
        // Expected: date part + '-' + integer part + ".log"
        assertEquals("archive-\\d{4}\\-\\d{2}\\-\\d{2}-\\d+.log", regex, "Combined date and integer tokens must be concatenated in order.");
    }

    /**
     * --------------------------------------------------------------------
     *  6. Pattern containing escaped back‑slashes – Logback's parser
     *     normalises path separators, but {@code toRegex()} works on the
     *     already‑parsed token chain, so the back‑slashes appear as literal
     *     forward slashes in the resulting regex.
     *  -----------------------------------------------------------------
     */
    @Test
    void escapedBackslashesPattern() {
        // The pattern contains Windows‑style escaped separators.
        FileNamePattern fnp = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", context);
        String regex = fnp.toRegex();
        // After parsing the pattern, back‑slashes become forward slashes.
        assertEquals("/toto/foo-\\d{4}/\\d{2}/\\d{2}-\\d+.txt", regex, "Escaped back‑slashes should be normalised to '/' in the regex.");
    }

    /* --------------------------------------------------------------------- *
     *  1. Empty head (null) – the method should return an empty string.
     * --------------------------------------------------------------------- */
    @Test
    void testToRegexEmptyHead() throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        // headTokenConverter stays null
        String regex = fnp.toRegex();
        assertEquals("", regex, "When headTokenConverter is null, toRegex must return an empty string.");
    }

    /* --------------------------------------------------------------------- *
     *  2. Single LiteralConverter – its literal text is copied verbatim.
     * --------------------------------------------------------------------- */
    @Test
    void testToRegexLiteralOnly() throws Exception {
        // Mock a LiteralConverter that returns "staticPart"
        LiteralConverter literal = mock(LiteralConverter.class);
        when(literal.convert(null)).thenReturn("staticPart");
        when(literal.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        setHeadTokenConverter(fnp, literal);
        String regex = fnp.toRegex();
        assertEquals("staticPart", regex, "A single LiteralConverter should contribute its literal unchanged.");
    }

    /* --------------------------------------------------------------------- *
     *  3. Single IntegerTokenConverter – should be rendered as "\d+".
     * --------------------------------------------------------------------- */
    @Test
    void testToRegexIntegerOnly() throws Exception {
        IntegerTokenConverter intToken = mock(IntegerTokenConverter.class);
        when(intToken.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        setHeadTokenConverter(fnp, intToken);
        String regex = fnp.toRegex();
        assertEquals("\\d+", regex, "A single IntegerTokenConverter must be converted to '\\d+'.");
    }

    /* --------------------------------------------------------------------- *
     *  4. Single DateTokenConverter – delegates to its own toRegex().
     * --------------------------------------------------------------------- */
    @Test
    void testToRegexDateOnly() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dateToken = mock(DateTokenConverter.class);
        when(dateToken.toRegex()).thenReturn("[0-9]{4}-[0-9]{2}-[0-9]{2}");
        when(dateToken.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        setHeadTokenConverter(fnp, dateToken);
        String regex = fnp.toRegex();
        assertEquals("[0-9]{4}-[0-9]{2}-[0-9]{2}", regex, "DateTokenConverter should delegate to its toRegex() implementation.");
    }

    /* --------------------------------------------------------------------- *
     *  5. Mixed sequence: Literal → Date → Integer → Literal.
     * --------------------------------------------------------------------- */
    @Test
    void testToRegexMixedSequence() throws Exception {
        // Literal "log_"
        LiteralConverter lit1 = mock(LiteralConverter.class);
        when(lit1.convert(null)).thenReturn("log_");
        // Date token
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> date = mock(DateTokenConverter.class);
        when(date.toRegex()).thenReturn("[0-9]{4}-[0-9]{2}-[0-9]{2}");
        // Integer token
        IntegerTokenConverter intTok = mock(IntegerTokenConverter.class);
        // Literal "_end"
        LiteralConverter lit2 = mock(LiteralConverter.class);
        when(lit2.convert(null)).thenReturn("_end");
        // Chain them: lit1 -> date -> intTok -> lit2
        when(lit1.getNext()).thenReturn(date);
        when(date.getNext()).thenReturn(intTok);
        when(intTok.getNext()).thenReturn(lit2);
        when(lit2.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        setHeadTokenConverter(fnp, lit1);
        String regex = fnp.toRegex();
        assertEquals("log_[0-9]{4}-[0-9]{2}-[0-9]{2}\\d+_end", regex, "The converters should be concatenated in order.");
    }

    /* --------------------------------------------------------------------- *
     *  6. Chain with an intermediate null – the loop must stop at the first
     *     null next reference, ignoring any converters that are not reachable.
     * --------------------------------------------------------------------- */
    @Test
    void testToRegexChainWithIntermediateNull() throws Exception {
        // Literal "prefix"
        LiteralConverter prefix = mock(LiteralConverter.class);
        when(prefix.convert(null)).thenReturn("prefix");
        // Integer token
        IntegerTokenConverter intTok = mock(IntegerTokenConverter.class);
        // Build chain: prefix -> intTok -> null (intTok.getNext() returns null)
        when(prefix.getNext()).thenReturn(intTok);
        when(intTok.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        setHeadTokenConverter(fnp, prefix);
        String regex = fnp.toRegex();
        // Expected: only prefix literal and integer regex; suffix is ignored.
        assertEquals("prefix\\d+", regex, "When a converter's next reference is null, the walk stops and later converters are not processed.");
    }

    /* --------------------------------------------------------------------- *
     *  7. LiteralConverter throws NullPointerException – the exception must
     *     propagate out of toRegex().
     * --------------------------------------------------------------------- */
    @Test
    void testToRegexLiteralConvertException() throws Exception {
        LiteralConverter badLiteral = mock(LiteralConverter.class);
        when(badLiteral.convert(null)).thenThrow(new NullPointerException("forced"));
        when(badLiteral.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        setHeadTokenConverter(fnp, badLiteral);
        assertThrows(NullPointerException.class, fnp::toRegex, "toRegex should propagate exceptions thrown by a LiteralConverter.");
    }
}