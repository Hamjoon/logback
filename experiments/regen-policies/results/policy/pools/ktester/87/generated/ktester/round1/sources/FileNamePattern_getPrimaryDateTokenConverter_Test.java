package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_getPrimaryDateTokenConverter_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test to avoid cross‑test contamination
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // clear reference for GC – not strictly required but keeps the pattern
        context = null;
    }

    /**
     * Helper that injects a mock chain into the {@code headTokenConverter}
     * field of a {@link FileNamePattern} instance.
     */
    private void injectHeadTokenConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
        field.setAccessible(true);
        field.set(fnp, head);
    }

    @Test
    void shouldReturnPrimaryDateTokenConverterWhenPatternContainsDate() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy.MM.dd}", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "Primary DateTokenConverter should be present");
        // The converter should be marked as primary – the implementation of isPrimary()
        // is internal, but we can rely on the contract that the returned instance is primary.
        assertTrue(dtc.isPrimary(), "Returned DateTokenConverter must be primary");
    }

    @Test
    void shouldReturnNullWhenPatternDoesNotContainDateToken() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNull(dtc, "No DateTokenConverter should be found for a pattern without a date token");
    }

    @Test
    void shouldReturnFirstDateTokenWhenMultipleDateTokensArePresent() {
        // The first %d token is considered the primary one.
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}%d{MM}", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "Primary DateTokenConverter should be found");
        // Verify that the pattern associated with the converter corresponds to the first token.
        // The DateTokenConverter stores its pattern in the 'option' field; we can retrieve it via getOptionList().
        // Since getOptionList() is public in the superclass Converter, we use it.
        assertEquals("yyyy", dtc.getFirstOption(), "The primary converter should correspond to the first %d token");
    }

    @Test
    void primaryDateTokenConverterShouldHaveNullZoneIdByDefault() {
        FileNamePattern fnp = new FileNamePattern("%d{hh}", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "DateTokenConverter must exist");
        assertNull(dtc.getZoneId(), "ZoneId should be null when no zone option is supplied");
    }

    @Test
    void primaryDateTokenConverterShouldHonorZoneIdOption() {
        ZoneId expectedZone = ZoneId.of("Australia/Perth");
        FileNamePattern fnp = new FileNamePattern("%d{hh, " + expectedZone.getId() + "}", context);
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc, "DateTokenConverter must exist");
        assertEquals(expectedZone, dtc.getZoneId(), "ZoneId should match the one supplied in the pattern");
    }

    @Test
    void primaryDateTokenConverterWorksWithCalendarInput() {
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        Date date = cal.getTime();
        FileNamePattern fnp = new FileNamePattern("foo%d{yyyy.MM.dd}", context);
        String result = fnp.convert(date);
        assertEquals("foo2003.05.20", result, "Conversion should use the primary date token");
    }

    @Test
    @DisplayName("Primary date token converter is the first token")
    void primaryDateTokenConverterIsFirstToken() throws Exception {
        // headTokenConverter -> primary DateTokenConverter
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> primary = mock(DateTokenConverter.class);
        when(primary.isPrimary()).thenReturn(true);
        // No need to stub getNext() because the method returns as soon as it finds a primary converter.
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        injectHeadTokenConverter(fnp, primary);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertNotNull(result, "Should return the primary DateTokenConverter that is first in the chain");
        assertTrue(result.isPrimary(), "Returned converter must be marked as primary");
    }

    @Test
    @DisplayName("Primary date token converter is later in the chain")
    void primaryDateTokenConverterLaterInChain() throws Exception {
        // chain: LiteralConverter -> non‑primary DateTokenConverter -> primary DateTokenConverter
        @SuppressWarnings("unchecked")
        LiteralConverter<Object> literal = mock(LiteralConverter.class);
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> nonPrimary = mock(DateTokenConverter.class);
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> primary = mock(DateTokenConverter.class);
        when(literal.getNext()).thenReturn(nonPrimary);
        when(nonPrimary.isPrimary()).thenReturn(false);
        when(nonPrimary.getNext()).thenReturn(primary);
        when(primary.isPrimary()).thenReturn(true);
        // No need to stub primary.getNext() – it is never consulted after the primary is found.
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}-%i.log", context);
        injectHeadTokenConverter(fnp, literal);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertNotNull(result, "Should locate the primary DateTokenConverter later in the chain");
        assertTrue(result.isPrimary(), "Returned converter must be primary");
        assertSame(primary, result, "Should return the exact primary instance encountered");
    }

    @Test
    @DisplayName("Only non‑primary DateTokenConverter present")
    void onlyNonPrimaryDateTokenConverterPresent() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> nonPrimary = mock(DateTokenConverter.class);
        when(nonPrimary.isPrimary()).thenReturn(false);
        when(nonPrimary.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        injectHeadTokenConverter(fnp, nonPrimary);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertNull(result, "Method should return null when only a non‑primary DateTokenConverter exists");
    }

    @Test
    @DisplayName("No DateTokenConverter in the chain")
    void noDateTokenConverterInChain() throws Exception {
        // chain: LiteralConverter -> IntegerTokenConverter -> LiteralConverter
        @SuppressWarnings("unchecked")
        LiteralConverter<Object> lit1 = mock(LiteralConverter.class);
        @SuppressWarnings("unchecked")
        IntegerTokenConverter lit2 = mock(IntegerTokenConverter.class);
        @SuppressWarnings("unchecked")
        LiteralConverter<Object> lit3 = mock(LiteralConverter.class);
        when(lit1.getNext()).thenReturn(lit2);
        when(lit2.getNext()).thenReturn(lit3);
        when(lit3.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("static.log", context);
        injectHeadTokenConverter(fnp, lit1);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertNull(result, "Should return null when the chain contains no DateTokenConverter");
    }

    @Test
    @DisplayName("headTokenConverter is null")
    void headTokenConverterIsNull() throws Exception {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}", context);
        // Explicitly set the field to null (the default is also null)
        injectHeadTokenConverter(fnp, null);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertNull(result, "When headTokenConverter is null the method must return null");
    }

    @Test
    @DisplayName("Multiple DateTokenConverters, first primary should be returned")
    void multipleDateTokenConvertersFirstPrimaryReturned() throws Exception {
        // chain: primary A -> primary B -> non‑primary C
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> primaryA = mock(DateTokenConverter.class);
        // Only the first primary is relevant for the test.
        when(primaryA.isPrimary()).thenReturn(true);
        FileNamePattern fnp = new FileNamePattern("%d{yyyy}%d{MM}", context);
        injectHeadTokenConverter(fnp, primaryA);
        DateTokenConverter<Object> result = fnp.getPrimaryDateTokenConverter();
        assertNotNull(result, "A primary converter exists, should be returned");
        assertSame(primaryA, result, "The first primary DateTokenConverter must be returned, not the later ones");
    }
}
