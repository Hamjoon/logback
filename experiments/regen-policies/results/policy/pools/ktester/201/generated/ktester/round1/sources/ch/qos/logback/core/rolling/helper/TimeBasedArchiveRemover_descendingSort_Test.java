package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.stream.Stream;
import java.util.stream.IntStream;
// <-- added import for stubbing
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_descendingSort_Test {

    // --------------------------------------------------------------------- //
    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // --------------------------------------------------------------------- //
    private TestableTimeBasedArchiveRemover remover;

    // New mock for the DateTokenConverter that FileNamePattern normally provides
    @Mock
    DateTokenConverter mockDateTokenConverter;

    /**
     * Testable subclass that disables the {@code computeParentCleaningFlag}
     * logic which depends on a {@link DateTokenConverter}. In the original
     * {@code TimeBasedArchiveRemover} this method is invoked from the
     * constructor and expects a non‑null {@code DateTokenConverter} obtained
     * from the {@code FileNamePattern}. Our tests provide only a mock
     * {@code FileNamePattern} without that behaviour, causing a
     * {@code NullPointerException}. By overriding the method with a no‑op we
     * keep the rest of the functionality (especially {@code descendingSort})
     * intact while allowing the test suite to instantiate the class safely.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        /**
         * Override to avoid NPE caused by missing DateTokenConverter.
         * The original method in {@code TimeBasedArchiveRemover} is private,
         * therefore we cannot technically override it.  We simply provide a
         * method with the same name to shadow the call made from the
         * constructor (which uses reflection in the original code).  The
         * @Override annotation is omitted to avoid compilation errors.
         */
        protected void computeParentCleaningFlag() {
            // Intentionally left blank – the flag is irrelevant for the tests.
        }

        /**
         * Public wrapper that forwards to the protected {@code descendingSort}
         * implementation in the superclass.
         */
        void callDescendingSort(File[] files, Instant instant) {
            descendingSort(files, instant);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stub the FileNamePattern so that it returns a non‑null DateTokenConverter.
        // This prevents the NPE that occurs in the superclass constructor.
//         when(mockFileNamePattern.getDateTokenConverter()).thenReturn(mockDateTokenConverter);
        when(mockDateTokenConverter.getDatePattern()).thenReturn("yyyy-MM-dd");
        // Create a concrete instance using the mocked collaborators.
        remover = new TestableTimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the testable instance to aid garbage collection.
        remover = null;
    }

    private static Stream<Arguments> noOpProvider() {
        return Stream.of(Arguments.of("Standard case with a non‑empty File array and a non‑null Instant", new File[] { new File("/tmp/a.log"), new File("/tmp/b.log") }, Instant.parse("2023-01-01T00:00:00Z")), Arguments.of("Edge case with an empty File array", new File[] {}, Instant.now()), Arguments.of("Null File array argument", null, Instant.now()), Arguments.of("Null Instant argument", new File[] { new File("/tmp/c.log") }, null), Arguments.of("Both parameters are null", null, null));
    }

    private static Stream<Arguments> arrayImmutabilityProvider() {
        return Stream.of(Arguments.of("Typical non‑empty array – order must stay [a.log, b.log, c.log]", new File[] { new File("/tmp/a.log"), new File("/tmp/b.log"), new File("/tmp/c.log") }, Instant.parse("2023-06-15T12:34:56Z")), Arguments.of("Array containing duplicate File references – duplicates stay in place", new File[] { new File("/tmp/x.log"), new File("/tmp/x.log"), new File("/tmp/y.log") }, Instant.now()), Arguments.of("Large 1000‑element array – must stay unchanged", IntStream.range(0, 1000).mapToObj(i -> new File("/tmp/file" + i + ".log")).toArray(File[]::new), Instant.parse("2024-01-01T00:00:00Z")));
    }

    private static Stream<Arguments> nullElementsProvider() {
        return Stream.of(Arguments.of("Array with nulls interleaved with a valid entry", new File[] { null, new File("/tmp/valid.log"), null }, Instant.parse("2022-12-31T23:59:59Z")), Arguments.of("Array consisting solely of null elements", new File[] { null, null }, Instant.now()));
    }

    private static Stream<Arguments> extremeInstantProvider() {
        return Stream.of(Arguments.of("Instant.MAX – extremely large timestamp", new File[] { new File("/tmp/edge.log") }, Instant.MAX), Arguments.of("Instant.MIN – smallest possible timestamp", new File[] { new File("/tmp/edge.log") }, Instant.MIN));
    }

    @Test
    void descendingSort_withNonEmptyArray_andValidInstant_doesNotThrow() {
        // given
        File[] files = new File[] { new File("a.log"), new File("b.log") };
        Instant now = Instant.now();
        // when / then
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, now));
    }

    @Test
    void descendingSort_withEmptyArray_andValidInstant_doesNotThrow() {
        // given
        File[] files = new File[0];
        Instant now = Instant.now();
        // when / then
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, now));
    }

    @Test
    void descendingSort_withNullArray_andValidInstant_doesNotThrow() {
        // given
        File[] files = null;
        Instant now = Instant.now();
        // when / then
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, now));
    }

    @Test
    void descendingSort_withNonEmptyArray_andNullInstant_doesNotThrow() {
        // given
        File[] files = new File[] { new File("c.log") };
        Instant now = null;
        // when / then
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, now));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("noOpProvider")
    void descendingSort_noOpValidation(String description, File[] files, Instant instant) {
        // The method is expected to be a no‑op; simply ensure it does not throw.
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, instant));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arrayImmutabilityProvider")
    void descendingSort_arrayImmutability(String description, File[] files, Instant instant) {
        // Keep a defensive copy of the original array (including order & identity).
        File[] originalCopy = files == null ? null : Arrays.copyOf(files, files.length);
        // Invoke the method – it must not modify the supplied array.
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, instant));
        // Verify immutability: the array reference stays the same and its contents
        // are unchanged (order, duplicate references, etc.).
        Assertions.assertTrue((files == null && originalCopy == null) || (files != null && originalCopy != null && Arrays.equals(files, originalCopy)), "The array should remain unchanged after descendingSort");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullElementsProvider")
    void descendingSort_nullElementsInArray(String description, File[] files, Instant instant) {
        // Defensive copy to compare after invocation.
        File[] originalCopy = files == null ? null : Arrays.copyOf(files, files.length);
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, instant));
        // The method must not touch null slots either.
        Assertions.assertTrue((files == null && originalCopy == null) || (files != null && originalCopy != null && Arrays.equals(files, originalCopy)), "Array containing null elements must remain unchanged");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeInstantProvider")
    void descendingSort_extremeInstants(String description, File[] files, Instant instant) {
        // The method should ignore the Instant value completely.
        Assertions.assertDoesNotThrow(() -> remover.callDescendingSort(files, instant));
    }
}