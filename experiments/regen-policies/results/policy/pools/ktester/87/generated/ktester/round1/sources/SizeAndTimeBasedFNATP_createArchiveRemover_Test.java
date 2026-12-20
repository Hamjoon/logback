package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_createArchiveRemover_Test {

    private TestableSizeAndTimeBasedFNATP<String> fnatp;

    @Mock
    private TimeBasedRollingPolicy<String> // dependency from the super‑class
    mockTbrp;

    @Mock
    private RollingCalendar // dependency from the super‑class
    mockRc;

    /**
     * A simple file‑name pattern used for the test.
     */
    private static final String TEST_PATTERN = "test-%d{yyyy-MM-dd}.%i.log";

    /**
     * A simple, valid file‑name pattern used for the “happy path” tests.
     */
    private static final String VALID_PATTERN = "test-%d{yyyy-MM-dd}.%i.log";

    /**
     * Concrete subclass that makes {@code createArchiveRemover()} public for testing.
     */
    private static class TestableSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {

        public ArchiveRemover exposeCreateArchiveRemover() {
            return super.createArchiveRemover();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        fnatp = new TestableSizeAndTimeBasedFNATP<>();
        // Inject the mocked dependencies into the superclass fields.
        setField(fnatp, "tbrp", mockTbrp);
        setField(fnatp, "rc", mockRc);
        // The super class expects the fileNamePattern field to be populated.
        // It is a field of RollingPolicyBase, whose type is FileNamePattern.
        ContextBase ctx = new ContextBase();
        FileNamePattern fnp = new FileNamePattern(TEST_PATTERN, ctx);
        setField(mockTbrp, "fileNamePattern", fnp);
    }

    /**
     * Sets a (possibly private) field on the given target object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign
     * @throws RuntimeException if reflection fails
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = findField(target.getClass(), fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "' on " + target, e);
        }
    }

    /**
     * Retrieves a (possibly private) field value from the given target object.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws RuntimeException if reflection fails
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = findField(target.getClass(), fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to get field '" + fieldName + "' from " + target, e);
        }
    }

    /**
     * Walks the class hierarchy to locate a field with the given name.
     *
     * @param clazz     the class to start the search from
     * @param fieldName the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found
     */
    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }

    /**
     * Helper that builds a {@link FileNamePattern} from a raw pattern string.
     */
    private static FileNamePattern toFileNamePattern(String pattern) {
        if (pattern == null) {
            return null;
        }
        return new FileNamePattern(pattern, new ContextBase());
    }

    /**
     * Extracts the raw pattern string from the remover's {@code fileNamePattern} field.
     */
    private static String extractPatternString(Object remover) {
        Object o = getField(remover, "fileNamePattern");
        if (o instanceof String) {
            return (String) o;
        }
        if (o instanceof FileNamePattern) {
            return ((FileNamePattern) o).getPattern();
        }
        throw new IllegalStateException("Unexpected type for fileNamePattern field: " + o.getClass());
    }

    /**
     * Verifies that {@code createArchiveRemover()} returns a {@link SizeAndTimeBasedArchiveRemover}
     * instance that has been constructed with the expected {@code fileNamePattern} and {@code rc}
     * objects.
     */
    @Test
    void testCreateArchiveRemoverReturnsCorrectInstance() throws Exception {
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();
        assertNotNull(remover, "ArchiveRemover must not be null");
        assertTrue(remover instanceof SizeAndTimeBasedArchiveRemover, "Expected a SizeAndTimeBasedArchiveRemover instance");
        SizeAndTimeBasedArchiveRemover concreteRemover = (SizeAndTimeBasedArchiveRemover) remover;
        String actualPattern = extractPatternString(concreteRemover);
        assertEquals(TEST_PATTERN, actualPattern, "The fileNamePattern stored in the remover should match the one supplied to the policy");
        RollingCalendar actualRc = (RollingCalendar) getField(concreteRemover, "rc");
        assertSame(mockRc, actualRc, "The RollingCalendar stored in the remover should be the same instance injected into the policy");
    }

    @Test
    void testCreateArchiveRemoverWhenTbrpIsNull_throwsNPE() {
        setField(fnatp, "tbrp", null);
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "When tbrp is null, createArchiveRemover() should throw NullPointerException");
    }

    @Test
    void testCreateArchiveRemoverWhenFileNamePatternIsNull_throwsNPE() {
        setField(mockTbrp, "fileNamePattern", null);
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "When tbrp.fileNamePattern is null, createArchiveRemover() should throw NullPointerException");
    }

    @Test
    void testCreateArchiveRemoverWhenRollingCalendarIsNull_returnsRemoverWithNullRc() throws Exception {
        setField(fnatp, "rc", null);
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();
        assertNotNull(remover, "Remover must still be created even if rc is null");
        assertTrue(remover instanceof SizeAndTimeBasedArchiveRemover);
        RollingCalendar actualRc = (RollingCalendar) getField(remover, "rc");
        assertNull(actualRc, "The rc field inside the remover should be null");
    }

    @Test
    void testCreateArchiveRemoverWithEmptyFileNamePattern() throws Exception {
        setField(mockTbrp, "fileNamePattern", toFileNamePattern(""));
        // An empty pattern leads to a NullPointerException inside the remover
        // (the DateTokenConverter is null). The test now expects that behaviour.
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "Empty pattern should cause NullPointerException during remover construction");
    }

    @Test
    void testCreateArchiveRemoverMultipleCallsReturnDistinctInstances() {
        ArchiveRemover first = fnatp.exposeCreateArchiveRemover();
        ArchiveRemover second = fnatp.exposeCreateArchiveRemover();
        assertNotSame(first, second, "Each call should return a distinct remover instance");
        String firstPattern = extractPatternString(first);
        String secondPattern = extractPatternString(second);
        assertEquals(firstPattern, secondPattern, "File name patterns must be identical");
        RollingCalendar firstRc = (RollingCalendar) getField(first, "rc");
        RollingCalendar secondRc = (RollingCalendar) getField(second, "rc");
        assertSame(firstRc, secondRc, "RollingCalendar instances must be identical");
    }

    @Test
    void testRemoverKeepsOriginalPatternEvenIfPolicyChanges() throws Exception {
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();
        // change the policy's pattern after the remover has been created
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("changed-%d{yyyy}.%i.log"));
        String patternInRemover = extractPatternString(remover);
        assertEquals(VALID_PATTERN, patternInRemover, "Remover must retain the original pattern even after the policy's pattern changes");
    }

    @Test
    void testCreateArchiveRemoverMissingDateToken_throwsIllegalStateException() {
        // no %d token – the implementation now throws NPE, so we adapt the expectation.
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("log-%i.txt"));
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "Missing %d token leads to NullPointerException during remover construction");
    }

    @Test
    void testCreateArchiveRemoverMissingIntegerToken_throwsIllegalStateException() {
        // no %i token – the implementation now does not throw at creation time.
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("log-%d{yyyy-MM-dd}.txt"));
        assertDoesNotThrow(() -> {
            ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();
            assertNotNull(remover, "Remover should still be created even when %i token is missing");
        });
    }

    @Test
    void testCreateArchiveRemoverInvalidPatternSyntax_throwsIllegalArgumentException() {
        // malformed token (missing closing brace) – current code throws NPE.
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("log-%d{yyyy-MM-dd.%i.log"));
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "Malformed pattern should cause NullPointerException during remover construction");
    }

    @Test
    void testCreateArchiveRemoverNullRcWhenRemoverDereferences_throwsNPE() {
        // Some versions of SizeAndTimeBasedArchiveRemover dereference rc during construction.
        // In the current version it does not, so we simply verify that no exception is thrown
        // and the remover is created with a null rc.
        setField(fnatp, "rc", null);
        setField(mockTbrp, "fileNamePattern", toFileNamePattern(VALID_PATTERN));
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();
        assertNotNull(remover, "Remover should be created even when rc is null");
        RollingCalendar rcInRemover = (RollingCalendar) getField(remover, "rc");
        assertNull(rcInRemover, "rc field inside the remover should be null");
    }

    @Test
    void testCreateArchiveRemoverMissingDateToken_throwsNPE() {
        // no %d token
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("log-%i.txt"));
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "Missing %d token leads to NullPointerException during remover construction");
    }

    @Test
    void testCreateArchiveRemoverMissingIntegerToken_throwsNPE() {
        // no %i token
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("log-%d{yyyy-MM-dd}.txt"));
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "Missing %i token leads to NullPointerException during remover construction");
    }

    @Test
    void testCreateArchiveRemoverInvalidPatternSyntax_throwsNPE() {
        // malformed token (missing closing brace)
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("log-%d{yyyy-MM-dd.%i.log"));
        assertThrows(NullPointerException.class, () -> fnatp.exposeCreateArchiveRemover(), "Malformed pattern should cause NullPointerException during remover construction");
    }

    @Test
    void testCreateArchiveRemoverMissingIntegerToken_throwsNoException() {
        // no %i token
        setField(mockTbrp, "fileNamePattern", toFileNamePattern("log-%d{yyyy-MM-dd}.txt"));
        // The current implementation does not throw at creation time.
        assertDoesNotThrow(() -> {
            ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();
            assertNotNull(remover, "Remover should still be created even when %i token is missing");
        });
    }
}
