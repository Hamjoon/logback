import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.text.DateFormatSymbols;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharSequenceToRegexMapper_getRegexForShortMonths_Test {

    private static final Locale TEST_LOCALE = Locale.US;

    private Locale originalDefaultLocale;

//     private CharSequenceToRegexMapper mapper;

    class InterruptingSymbols extends DateFormatSymbols {

        @Override
        public String[] getShortMonths() {
            if (Thread.interrupted()) {
                throw new IllegalStateException("Thread was interrupted");
            }
            return super.getShortMonths();
        }
    }

//     class InterruptingSymbols extends DateFormatSymbols {

        @Override
        public String[] getShortMonths() {
            if (Thread.interrupted()) {
                throw new IllegalStateException("Thread was interrupted");
            }
            return super.getShortMonths();
        }
    }

//     class InterruptingSymbols extends DateFormatSymbols {

        @Override
        public String[] getShortMonths() {
            if (Thread.interrupted()) {
                throw new IllegalStateException("Thread was interrupted");
            }
            return super.getShortMonths();
        }
    }

//     class InterruptingSymbols extends DateFormatSymbols {

        @Override
        public String[] getShortMonths() {
            if (Thread.interrupted()) {
                throw new IllegalStateException("Thread was interrupted");
            }
            return super.getShortMonths();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        originalDefaultLocale = Locale.getDefault();
        Locale.setDefault(TEST_LOCALE);
//         mapper = new CharSequenceToRegexMapper();
    }

    @AfterEach
    void teardownAfterEach() {
        Locale.setDefault(originalDefaultLocale);
    }

