package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_computeParentCleaningFlag_Test {

    /**
     * shared mock context used for all FileNamePattern instances
     */
    private static Context mockContext;

    /**
     * a simple RollingCalendar – the actual value is irrelevant for the tests
     */
    private static RollingCalendar rollingCalendar;

    @BeforeAll
    static void setupBeforeAll() {
        // Mockito creates a mock that satisfies the Context interface
//         mockContext = mock(Context.class);
        // any valid date pattern works; we use a simple one
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
    }

    /* --------------------------------------------------------------
     *  Helper method to set the package‑private field 'headTokenConverter'
     * -------------------------------------------------------------- */
    private static void setHeadTokenConverter(FileNamePattern pattern, Converter<Object> head) {
        try {
            Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
            field.setAccessible(true);
            field.set(pattern, head);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set headTokenConverter via reflection", e);
        }
    }

    /**
     * When the date pattern itself contains a '/' character the method must return {@code true}.
     */
    @Test
    void whenDatePatternContainsSlash_thenParentCleaningFlagIsTrue() {
        // pattern where the date token includes a slash (e.g. year/month/day)
        String pattern = "%d{yyyy/MM/dd}";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
        assertTrue(flag, "Parent cleaning flag should be true when date pattern contains '/'");
    }

    /**
     * When a literal string that follows the date token contains a '/' character the method must return {@code true}.
     */
    @Test
    void whenLiteralAfterDateContainsSlash_thenParentCleaningFlagIsTrue() {
        // pattern where the literal part after the date token contains a slash
        String pattern = "%d{yyyy-MM-dd}/logs";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
        assertTrue(flag, "Parent cleaning flag should be true when a literal after the date token contains '/'");
    }

    /**
     * When neither the date pattern nor any following literal contains a '/' character the method must return {@code false}.
     */
    @Test
    void whenNoSlashInPattern_thenParentCleaningFlagIsFalse() {
        // pattern without any slash characters
        String pattern = "%d{yyyy-MM-dd}log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
        assertFalse(flag, "Parent cleaning flag should be false when pattern contains no '/'");
    }

    /**
     * Slash appears before the primary date token – it must be ignored, therefore {@code false}.
     */
    @Test
    void whenSlashBeforePrimaryDateToken_thenParentCleaningFlagIsFalse() {
        String pattern = "/%d{yyyyMMdd}-%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
        assertFalse(flag, "Slash before the primary date token must be ignored");
    }

    /**
     * Real pattern where a literal after the primary date token contains a '/' – should return {@code true}.
     */
    @Test
    void whenRealPatternHasSlashAfterDate_thenParentCleaningFlagIsTrue() {
        String pattern = "log-%d{yyyyMMdd}/%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
        assertTrue(flag, "Slash after the date token must trigger parent cleaning");
    }

    /**
     * Real pattern with no slash anywhere – should return {@code false}.
     */
    @Test
    void whenRealPatternHasNoSlash_thenParentCleaningFlagIsFalse() {
        String pattern = "log-%d{yyyyMMdd}-%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
        assertFalse(flag, "No slash anywhere should result in false");
    }

    /**
     * Real pattern where the date pattern itself contains a '/' – should return {@code true}.
     */
    @Test
    void whenRealPatternDatePatternHasSlash_thenParentCleaningFlagIsTrue() {
        String pattern = "log-%d{yyyy/MM/dd}-%i.log";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, mockContext);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        boolean flag = remover.computeParentCleaningFlag(fileNamePattern);
        assertTrue(flag, "Slash inside the date pattern must trigger parent cleaning");
    }

    /**
     * Mocked pattern where the primary {@link DateTokenConverter}'s date pattern contains a '/'.
     * The method should return {@code true} without inspecting any literals.
     */
//     @Test
//     void mockedPrimaryDatePatternContainsSlash_returnsTrue() {
//         // --- mock DateTokenConverter ---
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDateConverter = mock(DateTokenConverter.class);
//         when(mockDateConverter.getDatePattern()).thenReturn("yyyy/MM/dd");
//         // head token points to the date converter (no next needed)
//         when(mockDateConverter.getNext()).thenReturn(null);
//         // --- mock FileNamePattern ---
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDateConverter);
//         // set the package‑private field 'headTokenConverter' via reflection
//         setHeadTokenConverter(mockPattern, mockDateConverter);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertTrue(remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * Mocked pattern where the date pattern has no '/', but a following {@link LiteralConverter}
     * returns a string containing '/'.
     */
