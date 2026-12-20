package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.util.Date;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileNamePattern}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API contract (constructors, getters, setters, {@code toString},
 *       {@code equals}, {@code hashCode})</li>
 *   <li>Presence and retrieval of {@code %i} and {@code %d} converters</li>
 *   <li>Conversion of objects, integers and multiple arguments</li>
 *   <li>Regular‑expression generation for generic and fixed dates/instants</li>
 *   <li>Edge cases such as patterns containing a literal right parenthesis and
 *       trailing spaces</li>
 * </ul>
 *
 * A minimal {@link Context} mock is supplied via Mockito – this is sufficient
 * because {@code FileNamePattern} only uses the context to obtain a
 * {@link StatusManager} for error reporting.
 */
public class FileNamePatternTest {

    /** Helper that creates a mock {@link Context} with a mock {@link StatusManager}. */
    private Context mockContext() {
        Context ctx = Mockito.mock(Context.class);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(sm);
        return ctx;
    }

    @Test
    public void patternIsTrimmedAndToStringReflectsIt() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("  foo-%i.txt  ", ctx);
        assertEquals("foo-%i.txt", f.getPattern());
        assertEquals("foo-%i.txt", f.toString());
    }

    @Test
    public void equalsAndHashCodeObeyContract() {
        Context ctx = mockContext();
        FileNamePattern f1 = new FileNamePattern("log-%i.txt", ctx);
        FileNamePattern f2 = new FileNamePattern("log-%i.txt", ctx);
        FileNamePattern f3 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);

        assertTrue(f1.equals(f2));
        assertEquals(f1.hashCode(), f2.hashCode());

        assertFalse(f1.equals(f3));
        assertFalse(f1.equals(null));
        assertFalse(f1.equals("some string"));
    }

    @Test
    public void integerTokenConverterDetection() {
        Context ctx = mockContext();
        FileNamePattern withInt = new FileNamePattern("log-%i.txt", ctx);
        FileNamePattern withoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);

        assertTrue(withInt.hasIntegerTokenCOnverter());
        assertNotNull(withInt.getIntegerTokenConverter());

        assertFalse(withoutInt.hasIntegerTokenCOnverter());
        assertNull(withoutInt.getIntegerTokenConverter());
    }

    @Test
    public void primaryDateTokenConverterIsReturnedWhenPresent() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        DateTokenConverter<Object> dtc = f.getPrimaryDateTokenConverter();
        assertNotNull(dtc);
        assertTrue(dtc.isPrimary());
    }

    @Test
    public void convertWithDateProducesExpectedFileName() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        Date date = java.sql.Date.valueOf("2023-08-15");
        String result = f.convert(date);
        assertEquals("log-2023-08-15.txt", result);
    }

    @Test
    public void convertIntSimplyDelegatesToConvert() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("log-%i.txt", ctx);
        String result = f.convertInt(42);
        assertEquals("log-42.txt", result);
    }

    @Test
    public void convertMultipleArgumentsAppliesEachConverterToApplicableObjects() {
        Context ctx = mockContext();
        // pattern: integer token followed by a date token
        FileNamePattern f = new FileNamePattern("prefix-%i-%d{yyyyMMdd}.log", ctx);
        Date date = java.sql.Date.valueOf("2021-12-31");
        String result = f.convertMultipleArguments(7, date, "ignore");
        assertEquals("prefix-7-20211231.log", result);
    }

    @Test
    public void toRegexContainsCorrectPlaceholdersForIntegerAndDate() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.txt", ctx);
        String regex = f.toRegex();

        // The literal parts must appear unchanged
        assertThat(regex, startsWith("log-"));
        assertThat(regex, endsWith(".txt"));

        // Integer token is represented by a generic digit pattern
        assertThat(regex, containsString("-\\d+\\.txt"));

        // Date token should be represented by a date‑specific regex.
        // The exact form depends on DateTokenConverter implementation,
        // but it must contain at least four digit groups separated by hyphens.
        assertThat(regex, containsString("\\d{4}"));
        assertThat(regex, containsString("-\\d{2}"));
        assertThat(regex, containsString("-\\d{2}"));
    }

    @Test
    public void toRegexForFixedDateReplacesDateTokenWithLiteralDate() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.txt", ctx);
        Date date = java.sql.Date.valueOf("2022-01-01");
        String regex = f.toRegexForFixedDate(date);
        // Expected: literal date followed by the integer placeholder
        assertEquals("log-2022-01-01-(\\d+).txt", regex);
    }

    @Test
    public void toRegexForFixedInstantBehavesLikeFixedDate() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.txt", ctx);
        Instant instant = Instant.parse("2022-02-02T00:00:00Z");
        String regex = f.toRegexForFixedDate(instant);
        assertEquals("log-2022-02-02-(\\d+).txt", regex);
    }

    @Test
    public void literalRightParenthesisIsPreservedAfterEscaping() {
        Context ctx = mockContext();
        // The pattern contains a literal ')', which must be escaped for parsing,
        // but the resulting file name must keep the character unchanged.
        FileNamePattern f = new FileNamePattern("file)name-%i.txt", ctx);
        String result = f.convertInt(5);
        assertEquals("file)name-5.txt", result);
    }

    @Test
    public void emptyPatternResultsInNoConversion() {
        Context ctx = mockContext();
        FileNamePattern f = new FileNamePattern("", ctx);
        // No converters → conversion returns an empty string
        assertEquals("", f.convert("anything"));
        // Regex for an empty pattern is also empty
        assertEquals("", f.toRegex());
    }
}