//     private void injectSymbols(DateFormatSymbols customSymbols) throws Exception {
//         Field f = CharSequenceToRegexMapper.class.getDeclaredField("symbols");
//         f.setAccessible(true);
//         f.set(mapper, customSymbols);
//     }

    @Test
    void getRegexForShortMonths_containsAllShortMonthNames() {
        String regex = mapper.getRegexForShortMonths();
        assertNotNull(regex, "Returned regex must not be null");
        assertFalse(regex.isEmpty(), "Returned regex must not be empty");
        String[] shortMonths = DateFormatSymbols.getInstance(TEST_LOCALE).getShortMonths();
        for (String month : shortMonths) {
            if (month == null || month.isEmpty()) {
                continue;
            }
            assertTrue(regex.contains(month), () -> ("Regex should contain the short month name \"" + month) + "\"");
        }
        assertTrue(regex.startsWith("(") && regex.endsWith(")"), "Regex should start with '(' and end with ')'");
        assertTrue(regex.contains("|"), "Regex should contain '|' to separate month alternatives");
    }

    @Test
    void getRegexForShortMonths_doesNotMatchEmptyString() {
        String regex = mapper.getRegexForShortMonths();
        assertFalse(regex.matches(""), "The regex for short months must not match the empty string");
    }

    @Test
    void getRegexForShortMonths_allEmptyMonths_returnsEmptyRegex() throws Exception {
        String[] emptyMonths = new String[12];
        for (int i = 0; i < emptyMonths.length; i++) {
            emptyMonths[i] = "";
        }
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(emptyMonths);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        assertEquals("", regex, "When all short month names are empty the regex should be empty");
    }

    @Test
    void getRegexForShortMonths_metaCharactersAreEscaped() throws Exception {
        String[] metaMonths = new String[] { "J.n", "F-b", "M*r", "A+p", "M?y", "J?u", "J?l", "A[u]", "S]p", "O(c)", "N{v}", "D|c" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(metaMonths);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(J\\.n|F\\-b|M\\*r|A\\+p|M\\?y|J\\?u|J\\?l|A\\[u\\]|S\\]p|O\\(c\\)|N\\{v\\}|D\\|c)$";
        assertEquals(expected, regex, "Meta‑characters must be escaped so that the regex matches the literals");
    }

    @Test
    void getRegexForShortMonths_duplicateNamesAreDeduplicated() throws Exception {
        String[] dupMonths = new String[] { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jun", "Aug", "Sep", "Oct", "Nov", "Dec" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(dupMonths);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(Jan|Feb|Mar|Apr|May|Jun|Aug|Sep|Oct|Nov|Dec)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_nullEntryIsIgnored() throws Exception {
        String[] monthsWithNull = new String[] { "Jan", null, "Mar", "Apr", null, "Jun", "Jul", null, "Sep", "Oct", null, "Dec" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(monthsWithNull);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(Jan|Mar|Apr|Jun|Jul|Sep|Oct|Dec)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_alternateEmptyAndValid() throws Exception {
        String[] mixed = new String[] { "Jan", "", "Mar", "", "May", "", "Jul", "", "Sep", "", "Nov", "" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(mixed);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(Jan|Mar|May|Jul|Sep|Nov)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_preservesWhitespace() throws Exception {
        String[] withSpaces = new String[] { " Jan", "Feb ", " Mar ", "", "", "", "", "", "", "", "", "" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(withSpaces);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^( Jan|Feb | Mar )$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_unicodeAndDotsAreEscaped() throws Exception {
        String[] french = new String[] { "janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc." };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(french);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(janv\\.|févr\\.|mars|avr\\.|mai|juin|juil\\.|août|sept\\.|oct\\.|nov\\.|déc\\.)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_backslashesAreEscaped() throws Exception {
        String[] backslashes = new String[] { "J\\n", "F\\b", "M\\r", "A\\p", "M\\y", "J\\u", "J\\l", "A\\u", "S\\p", "O\\c", "N\\v", "D\\c" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(backslashes);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(J\\\\n|F\\\\b|M\\\\r|A\\\\p|M\\\\y|J\\\\u|J\\\\l|A\\\\u|S\\\\p|O\\\\c|N\\\\v|D\\\\c)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_singleNonEmptyMonth() throws Exception {
        String[] single = new String[] { "Jan", "", "", "", "", "", "", "", "", "", "", "" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(single);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(Jan)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_ignoresTrailingEmptyEntry() throws Exception {
        String[] thirteen = new String[] { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec", "" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(thirteen);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_caseSensitiveDuplicates() throws Exception {
        String[] caseDup = new String[] { "Jan", "jan", "Feb", "feb", "", "", "", "", "", "", "", "" };
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(caseDup);
        injectSymbols(dfs);
        String regex = mapper.getRegexForShortMonths();
        String expected = "^(Jan|jan|Feb|feb)$";
        assertEquals(expected, regex);
    }

    @Test
    void getRegexForShortMonths_nullArrayPropagatesNPE() throws Exception {
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(null);
        injectSymbols(dfs);
        assertThrows(NullPointerException.class, () -> mapper.getRegexForShortMonths(), "When shortMonths array is null, a NullPointerException should be thrown");
    }

    @Test
    void getRegexForShortMonths_securityExceptionPropagates() throws Exception {
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenThrow(new SecurityException("access denied"));
        injectSymbols(dfs);
        assertThrows(SecurityException.class, () -> mapper.getRegexForShortMonths(), "SecurityException from DateFormatSymbols should propagate");
    }

    @Test
    void getRegexForShortMonths_emptyArrayTriggersIllegalArgumentException() throws Exception {
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(new String[0]);
        injectSymbols(dfs);
        assertThrows(IllegalArgumentException.class, () -> mapper.getRegexForShortMonths(), "Empty shortMonths array should cause IllegalArgumentException");
    }

    @Test
    void getRegexForShortMonths_allNullElementsCauseNPE() throws Exception {
        String[] allNull = new String[12];
        DateFormatSymbols dfs = mock(DateFormatSymbols.class);
        when(dfs.getShortMonths()).thenReturn(allNull);
        injectSymbols(dfs);
        assertThrows(NullPointerException.class, () -> mapper.getRegexForShortMonths(), "Array containing only nulls should cause NullPointerException");
    }

    @Test
    void getRegexForShortMonths_interruptedThreadPropagatesIllegalStateException() throws Exception {
        class InterruptingSymbols extends DateFormatSymbols {

            @Override
            public String[] getShortMonths() {
                if (Thread.interrupted()) {
                    throw new IllegalStateException("Thread was interrupted");
                }
                return super.getShortMonths();
            }
        }
        Thread.currentThread().interrupt();
        injectSymbols(new InterruptingSymbols());
        assertThrows(IllegalStateException.class, () -> mapper.getRegexForShortMonths(), "Interrupted thread should cause IllegalStateException");
    }
}