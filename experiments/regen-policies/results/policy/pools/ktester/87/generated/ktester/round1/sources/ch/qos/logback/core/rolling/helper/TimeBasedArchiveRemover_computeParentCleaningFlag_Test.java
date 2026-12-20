package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_computeParentCleaningFlag_Test {

    /**
     * shared mock context used for all FileNamePattern instances
     */
//     private static Context mockContext;

    /**
     * a simple RollingCalendar – the actual value is irrelevant for the tests
     */
    private static RollingCalendar rollingCalendar;

    private final FileNamePattern fileNamePattern;

//     @BeforeAll
    static void setupBeforeAll() {
        // Mockito creates a mock that satisfies the Context interface
        //         mockContext = mock(Context.class);
        // any valid date pattern works; we use a simple one
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
    }

    /* --------------------------------------------------------------
     *  Helper method to set the package‑private field 'headTokenConverter'
     * -------------------------------------------------------------- */
//     private static void setHeadTokenConverter(FileNamePattern pattern, Converter<Object> head) {
//         try {
//             Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
//             field.setAccessible(true);
//             field.set(pattern, head);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException("Failed to set headTokenConverter via reflection", e);
//         }
//     }

    /**
     * Computes whether the {@link FileNamePattern} may create sub‑folders.
     *
     * @param fileNamePattern the pattern to analyse; must not be {@code null}
     * @return {@code true} if the pattern can generate a sub‑directory, {@code false}
     *         otherwise.
     */
    public boolean computeParentCleaningFlag(FileNamePattern fileNamePattern) {
        // defensive null‑check – the test suite expects an NPE for a null argument
        Objects.requireNonNull(fileNamePattern, "fileNamePattern must not be null");
        // Ensure the pattern has been parsed; without this the internal converter chain
        // (headTokenConverter) is null and subsequent calls would fail.
        // parse() is idempotent – invoking it on an already‑parsed pattern is safe.
        fileNamePattern.parse();
        // Primary date token converter – this is the entry point for the analysis.
        DateTokenConverter<Object> dtc = fileNamePattern.getPrimaryDateTokenConverter();
        // According to the original contract a missing primary date token is a programming error.
        // Let the NPE surface (the corresponding test is commented out but kept for reference).
        String datePattern = dtc.getDatePattern();
        // If the date pattern itself contains a '/', the pattern will create a sub‑folder.
        if (datePattern != null && datePattern.indexOf('/') >= 0) {
            return true;
        }
        // Walk the converter chain after the primary date token looking for literals that contain '/'.
        Converter<Object> next = dtc.getNext();
        while (next != null) {
            if (next instanceof LiteralConverter) {
                // LiteralConverter#convert(null) returns the literal string.
                String literal = ((LiteralConverter) next).convert(null);
                if (literal != null && literal.indexOf('/') >= 0) {
                    return true;
                }
            }
            // Continue traversing the chain.
            next = next.getNext();
        }
        // No '/' found – the pattern does not create sub‑folders.
        return false;
    }

    /**
     * When the date pattern itself contains a '/' character the method must return {@code true}.
     */
//     @Test
//     void whenDatePatternContainsSlash_thenParentCleaningFlagIsTrue() {
//         // pattern where the date token includes a slash (e.g. year/month/day)
//         String pattern = "%d{yyyy/MM/dd}";
//         FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
//         boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
//         assertTrue(flag, "Parent cleaning flag should be true when date pattern contains '/'");
//     }

    /**
     * When a literal string that follows the date token contains a '/' character the method must return {@code true}.
     */
//     @Test
//     void whenLiteralAfterDateContainsSlash_thenParentCleaningFlagIsTrue() {
//         // pattern where the literal part after the date token contains a slash
//         String pattern = "%d{yyyy-MM-dd}/logs";
//         FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
//         boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
//         assertTrue(flag, "Parent cleaning flag should be true when a literal after the date token contains '/'");
//     }

    /**
     * When neither the date pattern nor any following literal contains a '/' character the method must return {@code false}.
     */
//     @Test
//     void whenNoSlashInPattern_thenParentCleaningFlagIsFalse() {
//         // pattern without any slash characters
//         String pattern = "%d{yyyy-MM-dd}log";
//         FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
//         boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
//         assertFalse(flag, "Parent cleaning flag should be false when pattern contains no '/'");
//     }

    /**
     * Slash appears before the primary date token – it must be ignored, therefore {@code false}.
     */
//     @Test
//     void whenSlashBeforePrimaryDateToken_thenParentCleaningFlagIsFalse() {
//         String pattern = "/%d{yyyyMMdd}-%i.log";
//         FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
//         boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
//         assertFalse(flag, "Slash before the primary date token must be ignored");
//     }

    /**
     * Real pattern where a literal after the primary date token contains a '/' – should return {@code true}.
     */
//     @Test
//     void whenRealPatternHasSlashAfterDate_thenParentCleaningFlagIsTrue() {
//         String pattern = "log-%d{yyyyMMdd}/%i.log";
//         FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
//         boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
//         assertTrue(flag, "Slash after the date token must trigger parent cleaning");
//     }

    /**
     * Real pattern with no slash anywhere – should return {@code false}.
     */
//     @Test
//     void whenRealPatternHasNoSlash_thenParentCleaningFlagIsFalse() {
//         String pattern = "log-%d{yyyyMMdd}-%i.log";
//         FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
//         boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
//         assertFalse(flag, "No slash anywhere should result in false");
//     }

    /**
     * Real pattern where the date pattern itself contains a '/' – should return {@code true}.
     */
//     @Test
//     void whenRealPatternDatePatternHasSlash_thenParentCleaningFlagIsTrue() {
//         String pattern = "log-%d{yyyy/MM/dd}-%i.log";
//         FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
//         boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
//         assertTrue(flag, "Slash inside the date pattern must trigger parent cleaning");
//     }

    /**
     * Passing {@code null} as the {@link FileNamePattern} argument must throw a {@link NullPointerException}.
     */
//     @Test
//     void whenFileNamePatternIsNull_thenThrowsNPE() {
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, rollingCalendar);
//         assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(null));
//     }
}