//     @Test
//     void mockedLiteralAfterDateContainsSlash_returnsTrue() {
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         // literal after date
//         LiteralConverter mockLiteral = mock(LiteralConverter.class);
//         when(mockLiteral.convert(null)).thenReturn("/logs/");
//         // chain: date -> literal -> null
//         when(mockDate.getNext()).thenReturn(mockLiteral);
//         when(mockLiteral.getNext()).thenReturn(null);
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         setHeadTokenConverter(mockPattern, mockDate);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertTrue(remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * Mocked pattern where neither the date pattern nor any following literals contain '/'.
     */
//     @Test
//     void mockedNoSlashAnywhere_returnsFalse() {
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         LiteralConverter mockLiteral = mock(LiteralConverter.class);
//         when(mockLiteral.convert(null)).thenReturn("-log");
//         when(mockDate.getNext()).thenReturn(mockLiteral);
//         when(mockLiteral.getNext()).thenReturn(null);
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         setHeadTokenConverter(mockPattern, mockDate);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertFalse(remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * Mocked pattern where a non‑literal converter appears between the date token and
     * a literal that contains '/'.
     */
//     @Test
//     void mockedNonLiteralBetweenDateAndSlashLiteral_returnsTrue() {
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         // some other converter (e.g., IntegerTokenConverter) that does not implement LiteralConverter
//         @SuppressWarnings("unchecked")
//         Converter<Object> mockOther = mock(Converter.class);
//         // literal that contains slash
//         LiteralConverter mockLiteral = mock(LiteralConverter.class);
//         when(mockLiteral.convert(null)).thenReturn("/archive");
//         // chain: date -> other -> literal -> null
//         when(mockDate.getNext()).thenReturn(mockOther);
//         when(mockOther.getNext()).thenReturn(mockLiteral);
//         when(mockLiteral.getNext()).thenReturn(null);
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         setHeadTokenConverter(mockPattern, mockDate);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertTrue(remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * Mocked pattern with several literals after the date token; a later literal contains '/'.
     */
//     @Test
//     void mockedMultipleLiteralsLaterContainsSlash_returnsTrue() {
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         LiteralConverter firstLiteral = mock(LiteralConverter.class);
//         when(firstLiteral.convert(null)).thenReturn("-app");
//         LiteralConverter secondLiteral = mock(LiteralConverter.class);
//         when(secondLiteral.convert(null)).thenReturn("/old");
//         // chain: date -> firstLiteral -> secondLiteral -> null
//         when(mockDate.getNext()).thenReturn(firstLiteral);
//         when(firstLiteral.getNext()).thenReturn(secondLiteral);
//         when(secondLiteral.getNext()).thenReturn(null);
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         setHeadTokenConverter(mockPattern, mockDate);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertTrue(remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * Mocked pattern where after the date token only non‑Literal converters appear.
     * The method should return {@code false}.
     */
//     @Test
//     void mockedOnlyNonLiteralAfterDate_returnsFalse() {
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         // non‑literal converter (e.g., IntegerTokenConverter)
//         @SuppressWarnings("unchecked")
//         Converter<Object> mockInt = mock(Converter.class);
//         // chain: date -> intConverter -> null
//         when(mockDate.getNext()).thenReturn(mockInt);
//         when(mockInt.getNext()).thenReturn(null);
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         setHeadTokenConverter(mockPattern, mockDate);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertFalse(remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * Passing {@code null} as the {@link FileNamePattern} argument must throw a {@link NullPointerException}.
     */
    @Test
    void whenFileNamePatternIsNull_thenThrowsNPE() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, rollingCalendar);
        assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(null));
    }

    /**
     * If {@link FileNamePattern#getPrimaryDateTokenConverter()} returns {@code null},
     * a {@link NullPointerException} is expected when the method dereferences it.
     */
//     @Test
//     void whenPrimaryDateTokenConverterIsNull_thenThrowsNPE() {
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(null);
//         // headTokenConverter is irrelevant for this case
//         setHeadTokenConverter(mockPattern, null);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * If the primary {@link DateTokenConverter}'s {@code getDatePattern()} returns {@code null},
     * a {@link NullPointerException} must be thrown when {@code indexOf('/')} is invoked.
     */
//     @Test
//     void whenDatePatternIsNull_thenThrowsNPE() {
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn(null);
//         when(mockDate.getNext()).thenReturn(null);
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         setHeadTokenConverter(mockPattern, mockDate);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         assertThrows(NullPointerException.class, () -> remover.computeParentCleaningFlag(mockPattern));
//     }

    /**
     * If a {@link LiteralConverter}'s {@code convert(null)} throws a runtime exception,
     * the exception must propagate out of {@code computeParentCleaningFlag}.
     */
//     @Test
//     void whenLiteralConvertThrowsException_thenExceptionPropagates() {
//         @SuppressWarnings("unchecked")
//         DateTokenConverter<Object> mockDate = mock(DateTokenConverter.class);
//         when(mockDate.getDatePattern()).thenReturn("yyyyMMdd");
//         LiteralConverter mockLiteral = mock(LiteralConverter.class);
//         when(mockLiteral.convert(null)).thenThrow(new IllegalStateException("conversion failed"));
//         when(mockDate.getNext()).thenReturn(mockLiteral);
//         when(mockLiteral.getNext()).thenReturn(null);
//         FileNamePattern mockPattern = mock(FileNamePattern.class);
//         when(mockPattern.getPrimaryDateTokenConverter()).thenReturn(mockDate);
//         setHeadTokenConverter(mockPattern, mockDate);
//         TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, rollingCalendar);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> remover.computeParentCleaningFlag(mockPattern));
//         assertEquals("conversion failed", ex.getMessage());
//     }
}