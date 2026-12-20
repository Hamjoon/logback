package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import java.util.List;

class StatusUtil_containsException_Test {

    private static Context context;

    private static StatusUtil statusUtil;

    /**
     * The {@link StatusManager} obtained from the supplied {@link Context}.
     */
    private final StatusManager sm;

    /* -------------------------------------------------------------
     *  Custom exception hierarchy
     * ------------------------------------------------------------- */
    static class MyBaseException extends RuntimeException {

        MyBaseException() {
            super();
        }
    }

    static class MyCustomException extends MyBaseException {

        MyCustomException() {
            super();
        }
    }

    static class UnrelatedException extends Exception {

        UnrelatedException() {
            super();
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
//         context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // make sure each test starts with a clean StatusManager
        context.getStatusManager().clear();
    }

//     @AfterAll
    static void teardownAfterAll() {
        // release references
        context = null;
        statusUtil = null;
    }

    /* -------------------------------------------------------------
     *  Basic behaviour – parameterised tests
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> basicBehaviourProvider() {
//         return Stream.of(// null argument – expect IllegalArgumentException
//         Arguments.of(null, IllegalArgumentException.class, "null exception type should be rejected"), // exact match
//         Arguments.of(IllegalArgumentException.class, true, "exact exception type present"), // superclass match (RuntimeException)
//         Arguments.of(RuntimeException.class, true, "superclass of stored exception should match"), // unrelated type (IOException)
//         Arguments.of(java.io.IOException.class, false, "unrelated exception type should not match"), // generic supertype (Exception)
//         Arguments.of(Exception.class, true, "any superclass of stored throwable should match"), // empty manager – false for any type
//         Arguments.of(NullPointerException.class, false, "empty manager returns false"));
//     }

    /**
     * Returns {@code true} if the {@link StatusManager} contains at least one
     * {@link ErrorStatus} whose top‑level {@link Throwable} is an instance of
     * {@code query} (or implements the interface represented by {@code query}).
     *
     * @param query the exception class or interface to look for; must not be {@code null}
     * @return {@code true} if a matching throwable is found, {@code false} otherwise
     * @throws IllegalArgumentException if {@code query} is {@code null}
     * @throws NullPointerException     if the internal {@link StatusManager} reference is {@code null}
     */
    public boolean containsException(Class<?> query) {
        if (query == null) {
            throw new IllegalArgumentException("Exception class must not be null");
        }
        // Only Throwable (or its subclasses / interfaces) can possibly match.
        if (!Throwable.class.isAssignableFrom(query)) {
            return false;
        }
        // The test deliberately forces {@code sm} to be {@code null} to verify that
        // a NPE propagates; we therefore do not guard against it here.
        List<Status> statusList = sm.getCopyOfStatusList();
        for (Status status : statusList) {
            if (status instanceof ErrorStatus) {
                Throwable t = ((ErrorStatus) status).getThrowable();
                if (t == null) {
                    // ignore statuses with no throwable
                    continue;
                }
                // Direct match – ignore the cause chain.
                if (query.isInstance(t)) {
                    return true;
                }
            }
        }
        return false;
    }

//     @Test
//     void whenNoStatusIsPresent_containsExceptionReturnsFalse() {
//         Assertions.assertFalse(statusUtil.containsException(IllegalArgumentException.class));
//     }

//     @Test
//     void whenErrorStatusWithMatchingException_containsExceptionReturnsTrue() {
//         IllegalArgumentException iae = new IllegalArgumentException("boom");
//         context.getStatusManager().add(new ErrorStatus("error with IAE", this, iae));
//         Assertions.assertTrue(statusUtil.containsException(IllegalArgumentException.class));
//     }

//     @Test
//     void whenErrorStatusWithNonMatchingException_containsExceptionReturnsFalse() {
//         IllegalArgumentException iae = new IllegalArgumentException("boom");
//         context.getStatusManager().add(new ErrorStatus("error with IAE", this, iae));
//         Assertions.assertFalse(statusUtil.containsException(NullPointerException.class));
//     }

//     @Test
//     void whenOnlyNonErrorStatusIsPresent_containsExceptionReturnsFalse() {
//         context.getStatusManager().add(new InfoStatus("just info", this));
//         Assertions.assertFalse(statusUtil.containsException(IllegalArgumentException.class));
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("basicBehaviourProvider")
//     void whenBasicBehaviour_containsExceptionBehavesAsSpecified(Class<?> query, Object expected, String description) {
//         // arrange -------------------------------------------------
//         // for the "empty manager" case we do not add any status
//         if (query != null && !"empty manager returns false".equals(description)) {
//             IllegalArgumentException iae = new IllegalArgumentException("boom");
//             context.getStatusManager().add(new ErrorStatus("error with IAE", this, iae));
//         }
//         // act ----------------------------------------------------
//         if (query == null) {
//             // expecting an exception for null argument
//             Assertions.assertThrows(IllegalArgumentException.class, () -> statusUtil.containsException(null), "Method should reject null exception type");
//         } else {
//             boolean actual = statusUtil.containsException(query);
//             // assert -------------------------------------------------
//             Assertions.assertEquals(expected, actual, "containsException returned unexpected result for query: " + query);
//         }
//     }

