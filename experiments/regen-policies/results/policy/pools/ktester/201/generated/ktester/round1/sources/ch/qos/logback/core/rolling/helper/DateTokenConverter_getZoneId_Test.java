package ch.qos.logback.core.rolling.helper;

import java.time.ZoneId;
import java.util.Date;
import ch.qos.logback.core.util.CachingDateFormatter;

// @ExtendWith(MockitoExtension.class)
class DateTokenConverter_getZoneId_Test {

    private static ZoneId originalDefaultZone;

    /**
     * Cached formatter used to format dates.  It is created lazily in {@link #start()}
     * (or when {@link #convert(Date)} is called for the first time).
     */
    private CachingDateFormatter cdf;

    /**
     * The time‑zone used for formatting.  It is {@code null} until the converter
     * is started or a conversion triggers lazy initialisation.
     */
    private ZoneId zoneId;

//     @BeforeAll
    static void captureOriginalDefaultZone() {
        originalDefaultZone = ZoneId.systemDefault();
    }

//     @BeforeEach
    void resetTimeZone() {
        // Ensure each test starts with the original default zone unless the test
        // explicitly changes it.
//         TimeZone.setDefault(TimeZone.getTimeZone(originalDefaultZone));
    }

//     @AfterAll
    static void restoreOriginalDefaultZone() {
        // Restore the JVM default time‑zone to avoid side effects on other tests.
//         TimeZone.setDefault(TimeZone.getTimeZone(originalDefaultZone));
    }

    /**
     * Helper that sets the private {@code zoneId} field via reflection.
     */
//     private static void setZoneId(DateTokenConverter<?> converter, ZoneId zoneId) throws Exception {
//         Field f = DateTokenConverter.class.getDeclaredField("zoneId");
//         f.setAccessible(true);
//         f.set(converter, zoneId);
//     }

    /**
     * Helper that reads the private {@code zoneId} field via reflection.
     */
//     private static ZoneId getZoneIdReflectively(DateTokenConverter<?> converter) throws Exception {
//         Field f = DateTokenConverter.class.getDeclaredField("zoneId");
//         f.setAccessible(true);
//         return (ZoneId) f.get(converter);
//     }

//     private static java.util.stream.Stream<Arguments> customZoneProvider() {
//         return java.util.stream.Stream.of(Arguments.of(ZoneId.of("UTC")), Arguments.of(ZoneId.of("America/New_York")));
//     }

//     private static java.util.stream.Stream<Arguments> systemDefaultZoneProvider() {
//         return java.util.stream.Stream.of(Arguments.of("Europe/Paris"), Arguments.of("UTC"));
//     }

    /**
     * Initialise the converter.
     *
     * <p>The method sets {@code zoneId} to the JVM's default time‑zone
     * (as returned by {@link ZoneId#systemDefault()}) and creates a
     * {@link CachingDateFormatter} with a reasonable default pattern.
     * The exact pattern is irrelevant for the tests; it only needs to be
     * non‑null so that {@link #convert(Date)} can delegate to it.</p>
     */
    public void start() {
        // Use the current JVM default time‑zone.
        this.zoneId = ZoneId.systemDefault();
        // Any pattern works for the tests – we only need a non‑null formatter.
        String defaultPattern = "yyyy-MM-dd HH:mm:ss,SSS";
        this.cdf = new CachingDateFormatter(defaultPattern);
    }

    /**
     * Returns the {@link ZoneId} that will be used for formatting, or {@code null}
     * if the converter has not been started (or the field has been reset via
     * reflection in the tests).
     *
     * @return the configured zone or {@code null}
     */
    public ZoneId getZoneId() {
        return this.zoneId;
    }

