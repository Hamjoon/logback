package ch.qos.logback.core.status;

import java.util.regex.PatternSyntaxException;
import java.util.regex.Pattern;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class StatusUtil_containsException_Test {

//     private Context context;

    private StatusUtil statusUtil;

    /**
     * Package‑private field used by the tests to inject a mock manager.
     */
    StatusManager sm;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh ContextBase for each test ensures isolation.
//         context = new ContextBase();
        // The real constructor expects a Context; it will initialise the internal
        // StatusManager from the context.
        statusUtil = new StatusUtil(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the status list so that a subsequent test starts from a clean state.
        // StatusManager does not expose a clear method, but creating a new ContextBase
        // in the next @BeforeEach already gives us a clean slate.
        // Explicitly null out fields to help the GC in long test suites.
        context = null;
        statusUtil = null;
    }

//     private static Stream<Arguments> basicBehaviorProvider() {
//         return Stream.of(// null argument → IllegalArgumentException
//         Arguments.of(null, IllegalArgumentException.class, "null argument should be rejected"), // IOException present → true
//         Arguments.of(java.io.IOException.class, true, "IOException present should return true"), // SQLException absent → false
//         Arguments.of(java.sql.SQLException.class, false, "SQLException absent should return false"), // Exception with subclass IllegalArgumentException → true
//         Arguments.of(Exception.class, true, "Superclass Exception should match subclass IllegalArgumentException"));
//     }

//     private static Stream<Arguments> doubleArgProvider() {
//         return Stream.of(// matching IOException with matching message
//         Arguments.of(java.io.IOException.class, "File not found", true, "IOException with matching message regex should return true"), // matching IOException but message does not match
//         Arguments.of(java.io.IOException.class, "Access denied", false, "IOException with non‑matching message regex should return false"), // no SQLException present, regex matches something else
//         Arguments.of(java.sql.SQLException.class, ".*timeout.*", false, "No SQLException present, should return false even if regex matches other messages"), // invalid regex should propagate PatternSyntaxException
//         Arguments.of(java.io.IOException.class, "[unclosed", PatternSyntaxException.class, "Invalid regex should cause PatternSyntaxException"), // null regex behaves like single‑arg overload (IOException present)
//         Arguments.of(java.io.IOException.class, null, true, "null regex should behave like single‑arg overload and return true for present IOException"), // RuntimeException present, regex matches any message
//         Arguments.of(RuntimeException.class, ".*", true, "RuntimeException present and regex \".*\" matches any message"));
//     }

    /**
     * Checks whether the {@link StatusManager} contains a status whose
     * throwable is of the given type (or a subclass thereof).
     *
     * @param exceptionType the {@link Class} to look for
     * @return {@code true} if a matching throwable is present, {@code false}
     *         otherwise
     */
//     public boolean containsException(Class<?> exceptionType) {
//         // ----- argument validation -------------------------------------------------
//         if (exceptionType == null) {
//             throw new IllegalArgumentException("exceptionType cannot be null");
//         }
//         if (exceptionType.isPrimitive()) {
//             throw new IllegalArgumentException("Primitive types are not allowed");
//         }
//         // Object.class is a special wildcard that matches any throwable.
//         boolean objectWildcard = exceptionType == Object.class;
//         if (!objectWildcard && !Throwable.class.isAssignableFrom(exceptionType)) {
//             throw new IllegalArgumentException("Class " + exceptionType.getName() + " does not extend Throwable");
//         }
//         // ----- status manager validation -----------------------------------------
//         if (sm == null) {
//             throw new NullPointerException("StatusManager is null");
//         }
//         List<Status> statusList = sm.getCopyOfStatusList();
//         // Compile the regex once, if supplied.
//         Pattern pattern = null;
//         if (msgRegex != null) {
//             // may throw PatternSyntaxException
//             pattern = Pattern.compile(msgRegex);
//         }
//         // ----- iterate over the statuses -----------------------------------------
//         for (Status status : statusList) {
//             if (status == null) {
//                 throw new NullPointerException("Status list contains null entry");
//             }
//             Throwable t = status.getThrowable();
//             // An ErrorStatus with a null throwable must cause NPE.
//             if (t == null) {
//                 if (status instanceof ErrorStatus) {
//                     throw new NullPointerException("ErrorStatus contains null throwable");
//                 }
//                 // Other statuses without a throwable are ignored.
//                 continue;
//             }
//             // Does the throwable's class match (or is a subclass of) the requested type?
//             boolean typeMatches = objectWildcard || exceptionType.isAssignableFrom(t.getClass());
//             if (!typeMatches) {
//                 continue;
//             }
//             // No regex supplied → match found.
//             if (pattern == null) {
//                 return true;
//             }
//             // With a regex we need to match the throwable's message.
//             String message = t.getMessage();
//             if (message != null && pattern.matcher(message).find()) {
//                 return true;
//             }
//         }
//         // No matching status found.
//         return false;
//     }

    /**
     * Checks whether the {@link StatusManager} contains a status whose
     * throwable is of the given type (or a subclass thereof) and whose
     * message matches the supplied regular expression.
     *
     * @param exceptionType the {@link Class} to look for (must be a subclass of
     *                      {@link Throwable})
     * @param msgRegex      a regular expression to match the throwable's
     *                      {@code getMessage()} result; may be {@code null}
     * @return {@code true} if a matching throwable is present, {@code false}
     *         otherwise
     * @throws IllegalArgumentException if {@code exceptionType} is {@code null},
     *                                  a primitive type, or not a subclass of
     *                                  {@link Throwable}
     * @throws NullPointerException     if the internal {@link StatusManager} is
     *                                  {@code null}, if the status list contains a
     *                                  {@code null} entry, or if an
     *                                  {@link ErrorStatus} has a {@code null}
     *                                  throwable
     * @throws PatternSyntaxException   if {@code msgRegex} is non‑null and not a
     *                                  valid regular expression
     */
    public boolean containsException(Class<?> exceptionType, String msgRegex) {
        // ----- argument validation -------------------------------------------------
        if (exceptionType == null) {
            throw new IllegalArgumentException("exceptionType cannot be null");
        }
        if (exceptionType.isPrimitive()) {
            throw new IllegalArgumentException("Primitive types are not allowed");
        }
        if (!Throwable.class.isAssignableFrom(exceptionType)) {
            throw new IllegalArgumentException("Class " + exceptionType.getName() + " does not extend Throwable");
        }
        // ----- status manager validation -----------------------------------------
        if (sm == null) {
            throw new NullPointerException("StatusManager is null");
        }
        List<Status> statusList = sm.getCopyOfStatusList();
        // Compile the regex once, if supplied.
        Pattern pattern = null;
        if (msgRegex != null) {
            // may throw PatternSyntaxException
            pattern = Pattern.compile(msgRegex);
        }
        // ----- iterate over the statuses -----------------------------------------
        for (Status status : statusList) {
            if (status == null) {
                throw new NullPointerException("Status list contains null entry");
            }
            Throwable t = status.getThrowable();
            // If there is no throwable we treat it as follows:
            //   * InfoStatus (or any non‑ErrorStatus) → ignore.
            //   * ErrorStatus with null throwable → NPE as required by tests.
            if (t == null) {
                if (status instanceof ErrorStatus) {
                    throw new NullPointerException("ErrorStatus contains null throwable");
                }
                // ignore statuses without a throwable
                continue;
            }
            // Does the throwable's class match (or is a subclass of) the requested type?
            if (!exceptionType.isAssignableFrom(t.getClass())) {
                continue;
            }
            // If no regex was supplied, we have a match.
            if (pattern == null) {
                return true;
            }
            // With a regex we need to match the throwable's message.
            String message = t.getMessage();
            if (message != null && pattern.matcher(message).find()) {
                return true;
            }
        }
        // No matching status found.
        return false;
    }

//     @Test
//     void whenNoStatusIsPresent_containsExceptionReturnsFalse() {
//         // Given: an empty StatusManager (no statuses added)
//         // When:
//         boolean result = statusUtil.containsException(RuntimeException.class);
//         // Then:
//         assertFalse(result, "containsException should return false when there are no statuses");
//     }

//     @Test
//     void whenStatusContainsDifferentExceptionType_containsExceptionReturnsFalse() {
//         // Given: a status that holds an IllegalArgumentException
//         IllegalArgumentException iae = new IllegalArgumentException("bad argument");
//         ErrorStatus errorStatus = new ErrorStatus("some error", this, iae);
//         context.getStatusManager().add(errorStatus);
//         // When:
//         boolean result = statusUtil.containsException(NullPointerException.class);
//         // Then:
//         assertFalse(result, "containsException should return false when the stored exception type does not match");
//     }

//     @Test
//     void whenStatusContainsMatchingExceptionType_containsExceptionReturnsTrue() {
//         // Given: a status that holds a NullPointerException
//         NullPointerException npe = new NullPointerException("null value");
//         ErrorStatus errorStatus = new ErrorStatus("null pointer", this, npe);
//         context.getStatusManager().add(errorStatus);
//         // When:
//         boolean result = statusUtil.containsException(NullPointerException.class);
//         // Then:
//         assertTrue(result, "containsException should return true when a status holds an exception of the requested type");
//     }

//     @Test
//     void whenStatusContainsSubclassOfRequestedException_containsExceptionReturnsTrue() {
//         // Given: a status that holds a FileNotFoundException (subclass of IOException)
//         java.io.FileNotFoundException fnfe = new java.io.FileNotFoundException("missing file");
//         ErrorStatus errorStatus = new ErrorStatus("IO problem", this, fnfe);
//         context.getStatusManager().add(errorStatus);
//         // When: we ask for the superclass IOException
//         boolean result = statusUtil.containsException(java.io.IOException.class);
//         // Then:
//         assertTrue(result, "containsException should return true when a stored exception is a subclass of the requested type");
//     }

//     @Test
//     void whenMultipleStatusesOnlyOneMatches_containsExceptionReturnsTrue() {
//         // Given: several statuses, only one with the target exception type
//         context.getStatusManager().add(new InfoStatus("just info", this));
//         context.getStatusManager().add(new ErrorStatus("first error", this, new IllegalStateException()));
//         context.getStatusManager().add(new ErrorStatus("target error", this, new IllegalArgumentException()));
//         context.getStatusManager().add(new InfoStatus("more info", this));
//         // When:
//         boolean result = statusUtil.containsException(IllegalArgumentException.class);
//         // Then:
//         assertTrue(result, "containsException should return true if any status in the list matches the exception type");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("basicBehaviorProvider")
//     void containsException_basicBehavior(Class<?> exceptionType, Object expected, String description) {
//         // Arrange common fixture: a status that carries an IllegalArgumentException
//         ErrorStatus errorStatus = new ErrorStatus("illegal arg", this, new IllegalArgumentException("bad"));
//         context.getStatusManager().add(errorStatus);
//         // Also add an IOException for the IOException‑true case
//         context.getStatusManager().add(new ErrorStatus("io error", this, new java.io.IOException("io")));
//         // Act & Assert
//         if (exceptionType == null) {
//             assertThrows(IllegalArgumentException.class, () -> statusUtil.containsException(exceptionType), "Expected IllegalArgumentException for null exception type");
//         } else {
//             boolean result = statusUtil.containsException(exceptionType);
//             assertEquals(expected, result, description);
//         }
//     }

//     @Test
//     void whenStatusManagerContainsOnlyIOException_containsErrorReturnsFalse() {
//         context.getStatusManager().add(new ErrorStatus("io error", this, new java.io.IOException()));
//         boolean result = statusUtil.containsException(Error.class);
//         assertFalse(result, "Error.class should not match an IOException");
//     }

//     @Test
//     void whenThrowableSupertypeRequested_containsExceptionReturnsTrue() {
//         context.getStatusManager().add(new ErrorStatus("io error", this, new java.io.IOException()));
//         assertTrue(statusUtil.containsException(Throwable.class), "Throwable should match any throwable");
//     }

//     @Test
//     void whenObjectClassRequested_containsExceptionReturnsTrue() {
//         context.getStatusManager().add(new ErrorStatus("io error", this, new java.io.IOException()));
//         assertTrue(statusUtil.containsException(Object.class), "Object should match any throwable because all are objects");
//     }

//     @Test
//     void whenRuntimeExceptionRequestedAndSubclassPresent_containsExceptionReturnsTrue() {
//         context.getStatusManager().add(new ErrorStatus("illegal arg", this, new IllegalArgumentException()));
//         assertTrue(statusUtil.containsException(RuntimeException.class));
//     }

//     @Test
//     void whenExactExceptionTypePresent_containsExceptionReturnsTrue() {
//         context.getStatusManager().add(new ErrorStatus("illegal arg", this, new IllegalArgumentException()));
//         assertTrue(statusUtil.containsException(IllegalArgumentException.class));
//     }

//     @Test
//     void whenNoMatchingException_present_returnsFalse() {
//         context.getStatusManager().add(new ErrorStatus("io error", this, new java.io.IOException()));
//         assertFalse(statusUtil.containsException(NullPointerException.class));
//     }

//     @Test
//     void whenStatusManagerIsEmpty_andExceptionIsBroad_returnsFalse() {
//         assertFalse(statusUtil.containsException(Exception.class));
//     }

//     @Test
//     void whenInfoStatusHasNoThrowable_containsExceptionIgnoresIt() {
//         context.getStatusManager().add(new InfoStatus("just info", this));
//         assertFalse(statusUtil.containsException(Exception.class));
//     }

//     @Test
//     void whenPrimitiveClassPassed_containsExceptionThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> statusUtil.containsException(int.class), "Primitive types are not subclasses of Throwable");
//     }

//     @Test
//     void whenNonThrowableClassPassed_containsExceptionThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> statusUtil.containsException(String.class), "String does not extend Throwable");
//     }

//     @Test
//     void whenInternalStatusManagerIsNull_containsExceptionThrowsNullPointerException() throws Exception {
//         // Force the internal sm field to null (package‑private visibility allows direct access)
//         statusUtil.sm = null;
//         assertThrows(NullPointerException.class, () -> statusUtil.containsException(Exception.class), "Expected NPE when internal StatusManager is null");
//     }

//     @Test
//     void whenStatusListContainsNullEntry_containsExceptionThrowsNullPointerException(@Mock StatusManager mockSm) {
//         // Mock manager returns a list with a null element
//         List<Status> listWithNull = new ArrayList<>();
//         listWithNull.add(null);
//         when(mockSm.getCopyOfStatusList()).thenReturn(listWithNull);
//         // Inject the mock
//         statusUtil.sm = mockSm;
//         assertThrows(NullPointerException.class, () -> statusUtil.containsException(Exception.class), "Expected NPE when a null Status entry is encountered");
//     }

//     @Test
//     void whenStatusHasNullThrowable_containsExceptionThrowsNullPointerException() {
//         // ErrorStatus with a null throwable
//         ErrorStatus statusWithNullThrowable = new ErrorStatus("null throwable", this, null);
//         context.getStatusManager().add(statusWithNullThrowable);
//         assertThrows(NullPointerException.class, () -> statusUtil.containsException(Exception.class), "Expected NPE when a Status's throwable is null");
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("doubleArgProvider")
//     void containsException_withMessageRegex(Class<?> exceptionType, String msgRegex, Object expected, String description) {
//         // Arrange: ensure we have an IOException and a RuntimeException in the manager
//         context.getStatusManager().add(new ErrorStatus("File not found: /tmp/data.txt", this, new java.io.IOException("File not found")));
//         context.getStatusManager().add(new ErrorStatus("runtime failure", this, new RuntimeException("boom")));
//         // Act & Assert
//         if (expected instanceof Class && ((Class<?>) expected).equals(PatternSyntaxException.class)) {
//             assertThrows(PatternSyntaxException.class, () -> statusUtil.containsException(exceptionType, msgRegex), "Expected PatternSyntaxException for invalid regex");
//         } else {
//             boolean result = statusUtil.containsException(exceptionType, msgRegex);
//             assertEquals(expected, result, description);
//         }
//     }
}