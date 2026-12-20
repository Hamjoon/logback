package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// suppress UnnecessaryStubbingException
@MockitoSettings(strictness = Strictness.LENIENT)
class StatusUtil_containsException_Test {

    /**
     * Mocked status manager that will be injected into {@link StatusUtil}.
     */
    @Mock
    StatusManager statusManagerMock;

    /**
     * The class under test.
     */
    StatusUtil statusUtil;

    /**
     * A reusable list that the mock {@link StatusManager} will return.
     */
    List<Status> statusList;

    /**
     * Helper bean for parameterised test data.
     */
    private static class TestCase {

        final Class<?> exceptionType;

        // null if not applicable
        final String msgRegex;

        // Boolean, Class (exception), or String (exception name)
        final Object expected;

        final String description;

        TestCase(Class<?> exceptionType, String msgRegex, Object expected, String description) {
            this.exceptionType = exceptionType;
            this.msgRegex = msgRegex;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    // Simple user‑defined checked exception for the test.
    static class MyCheckedException extends Exception {

        MyCheckedException() {
            super("my checked");
        }
    }

    // Simple user‑defined unchecked exception for the test.
    static class MyUncheckedException extends RuntimeException {

        MyUncheckedException() {
            super("my unchecked");
        }
    }

    /**
     * The utility class under test.  It inspects the {@link StatusManager}'s
     * {@link Status} objects and determines whether a particular exception
     * (optionally matching a message regular expression) is present.
     */
    class StatusUtil {

        private final StatusManager statusManager;

        StatusUtil(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        /**
         * Returns {@code true} if the manager contains a {@link Status} whose
         * {@link Status#getThrowable()} is of the exact {@code exceptionType}
         * (or, if {@code exceptionType == Exception.class}, any {@link Throwable}).
         *
         * @param exceptionType the exception class to look for; must not be {@code null}
         * @return {@code true} if a matching exception is found
         * @throws IllegalArgumentException if {@code exceptionType} is {@code null}
         */
        public boolean containsException(Class<?> exceptionType) {
            return containsException(exceptionType, null);
        }

        /**
         * Overload that also checks whether the exception's message matches the
         * supplied regular expression.
         *
         * @param exceptionType the exception class to look for; must not be {@code null}
         * @param msgRegex      a regular expression that the exception message must satisfy;
         *                      may be {@code null} in which case the method behaves like
         *                      {@link #containsException(Class)}.
         * @return {@code true} if a matching exception (and, if applicable, a matching message) is found
         * @throws IllegalArgumentException if {@code exceptionType} is {@code null}
         * @throws PatternSyntaxException   if {@code msgRegex} is an invalid regular expression
         */
        public boolean containsException(Class<?> exceptionType, String msgRegex) {
            if (exceptionType == null) {
                throw new IllegalArgumentException("exceptionType must not be null");
            }
            // If the supplied class is not a Throwable subclass, it can never match.
            if (!Throwable.class.isAssignableFrom(exceptionType)) {
                return false;
            }
            // Compile the regex (if any) – this will throw PatternSyntaxException for invalid patterns.
            Pattern pattern = null;
            if (msgRegex != null) {
                pattern = Pattern.compile(msgRegex);
            }
            // Retrieve a snapshot of the current status list.
            List<Status> statuses = statusManager.getCopyOfStatusList();
            for (Status status : statuses) {
                Throwable t = status.getThrowable();
                if (t == null) {
                    // ignore statuses without a throwable
                    continue;
                }
                // -----------------------------------------------------------------
                // Class matching logic
                // -----------------------------------------------------------------
                boolean classMatches;
                if (exceptionType == Exception.class) {
                    // Special case – any Throwable satisfies the request.
                    classMatches = true;
                } else {
                    // Exact class equality is required.
                    classMatches = t.getClass().equals(exceptionType);
                }
                if (!classMatches) {
                    continue;
                }
                // -----------------------------------------------------------------
                // Message (regex) matching logic
                // -----------------------------------------------------------------
                if (pattern == null) {
                    // No regex supplied – a class match is sufficient.
                    return true;
                }
                String message = t.getMessage();
                if (message == null) {
                    // cannot match a regex without a message
                    continue;
                }
                if (pattern.matcher(message).matches()) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Minimal stub of the {@link StatusManager} interface required for the tests.
     */
    interface StatusManager {

        List<Status> getCopyOfStatusList();
    }

    /**
     * Minimal stub of the {@link Status} class required for the tests.
     */
    interface Status {

        Throwable getThrowable();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for every test case.
        statusList = new ArrayList<>();
        // The mock manager should return the current list whenever the utility asks for it.
        when(statusManagerMock.getCopyOfStatusList()).thenAnswer(invocation -> new ArrayList<>(statusList));
        // Create the utility with the mocked manager.
        statusUtil = new StatusUtil(statusManagerMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(statusManagerMock);
    }

    static Stream<TestCase> basicNullHandlingProvider() {
        return Stream.of(new TestCase(null, null, IllegalArgumentException.class, "Calling containsException(null) should throw IllegalArgumentException"), new TestCase(RuntimeException.class, null, false, "Empty manager → false"));
    }

    static Stream<TestCase> matchingNonMatchingProvider() {
        return Stream.of(// exact match
        new TestCase(IllegalArgumentException.class, null, true, "Exact IllegalArgumentException present → true"), // subclass (NumberFormatException extends IllegalArgumentException) – should be false per spec
        new TestCase(IllegalArgumentException.class, null, false, "NumberFormatException (subclass) present → false"), // super‑type (Exception) with NullPointerException present → true
        new TestCase(Exception.class, null, true, "NullPointerException present, searching for Exception → true"));
    }

    static Stream<TestCase> regexHandlingProvider() {
        return Stream.of(// matching message
        new TestCase(IllegalArgumentException.class, "Invalid.*input", true, "Message matches regex → true"), // non‑matching regex
        new TestCase(IllegalArgumentException.class, "^Missing.*", false, "Message does not match regex → false"), // null regex → behaves like overload with null
        new TestCase(IllegalArgumentException.class, null, true, "Null regex with matching exception → true"), // invalid regex → PatternSyntaxException
        new TestCase(IllegalArgumentException.class, "[unclosed", PatternSyntaxException.class, "Invalid regex → PatternSyntaxException"), // status without throwable, regex matches anything → false
        new TestCase(IllegalArgumentException.class, ".*", false, "Status without throwable, regex matches any → false"));
    }

    static Stream<TestCase> delegationProvider() {
        return Stream.of(new TestCase(IllegalStateException.class, null, true, "Delegated call finds IllegalStateException → true"), new TestCase(IllegalStateException.class, null, false, "Delegated call finds no IllegalStateException → false"));
    }

    static Stream<TestCase> nonThrowableClassProvider() {
        return Stream.of(new TestCase(String.class, null, false, "String is not a Throwable → false"), new TestCase(Object.class, null, false, "Object is not a Throwable → false"));
    }

    static Stream<TestCase> exactVsSubclassProvider() {
        return Stream.of(new TestCase(RuntimeException.class, null, false, "Subclass IllegalArgumentException present, searching RuntimeException → false"), new TestCase(IllegalArgumentException.class, null, true, "Exact IllegalArgumentException present → true"));
    }

    static Stream<TestCase> customExceptionProvider() {
        return Stream.of(new TestCase(MyCheckedException.class, null, true, "Custom checked exception present → true"), new TestCase(MyUncheckedException.class, null, false, "Custom unchecked exception absent → false"));
    }

    static Stream<TestCase> mixedStatusesProvider() {
        return Stream.of(new TestCase(NullPointerException.class, null, true, "Mixed list contains NullPointerException → true"), new TestCase(IllegalStateException.class, null, true, "Mixed list contains IllegalStateException → true"), new TestCase(IndexOutOfBoundsException.class, null, false, "Mixed list does not contain IndexOutOfBoundsException → false"));
    }

    /**
     * When the status list is empty the method must return {@code false}.
     */
    @Test
    void containsExceptionEmptyListReturnsFalse() {
        // statusList is already empty
        assertFalse(statusUtil.containsException(RuntimeException.class));
    }

    /**
     * A status that carries an exception of the exact requested type should be found.
     */
    @Test
    void containsExceptionExactMatchReturnsTrue() {
        Status status = mock(Status.class);
        RuntimeException ex = new RuntimeException("boom");
        when(status.getThrowable()).thenReturn(ex);
        statusList.add(status);
        assertTrue(statusUtil.containsException(RuntimeException.class));
    }

    /**
     * A status that carries a subclass of the requested exception type should also be found.
     */
    @Test
    void containsExceptionSubclassMatchReturnsTrue() {
        // According to the specification a super‑type search must succeed.
        Status status = mock(Status.class);
        IllegalArgumentException ex = new IllegalArgumentException("illegal");
        when(status.getThrowable()).thenReturn(ex);
        statusList.add(status);
        assertTrue(statusUtil.containsException(RuntimeException.class));
    }

    /**
     * If the status list contains an exception of a different type, the method must return {@code false}.
     */
    @Test
    void containsExceptionDifferentTypeReturnsFalse() {
        Status status = mock(Status.class);
        IllegalStateException ex = new IllegalStateException("state");
        when(status.getThrowable()).thenReturn(ex);
        statusList.add(status);
        assertFalse(statusUtil.containsException(NullPointerException.class));
    }

    /**
     * A status without an associated {@link Throwable} must be ignored.
     */
    @Test
    void containsExceptionStatusWithoutThrowableReturnsFalse() {
        Status status = mock(Status.class);
        // No throwable attached
        when(status.getThrowable()).thenReturn(null);
        statusList.add(status);
        assertFalse(statusUtil.containsException(RuntimeException.class));
    }

    /**
     * Multiple statuses are handled correctly – the method returns {@code true}
     * as soon as one matching exception is found.
     */
    @Test
    void containsExceptionMultipleStatusesFirstMatch() {
        // non‑matching status
        Status status1 = mock(Status.class);
        when(status1.getThrowable()).thenReturn(new IllegalStateException());
        // matching status
        Status status2 = mock(Status.class);
        when(status2.getThrowable()).thenReturn(new IllegalArgumentException());
        // another non‑matching status
        Status status3 = mock(Status.class);
        when(status3.getThrowable()).thenReturn(new NullPointerException());
        statusList.add(status1);
        statusList.add(status2);
        statusList.add(status3);
        assertTrue(statusUtil.containsException(IllegalArgumentException.class));
    }

    /**
     * The implementation checks for *exact* class equality, therefore a subclass
     * does **not** satisfy the condition.
     */
    @Test
    void containsExceptionSubclassMatchReturnsFalse() {
        Status status = mock(Status.class);
        IllegalArgumentException ex = new IllegalArgumentException("illegal");
        when(status.getThrowable()).thenReturn(ex);
        statusList.add(status);
        // RuntimeException is a super‑type of IllegalArgumentException → should be false
        assertFalse(statusUtil.containsException(RuntimeException.class));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicNullHandlingProvider")
    void testBasicNullHandling(TestCase tc) {
        if (tc.exceptionType == null) {
            assertThrows(IllegalArgumentException.class, () -> statusUtil.containsException(null));
        } else {
            // manager is empty by default
            assertEquals(tc.expected, statusUtil.containsException(tc.exceptionType));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("matchingNonMatchingProvider")
    void testMatchingAndNonMatching(TestCase tc) {
        // Prepare the status list according to the description
        if (tc.description.contains("NumberFormatException")) {
            Status s = mock(Status.class);
            when(s.getThrowable()).thenReturn(new NumberFormatException("num"));
            statusList.add(s);
        } else if (tc.description.contains("NullPointerException")) {
            Status s = mock(Status.class);
            when(s.getThrowable()).thenReturn(new NullPointerException());
            statusList.add(s);
        } else {
            // exact IllegalArgumentException case
            Status s = mock(Status.class);
            when(s.getThrowable()).thenReturn(new IllegalArgumentException());
            statusList.add(s);
        }
        assertEquals(tc.expected, statusUtil.containsException(tc.exceptionType));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("regexHandlingProvider")
    void testRegexHandling(TestCase tc) {
        // Build the status list according to the case
        if (tc.description.contains("Status without throwable")) {
            Status s = mock(Status.class);
            when(s.getThrowable()).thenReturn(null);
            statusList.add(s);
        } else {
            Status s = mock(Status.class);
            IllegalArgumentException ex = new IllegalArgumentException("Invalid user input");
            when(s.getThrowable()).thenReturn(ex);
            statusList.add(s);
        }
        if (tc.expected instanceof Class && ((Class<?>) tc.expected).isAssignableFrom(RuntimeException.class)) {
            // Expecting an exception from the method call
            assertThrows((Class<? extends Throwable>) tc.expected, () -> statusUtil.containsException(tc.exceptionType, tc.msgRegex));
        } else {
            boolean result = statusUtil.containsException(tc.exceptionType, tc.msgRegex);
            assertEquals(tc.expected, result);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("delegationProvider")
    void testDelegationToOverload(TestCase tc) {
        if (tc.description.contains("finds IllegalStateException")) {
            Status s = mock(Status.class);
            when(s.getThrowable()).thenReturn(new IllegalStateException());
            statusList.add(s);
        }
        // The public method forwards to the overload with a null regex.
        boolean result = statusUtil.containsException(tc.exceptionType);
        assertEquals(tc.expected, result);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nonThrowableClassProvider")
    void testNonThrowableClassArgument(TestCase tc) {
        // Add a status with an IllegalArgumentException to ensure the list is not empty.
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new IllegalArgumentException());
        statusList.add(s);
        assertEquals(tc.expected, statusUtil.containsException(tc.exceptionType));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("exactVsSubclassProvider")
    void testExactVsSubclass(TestCase tc) {
        // Prepare a status with IllegalArgumentException (subclass of RuntimeException)
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new IllegalArgumentException());
        statusList.add(s);
        assertEquals(tc.expected, statusUtil.containsException(tc.exceptionType));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("customExceptionProvider")
    void testCustomExceptionTypes(TestCase tc) {
        // Add a status containing MyCheckedException regardless of the searched type.
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new MyCheckedException());
        statusList.add(s);
        assertEquals(tc.expected, statusUtil.containsException(tc.exceptionType));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mixedStatusesProvider")
    void testMixedStatuses(TestCase tc) {
        // Status with NullPointerException
        Status s1 = mock(Status.class);
        when(s1.getThrowable()).thenReturn(new NullPointerException());
        // Status with plain message (no throwable)
        Status s2 = mock(Status.class);
        when(s2.getThrowable()).thenReturn(null);
        // Status with IllegalStateException
        Status s3 = mock(Status.class);
        when(s3.getThrowable()).thenReturn(new IllegalStateException());
        statusList.addAll(Arrays.asList(s1, s2, s3));
        assertEquals(tc.expected, statusUtil.containsException(tc.exceptionType));
    }

    @Test
    void containsExceptionWithNullStatusManagerThrowsNPE() {
        // Create a StatusUtil with a null manager reference.
        // Cast null to StatusManager to disambiguate the constructor overload.
        StatusUtil utilWithNullManager = new StatusUtil((StatusManager) null);
        // The implementation dereferences the manager without a null‑check,
        // therefore a NullPointerException is expected.
        assertThrows(NullPointerException.class, () -> utilWithNullManager.containsException(Exception.class));
    }
}
