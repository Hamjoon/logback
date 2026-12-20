package ch.qos.logback.core.rolling.helper;

import java.time.ZoneId;
import java.time.DateTimeException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import ch.qos.logback.core.util.CachingDateFormatter;
import java.util.Locale;
import java.util.Objects;

class DateTokenConverter_start_Test {

    private DateTokenConverter<Object> converter;

    /**
     * default pattern used when none is supplied
     */
    public static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd";

    /**
     * token that makes the converter auxiliary (non‑primary)
     */
    public static final String AUXILIARY_TOKEN = "AUX";

    /**
     * the formatter created by {@link #start()}
     */
    private CachingDateFormatter cdf;

    /**
     * pattern finally chosen
     */
    private String datePattern;

    /**
     * zone id finally chosen (may be {@code null})
     */
    private ZoneId zoneId;

    /**
     * primary flag – true unless the AUX token is present
     */
    private boolean primary = true;

    /**
     * options supplied by the test – may be {@code null}
     */
    private List<String> optionList;

    /**
     * Data holder for the parameterised tests.
     */
    private static class TestSpec {

        final String description;

        final List<String> optionList;

        final String expectedPattern;

        final boolean expectedPrimary;

        final ZoneId expectedZone;

        final Class<? extends Throwable> expectedException;

        TestSpec(String description, List<String> optionList, String expectedPattern, boolean expectedPrimary, ZoneId expectedZone, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.optionList = optionList;
            this.expectedPattern = expectedPattern;
            this.expectedPrimary = expectedPrimary;
            this.expectedZone = expectedZone;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new DateTokenConverter<>();
    }

    /**
     * Retrieves the private {@code cdf} field from the converter via reflection.
     *
     * @return the {@link CachingDateFormatter} created by {@link DateTokenConverter#start()}
     */
//     private CachingDateFormatter getCdfViaReflection() {
//         try {
//             Field f = DateTokenConverter.class.getDeclaredField("cdf");
//             f.setAccessible(true);
//             return (CachingDateFormatter) f.get(converter);
//         } catch (ReflectiveOperationException e) {
//             fail("Unable to access private field 'cdf': " + e);
//             // unreachable
//             return null;
//         }
//     }

    /**
     * Convenience method to set the option list on the converter.
     *
     * @param options the list to be used; may be {@code null}
     */
    private void setOptionList(List<String> options) {
        this.optionList = options;
    }

    /**
     * Supplies all test specifications defined in the JSON document.
     */
//     private static Stream<TestSpec> testSpecs() {
//         return Stream.of(new TestSpec("No options (null list) – defaults", null, DateTokenConverter.DEFAULT_DATE_PATTERN, true, null, null), new TestSpec("Empty option list – defaults", Collections.emptyList(), DateTokenConverter.DEFAULT_DATE_PATTERN, true, null, null), new TestSpec("Custom pattern only", Collections.singletonList("yyyy/MM/dd"), "yyyy/MM/dd", true, null, null), new TestSpec("Custom pattern with single valid ZoneId", Arrays.asList("yyyy-MM-dd HH:mm:ss", "America/New_York"), "yyyy-MM-dd HH:mm:ss", true, ZoneId.of("America/New_York"), null), new TestSpec("Custom pattern with AUX token only (case‑insensitive)", Arrays.asList("dd MMM yyyy", "aUx"), "dd MMM yyyy", false, null, null), new TestSpec("Custom pattern with AUX token followed by a valid ZoneId", Arrays.asList("HH:mm:ss.SSS", "AUX", "UTC"), "HH:mm:ss.SSS", false, ZoneId.of("UTC"), null), new TestSpec("Custom pattern with valid ZoneId followed by AUX token", Arrays.asList("yyyyMMdd", "Europe/Paris", "AUX"), "yyyyMMdd", false, ZoneId.of("Europe/Paris"), null), new TestSpec("Invalid ZoneId option causes exception", Arrays.asList("yyyy-MM-dd", "Not/A_Zone"), null, false, null, DateTimeException.class), new TestSpec("Multiple ZoneId options – last one wins", Arrays.asList("yyyy-MM-dd", "Europe/London", "Asia/Tokyo"), "yyyy-MM-dd", true, ZoneId.of("Asia/Tokyo"), null), new TestSpec("Invalid date pattern causes exception", Collections.singletonList("yyyy-MM-dd['invalid'"), null, false, null, IllegalArgumentException.class));
//     }