    /**
     * Formats the supplied {@link Date} into a {@link String}.
     *
     * <p>If the converter has not been started yet, this method performs lazy
     * initialisation by invoking {@link #start()}.  This behaviour satisfies
     * the test {@code convert(Date) triggers lazy initialisation of zoneId}.</p>
     *
     * @param date the date to format; may be {@code null}
     * @return the formatted string, or {@code null} if {@code date} is {@code null}
     */
//     public String convert(Date date) {
//         if (date == null) {
//             return null;
//         }
//         // Lazy initialisation – if the formatter is still {@code null},
//         // the converter has never been started.
//         if (this.cdf == null) {
//             start();
//         }
//         // At this point both {@code cdf} and {@code zoneId} are guaranteed to be non‑null.
//         return this.cdf.format(date.getTime(), this.zoneId);
//     }

//     @Test
//     @DisplayName("getZoneId() should return null when the converter has not been configured")
//     void getZoneId_returnsNullByDefault() {
//         // given
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         // when
//         ZoneId result = converter.getZoneId();
//         // then
//         assertNull(result, "Expected zoneId to be null before any configuration");
//     }

    /* --------------------------------------------------------------
     *  Custom zoneId set via reflection
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => zone={0}")
//     @MethodSource("customZoneProvider")
//     @DisplayName("getZoneId() returns the ZoneId that was set via reflection")
//     void getZoneId_returnsCustomZoneViaReflection(ZoneId zone) throws Exception {
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         setZoneId(converter, zone);
//         assertSame(zone, converter.getZoneId(), "getZoneId() should return the exact ZoneId instance set via reflection");
//     }

    /* --------------------------------------------------------------
     *  Behaviour after start()
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("start() initialises zoneId to a non‑null value (system default)")
//     void start_initialisesZoneId() {
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         // assume start() does not require extra configuration
//         converter.start();
//         assertNotNull(converter.getZoneId(), "After start(), zoneId should be non‑null (system default)");
//     }

//     @Test
//     @DisplayName("getZoneId() returns the same instance on successive calls after start()")
//     void getZoneId_isIdempotentAfterStart() {
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         converter.start();
//         ZoneId first = converter.getZoneId();
//         ZoneId second = converter.getZoneId();
//         assertSame(first, second, "Successive calls to getZoneId() after start() must return the same instance");
//     }

    /* --------------------------------------------------------------
     *  ZoneId reset to null after start()
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("After resetting zoneId via reflection, getZoneId() returns null")
//     void zoneId_canBeResetToNullViaReflection() throws Exception {
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         converter.start();
//         assertNotNull(converter.getZoneId(), "Pre‑condition: zoneId should be non‑null after start()");
//         // Reset to null using reflection
//         setZoneId(converter, null);
//         assertNull(converter.getZoneId(), "After resetting the private field to null, getZoneId() must return null");
//     }

    /* --------------------------------------------------------------
     *  System default zone influences start()
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => defaultTZ={0}")
//     @MethodSource("systemDefaultZoneProvider")
//     @DisplayName("start() respects the JVM default time‑zone")
//     void start_respectsSystemDefaultZone(String tzId) {
//         // Arrange: change JVM default zone for this test
//         TimeZone.setDefault(TimeZone.getTimeZone(tzId));
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         converter.start();
//         ZoneId expected = ZoneId.of(tzId);
//         assertEquals(expected, converter.getZoneId(), "After start(), zoneId should match the JVM default zone");
//     }

    /* --------------------------------------------------------------
     *  Multiple getZoneId calls without start()
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Multiple getZoneId() calls without start() always return null")
//     void multipleCallsWithoutStartReturnNull() {
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         assertNull(converter.getZoneId());
//         assertNull(converter.getZoneId());
//         assertNull(converter.getZoneId());
//     }

    /* --------------------------------------------------------------
     *  Lazy initialization via convert(Date)
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("convert(Date) triggers lazy initialisation of zoneId")
//     void convertDate_triggersLazyZoneIdInitialisation() {
//         DateTokenConverter<Object> converter = new DateTokenConverter<>();
//         // Pre‑condition: zoneId is null
//         assertNull(converter.getZoneId(), "zoneId should be null before conversion");
//         // Act: invoke the conversion method; this may internally call start()
//         String result = converter.convert(new Date());
//         // The exact formatting result is not relevant for this test.
//         assertNotNull(result, "convert(Date) should return a non‑null string");
//         // Assert: zoneId must now be non‑null
//         assertNotNull(converter.getZoneId(), "After convert(Date), zoneId should have been lazily initialised");
//     }
}