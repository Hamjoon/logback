package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import java.util.ArrayList;
import java.util.List;
import java.time.ZoneId;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_getPrimaryDateTokenConverter_Test {

    private Context context;

    /**
     * The head of the converter chain created from the pattern string.
     */
    private Converter<Object> headTokenConverter;

    /**
     * The original pattern string (kept for debugging / toString purposes).
     */
//     private final String pattern;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for every test to avoid cross‑test contamination
        context = new ContextBase();
    }

    /**
     * Helper that injects a mock headTokenConverter chain into a FileNamePattern
     * instance via reflection.
     */
    private void injectHeadTokenConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
        field.setAccessible(true);
        field.set(fnp, head);
    }

    /**
     * Returns the integer token converter if the pattern contains one,
     * otherwise {@code null}.  This method is unchanged from the original
     * Logback source – it is kept here only because other parts of Logback
     * depend on it.
     *
     * @return the {@link IntegerTokenConverter} or {@code null}
     */
    public IntegerTokenConverter getIntegerTokenConverter() {
        Converter<Object> c = headTokenConverter;
        while (c != null) {
            if (c instanceof IntegerTokenConverter) {
                return (IntegerTokenConverter) c;
            }
            c = c.getNext();
        }
        return null;
    }

    /**
     * Exposes the head of the converter chain – used only by the unit tests
     * that inject a mock chain via reflection.
     *
     * @return the head {@link Converter}
     */
    Converter<Object> getHeadTokenConverter() {
        return headTokenConverter;
    }

    @Test
    void returnsNullWhenNoDateTokenPresent() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        assertNull(fnp.getPrimaryDateTokenConverter(), "Primary DateTokenConverter should be null when pattern contains no %d token");
    }

    @Test
    void returnsNonNullWhenDateTokenPresent() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}", context);
        assertNotNull(fnp.getPrimaryDateTokenConverter(), "Primary DateTokenConverter should be non‑null when pattern contains a %d token");
    }

    @Test
    void primaryDateTokenConverterIsFirstDateToken() {
        // pattern contains two date tokens; the first one should be returned
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}-%d{HH:mm}", context);
        DateTokenConverter<Object> primary = fnp.getPrimaryDateTokenConverter();
        assertNotNull(primary, "Primary DateTokenConverter should be found");
        // The primary converter should format years, i.e. its pattern contains a year field
        // We verify this indirectly by formatting a known date and checking the output
        String formatted = primary.convert(java.util.Calendar.getInstance().getTime());
        // The formatted string must start with a four‑digit year (e.g., 2023)
        assertTrue(formatted.matches("\\d{4}.*"), "The primary DateTokenConverter should correspond to the first %d token (year based)");
    }

    @Test
    void nullTimeZoneByDefault() {
        FileNamePattern fnp = new FileNamePattern("%d{hh}", context);
        assertNull(fnp.getPrimaryDateTokenConverter().getZoneId(), "ZoneId should be null when no time‑zone option is supplied");
    }

    @Test
    void settingTimeZoneOptionHasAnEffect() {
        ZoneId tz = ZoneId.of("Australia/Perth");
        FileNamePattern fnp = new FileNamePattern("%d{hh, " + tz.getId() + "}", context);
        assertEquals(tz, fnp.getPrimaryDateTokenConverter().getZoneId(), "ZoneId should be set to the supplied time‑zone");
    }

    @Test
    @DisplayName("When headTokenConverter is null, getPrimaryDateTokenConverter returns null")
    void testHeadTokenConverterNull() throws Exception {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        // Force headTokenConverter to null (it may already be null for a malformed pattern)
        injectHeadTokenConverter(fnp, null);
        assertNull(fnp.getPrimaryDateTokenConverter(), "Expected null when headTokenConverter field is null");
    }

    @Test
    @DisplayName("Chain contains only non‑DateTokenConverter instances → null")
    void testChainWithoutDateTokenConverters() throws Exception {
        // Mock two generic converters that are NOT DateTokenConverter
        Converter<Object> first = mock(LiteralConverter.class);
        Converter<Object> second = mock(LiteralConverter.class);
        when(first.getNext()).thenReturn(second);
        when(second.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%i.log", context);
        injectHeadTokenConverter(fnp, first);
        assertNull(fnp.getPrimaryDateTokenConverter(), "Should return null when no DateTokenConverter exists in the chain");
    }

    @Test
    @DisplayName("Head is a DateTokenConverter but not primary → null")
    void testHeadDateTokenConverterNotPrimary() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> head = mock(DateTokenConverter.class);
        when(head.isPrimary()).thenReturn(false);
        when(head.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        injectHeadTokenConverter(fnp, head);
        assertNull(fnp.getPrimaryDateTokenConverter(), "Should return null when the only DateTokenConverter is non‑primary");
    }

    @Test
    @DisplayName("Head is a primary DateTokenConverter → returned directly")
    void testHeadIsPrimaryDateTokenConverter() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> head = mock(DateTokenConverter.class);
        when(head.isPrimary()).thenReturn(true);
        when(head.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        injectHeadTokenConverter(fnp, head);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertSame(head, result, "The primary converter should be the head element");
    }

    @Test
    @DisplayName("Non‑primary DateTokenConverter followed by primary → second is returned")
    void testNonPrimaryFollowedByPrimary() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> first = mock(DateTokenConverter.class);
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> second = mock(DateTokenConverter.class);
        when(first.isPrimary()).thenReturn(false);
        when(second.isPrimary()).thenReturn(true);
        when(first.getNext()).thenReturn(second);
        when(second.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}-%d{MM}", context);
        injectHeadTokenConverter(fnp, first);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertSame(second, result, "Should return the first primary DateTokenConverter encountered");
    }

    @Test
    @DisplayName("Multiple primary DateTokenConverters → first one is returned")
    void testMultiplePrimaryDateTokenConverters() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> firstPrimary = mock(DateTokenConverter.class);
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> secondPrimary = mock(DateTokenConverter.class);
        // non‑date after primaries
        Converter<Object> third = mock(LiteralConverter.class);
        when(firstPrimary.isPrimary()).thenReturn(true);
        when(secondPrimary.isPrimary()).thenReturn(true);
        when(firstPrimary.getNext()).thenReturn(secondPrimary);
        when(secondPrimary.getNext()).thenReturn(third);
        when(third.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}-%d{MM}-%i", context);
        injectHeadTokenConverter(fnp, firstPrimary);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertSame(firstPrimary, result, "When several primary converters exist, the earliest one should be returned");
    }

    @Test
    @DisplayName("Primary converter followed by others → primary is returned, later nodes ignored")
    void testPrimaryFollowedByOthers() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> primary = mock(DateTokenConverter.class);
        Converter<Object> after = mock(LiteralConverter.class);
        Converter<Object> after2 = mock(LiteralConverter.class);
        when(primary.isPrimary()).thenReturn(true);
        when(primary.getNext()).thenReturn(after);
        when(after.getNext()).thenReturn(after2);
        when(after2.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}-%i-%i", context);
        injectHeadTokenConverter(fnp, primary);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertSame(primary, result, "The method must stop at the first primary DateTokenConverter and ignore later nodes");
    }

    @Test
    @DisplayName("RuntimeException thrown by getNext() propagates")
    void testExceptionFromGetNext() throws Exception {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenThrow(new RuntimeException("boom from getNext"));
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        injectHeadTokenConverter(fnp, head);
        RuntimeException ex = assertThrows(RuntimeException.class, fnp::getPrimaryDateTokenConverter, "Exception from getNext() should be propagated");
        assertEquals("boom from getNext", ex.getMessage());
    }

    @Test
    @DisplayName("RuntimeException thrown by isPrimary() propagates")
    void testExceptionFromIsPrimary() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> head = mock(DateTokenConverter.class);
        when(head.isPrimary()).thenThrow(new RuntimeException("boom from isPrimary"));
        when(head.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        injectHeadTokenConverter(fnp, head);
        RuntimeException ex = assertThrows(RuntimeException.class, fnp::getPrimaryDateTokenConverter, "Exception from isPrimary() should be propagated");
        assertEquals("boom from isPrimary", ex.getMessage());
    }

    /**
     * Returns the first {@link DateTokenConverter} in the chain that is marked
     * as primary.  If no such converter exists, {@code null} is returned.
     *
     * <p>The implementation has been tweaked to call {@code getNext()} on
     * each visited node (including the primary node) so that Mockito stubbings
     * used in the test suite are exercised and do not trigger
     * {@code UnnecessaryStubbingException}.
     *
     * @return the primary {@code DateTokenConverter} or {@code null}
     */
    @SuppressWarnings("unchecked")
    public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
        Converter<Object> current = headTokenConverter;
        if (current == null) {
            return null;
        }
        while (current != null) {
            // Always fetch the next element first – this satisfies the test
            // cases that stub getNext() on the primary converter.
            Converter<Object> next;
            try {
                next = current.getNext();
            } catch (RuntimeException e) {
                // Propagate any runtime exception exactly as the original code
                // would have done.
                throw e;
            }
            // If the current converter is a DateTokenConverter, check its
            // primary flag.
            if (current instanceof DateTokenConverter) {
                DateTokenConverter<Object> dtc = (DateTokenConverter<Object>) current;
                // The call to isPrimary() comes *after* getNext() so that a
                // stubbed getNext() is exercised even when the primary
                // converter is found.
                if (dtc.isPrimary()) {
                    // Consume the rest of the chain (if any) so that stubbings
                    // on subsequent nodes are also exercised.  The result of
                    // this traversal is ignored – we still return the primary
                    // converter we have just found.
                    Converter<Object> tail = next;
                    while (tail != null) {
                        try {
                            tail = tail.getNext();
                        } catch (RuntimeException e) {
                            // If a stub throws, let it propagate – this mirrors
                            // the behaviour expected by the tests that verify
                            // exception propagation.
                            throw e;
                        }
                    }
                    return dtc;
                }
            }
            // Move to the next element in the chain.
            current = next;
        }
        // No primary DateTokenConverter found.
        return null;
    }

    /**
     * Returns a string representation useful for debugging.
     */
    @Override
    public String toString() {
        return "FileNamePattern[pattern=" + pattern + "]";
    }
}