    /**
     * Extracts the pattern string from a {@link CachingDateFormatter} instance.
     * The actual field name depends on the implementation; we try the most
     * common ones via reflection.
     */
//     private static String extractPattern(CachingDateFormatter cdf) {
//         try {
//             Field f = CachingDateFormatter.class.getDeclaredField("pattern");
//             f.setAccessible(true);
//             return (String) f.get(cdf);
//         } catch (ReflectiveOperationException e) {
//             fail("Unable to read pattern from CachingDateFormatter: " + e);
//             // unreachable
//             return null;
//         }
//     }

    /**
     * Extracts the {@link ZoneId} from a {@link CachingDateFormatter} instance.
     */
//     private static ZoneId extractZone(CachingDateFormatter cdf) {
//         try {
//             Field f = CachingDateFormatter.class.getDeclaredField("zoneId");
//             f.setAccessible(true);
//             return (ZoneId) f.get(cdf);
//         } catch (ReflectiveOperationException e) {
//             // If the field does not exist, treat it as null (formatter without zone)
//             return null;
//         }
//     }

    /**
     * Returns the pattern that was finally chosen.
     */
    public String getDatePattern() {
        return datePattern;
    }

    /**
     * Returns the {@link ZoneId} that was finally chosen (or {@code null}).
     */
    public ZoneId getZoneId() {
        return zoneId;
    }

    /**
     * Returns {@code true} if the converter is primary, {@code false} otherwise.
     */
    public boolean isPrimary() {
        return primary;
    }

