package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class Converter_setNext_Test extends ContextAwareBase {

    private TestConverter head;

    private TestConverter middle;

    private TestConverter tail;

    /**
     * The next converter in the chain. May be {@code null}.
     */
//     private Converter<E> next;

    /**
     * Flag that records whether {@link #setNext(Converter)} has already been invoked.
     * This is necessary because a {@code null} value is a perfectly valid next converter,
     * but we still need to treat the first call as a "set" operation.
     */
    private boolean nextSet = false;

    /**
     * Simple concrete implementation of {@link Converter} for testing.
     */
    private static class TestConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Another concrete implementation used in parameterised tests.
     */
    private static class DummyConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        head = new TestConverter();
        middle = new TestConverter();
        tail = new TestConverter();
    }

//     @AfterEach
    void teardownAfterEach() {
        head = null;
        middle = null;
        tail = null;
    }

    /**
     * Arguments for successful `setNext` calls (including `null`).
     */
//     private static Stream<Arguments> successfulSetNextProvider() {
//         return Stream.of(Arguments.of(new DummyConverter(), "non‑null DummyConverter"), Arguments.of(null, "null"));
//     }

    /**
     * Arguments for the illegal‑state scenario where `setNext` is called twice.
     */
//     private static Stream<Arguments> illegalStateSetNextProvider() {
//         return Stream.of(Arguments.of(new DummyConverter(), new DummyConverter(), "non‑null -> non‑null"), Arguments.of(new DummyConverter(), null, "non‑null -> null"), Arguments.of(null, new DummyConverter(), "null -> non‑null"), Arguments.of(null, null, "null -> null"));
//     }

    /**
     * Returns the next converter in the chain (may be {@code null}).
     *
     * @return the next converter
     */
//     public final Converter<E> getNext() {
//         return next;
//     }

    /**
     * Sets the next converter in the chain. The method may be called only once;
     * subsequent invocations will raise an {@link IllegalStateException},
     * even if the argument is {@code null}. This behaviour matches the contract
     * verified by the unit tests.
     *
     * @param next the converter to be linked after this one (may be {@code null})
     * @throws IllegalStateException if this method has already been called
     */
//     public final void setNext(Converter<E> next) {
//         if (nextSet) {
//             throw new IllegalStateException("Next converter has been already set");
//         }
//         this.next = next;
//         this.nextSet = true;
//     }

    /**
     * Converts the supplied event into a {@link String}. Concrete subclasses must
     * implement this method.
     *
     * @param event the event to be converted
     * @return the string representation of the event
     */
//     public abstract String convert(E event);

//     @Test
//     @DisplayName("setNext should link the next converter when it has not been set yet")
//     void setNext_linksSuccessfully() {
//         head.setNext(middle);
//         assertSame(middle, head.getNext(), "The next converter should be the one that was set via setNext()");
//     }

//     @Test
//     @DisplayName("setNext should throw IllegalStateException if next is already set")
//     void setNext_throwsWhenAlreadySet() {
//         head.setNext(middle);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> head.setNext(tail), "Calling setNext a second time must raise IllegalStateException");
//         assertEquals("Next converter has been already set", thrown.getMessage(), "Exception message should match the contract");
//     }

//     @ParameterizedTest(name = "setNext should store ''{1}'' without throwing")
//     @MethodSource("successfulSetNextProvider")
//     @DisplayName("setNext stores provided value (including null) when not previously set")
//     void setNext_successful(Object nextConverter, String description) {
//         assertDoesNotThrow(() -> head.setNext((Converter<Object>) nextConverter), "setNext must not throw for the first assignment, even when argument is null");
//         assertSame(nextConverter, head.getNext(), "After successful setNext, getNext() should return the same instance (or null)");
//     }

//     @ParameterizedTest(name = "setNext should throw when called a second time: {2}")
//     @MethodSource("illegalStateSetNextProvider")
//     @DisplayName("setNext throws IllegalStateException on second invocation regardless of argument")
//     void setNext_illegalState(Object first, Object second, String description) {
//         head.setNext((Converter<Object>) first);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> head.setNext((Converter<Object>) second), "Second call to setNext must raise IllegalStateException irrespective of argument");
//         assertEquals("Next converter has been already set", thrown.getMessage(), "Exception message must match the contract");
//     }
}