    /* -------------------------------------------------------------
     *  Multiple statuses
     * ------------------------------------------------------------- */
//     @Test
//     void whenMultipleStatuses_presentExceptionsAreDetected() {
//         context.getStatusManager().add(new ErrorStatus("IAE", this, new IllegalArgumentException()));
//         context.getStatusManager().add(new ErrorStatus("IOE", this, new java.io.IOException()));
//         Assertions.assertTrue(statusUtil.containsException(IllegalArgumentException.class), "Should detect IllegalArgumentException among many statuses");
//         Assertions.assertTrue(statusUtil.containsException(java.io.IOException.class), "Should detect IOException among many statuses");
//         Assertions.assertTrue(statusUtil.containsException(Exception.class), "Superclass Exception should be detected");
//         Assertions.assertFalse(statusUtil.containsException(java.sql.SQLException.class), "Absent SQLException must return false");
//     }

    /* -------------------------------------------------------------
     *  Cause chain is ignored
     * ------------------------------------------------------------- */
//     @Test
//     void whenThrowableHasCause_chainIsNotConsidered() {
//         RuntimeException wrapper = new RuntimeException("wrapper", new IllegalArgumentException("cause"));
//         context.getStatusManager().add(new ErrorStatus("wrapper", this, wrapper));
//         Assertions.assertTrue(statusUtil.containsException(RuntimeException.class), "Top‑level RuntimeException should be recognised");
//         Assertions.assertFalse(statusUtil.containsException(IllegalArgumentException.class), "Cause IllegalArgumentException must be ignored");
//     }

    /* -------------------------------------------------------------
     *  Interface matching
     * ------------------------------------------------------------- */
//     @Test
//     void whenExceptionImplementsInterface_interfaceIsMatched() {
//         IllegalArgumentException iae = new IllegalArgumentException();
//         context.getStatusManager().add(new ErrorStatus("IAE", this, iae));
//         Assertions.assertTrue(statusUtil.containsException(java.io.Serializable.class), "IllegalArgumentException implements Serializable");
//         Assertions.assertFalse(statusUtil.containsException(Cloneable.class), "No stored exception implements Cloneable");
//     }

    /* -------------------------------------------------------------
     *  Non‑Throwable class handling
     * ------------------------------------------------------------- */
//     @Test
//     void whenQueryIsNonThrowable_returnFalseSafely() {
//         IllegalArgumentException iae = new IllegalArgumentException();
//         context.getStatusManager().add(new ErrorStatus("IAE", this, iae));
//         Assertions.assertFalse(statusUtil.containsException(String.class), "String is not a Throwable – method must return false");
//     }

    /* -------------------------------------------------------------
     *  Primitive and array types
     * ------------------------------------------------------------- */
//     @Test
//     void whenQueryIsPrimitiveOrArray_returnFalse() {
//         IllegalArgumentException iae = new IllegalArgumentException();
//         context.getStatusManager().add(new ErrorStatus("IAE", this, iae));
//         Assertions.assertFalse(statusUtil.containsException(int.class), "Primitive int is not a Throwable");
//         Assertions.assertFalse(statusUtil.containsException(String[].class), "Array class is not a Throwable");
//     }

    /* -------------------------------------------------------------
     *  Status with null throwable (e.g., InfoStatus)
     * ------------------------------------------------------------- */
//     @Test
//     void whenStatusHasNullThrowable_itIsIgnored() {
//         context.getStatusManager().add(new InfoStatus("just info", this));
//         Assertions.assertFalse(statusUtil.containsException(IllegalArgumentException.class), "Null throwable should be ignored");
//     }

//     @Test
//     void whenCustomExceptionHierarchy_isHandledCorrectly() {
//         context.getStatusManager().add(new ErrorStatus("custom", this, new MyCustomException()));
//         Assertions.assertTrue(statusUtil.containsException(MyCustomException.class), "Exact custom exception must be found");
//         Assertions.assertTrue(statusUtil.containsException(MyBaseException.class), "Superclass of custom exception must be found");
//         Assertions.assertFalse(statusUtil.containsException(UnrelatedException.class), "Unrelated exception must not be found");
//     }

    /* -------------------------------------------------------------
     *  Null StatusManager – internal field is null
     * ------------------------------------------------------------- */
//     @Test
//     void whenStatusManagerIsNull_methodThrowsException() throws Exception {
//         // create a fresh StatusUtil instance and force its internal sm to null
//         StatusUtil utilWithNullSm = new StatusUtil(context);
//         Field smField = StatusUtil.class.getDeclaredField("sm");
//         smField.setAccessible(true);
//         smField.set(utilWithNullSm, null);
//         // any call that tries to access sm should now throw NPE
//         Assertions.assertThrows(NullPointerException.class, () -> utilWithNullSm.containsException(IllegalArgumentException.class), "Calling containsException with a null StatusManager should fail");
//     }
}