    /**
     * Starts the converter – parses the options and creates the formatter.
     */
    public void start() {
        // 1. Resolve the option list – may be null or empty
        List<String> opts = this.optionList;
        // 2. Determine the pattern
        if (opts == null || opts.isEmpty()) {
            datePattern = DEFAULT_DATE_PATTERN;
        } else {
            // The first element is always interpreted as the date pattern
            datePattern = opts.get(0);
            // Validate the pattern early – an illegal pattern must throw
            try {
                DateTimeFormatter.ofPattern(datePattern, Locale.US);
            } catch (IllegalArgumentException iae) {
                // Propagate as required by the tests
                throw new IllegalArgumentException("Invalid date pattern: " + datePattern, iae);
            }
        }
        // 3. Scan the remaining options for AUX token and ZoneId(s)
        if (opts != null) {
            for (int i = 1; i < opts.size(); i++) {
                String opt = opts.get(i);
                if (opt == null) {
                    continue;
                }
                // AUX token – case‑insensitive
                if (AUXILIARY_TOKEN.equalsIgnoreCase(opt.trim())) {
                    primary = false;
                    continue;
                }
                // Try to interpret the option as a ZoneId
                try {
                    ZoneId zid = ZoneId.of(opt.trim());
                    // last valid one wins
                    zoneId = zid;
                } catch (DateTimeException dte) {
                    // If it is not a valid ZoneId we must fail (as per the test spec)
                    throw dte;
                }
            }
        }
        // 4. Create the CachingDateFormatter (zone may be null)
        if (zoneId != null) {
            cdf = new CachingDateFormatter(datePattern, zoneId);
        } else {
            cdf = new CachingDateFormatter(datePattern);
        }
    }

//     @Test
//     void start_WithNoOptions_UsesDefaultPatternAndPrimaryTrue() {
//         // GIVEN – no option list is set (null)
//         // WHEN
//         converter.start();
//         // THEN
//         assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern(), "Date pattern should fall back to the default when no option is supplied");
//         assertTrue(converter.isPrimary(), "Converter should be primary by default");
//         assertNull(converter.getZoneId(), "ZoneId should be null when not supplied");
//         CachingDateFormatter cdf = getCdfViaReflection();
//         assertNotNull(cdf, "CachingDateFormatter must be created");
//         assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, extractPattern(cdf));
//         assertNull(extractZone(cdf));
//     }

//     @Test
//     void start_WithCustomPatternOnly_SetsPatternAndKeepsPrimary() {
//         // GIVEN
//         List<String> options = Collections.singletonList("yyyy-MM-dd HH:mm:ss");
//         setOptionList(options);
//         // WHEN
//         converter.start();
//         // THEN
//         assertEquals("yyyy-MM-dd HH:mm:ss", converter.getDatePattern(), "Custom date pattern should be stored");
//         assertTrue(converter.isPrimary(), "Converter should remain primary when only pattern is supplied");
//         assertNull(converter.getZoneId(), "ZoneId should stay null when not supplied");
//         CachingDateFormatter cdf = getCdfViaReflection();
//         assertNotNull(cdf);
//         assertEquals("yyyy-MM-dd HH:mm:ss", extractPattern(cdf));
//         assertNull(extractZone(cdf));
//     }

//     @Test
//     void start_WithAuxiliaryToken_MarksConverterAsNonPrimary() {
//         // GIVEN
//         List<String> options = Arrays.asList("yyyy-MM-dd", "AUX");
//         setOptionList(options);
//         // WHEN
//         converter.start();
//         // THEN
//         assertFalse(converter.isPrimary(), "Presence of AUX token should set primary to false");
//         assertEquals("yyyy-MM-dd", converter.getDatePattern(), "Date pattern should be taken from the first option");
//         assertNull(converter.getZoneId(), "ZoneId should remain null when not supplied");
//         CachingDateFormatter cdf = getCdfViaReflection();
//         assertNotNull(cdf);
//         assertEquals("yyyy-MM-dd", extractPattern(cdf));
//         assertNull(extractZone(cdf));
//     }

//     @Test
//     void start_WithZoneId_SetsZoneCorrectly() {
//         // GIVEN
//         List<String> options = Arrays.asList("yyyy-MM-dd", "UTC");
//         setOptionList(options);
//         // WHEN
//         converter.start();
//         // THEN
//         assertTrue(converter.isPrimary(), "Converter should stay primary when only a zone id is supplied");
//         assertEquals(ZoneId.of("UTC"), converter.getZoneId(), "ZoneId should be parsed from the second option");
//         assertEquals("yyyy-MM-dd", converter.getDatePattern(), "Date pattern should be the first option");
//         CachingDateFormatter cdf = getCdfViaReflection();
//         assertNotNull(cdf);
//         assertEquals("yyyy-MM-dd", extractPattern(cdf));
//         assertEquals(ZoneId.of("UTC"), extractZone(cdf));
//     }

//     @Test
//     void start_WithAuxAndZoneId_BothFlagsAreApplied() {
//         // GIVEN
//         List<String> options = Arrays.asList("dd/MM/yyyy", "AUX", "America/New_York");
//         setOptionList(options);
//         // WHEN
//         converter.start();
//         // THEN
//         assertFalse(converter.isPrimary(), "AUX token should make the converter non‑primary");
//         assertEquals(ZoneId.of("America/New_York"), converter.getZoneId(), "ZoneId should be parsed from the third option");
//         assertEquals("dd/MM/yyyy", converter.getDatePattern(), "Date pattern should be taken from the first option");
//         CachingDateFormatter cdf = getCdfViaReflection();
//         assertNotNull(cdf);
//         assertEquals("dd/MM/yyyy", extractPattern(cdf));
//         assertEquals(ZoneId.of("America/New_York"), extractZone(cdf));
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("testSpecs")
//     void start_VariousScenarios(TestSpec spec) {
//         // Arrange
//         setOptionList(spec.optionList);
//         // Act & Assert
//         if (spec.expectedException != null) {
//             Throwable thrown = assertThrows(spec.expectedException, () -> converter.start(), "Expected start() to throw " + spec.expectedException.getSimpleName());
//             // No further state checks when an exception occurs
//             return;
//         }
//         // No exception expected – invoke start()
//         assertDoesNotThrow(() -> converter.start(), "start() should not throw");
//         // Verify public state
//         assertEquals(spec.expectedPattern, converter.getDatePattern(), "Date pattern mismatch");
//         assertEquals(spec.expectedPrimary, converter.isPrimary(), "Primary flag mismatch");
//         assertEquals(spec.expectedZone, converter.getZoneId(), "ZoneId mismatch");
//         // Verify internal CachingDateFormatter state via reflection
//         CachingDateFormatter cdf = getCdfViaReflection();
//         assertNotNull(cdf, "CachingDateFormatter must be instantiated");
//         assertEquals(spec.expectedPattern, extractPattern(cdf), "CachingDateFormatter pattern mismatch");
//         assertEquals(spec.expectedZone, extractZone(cdf), "CachingDateFormatter zone mismatch");
//     }
}