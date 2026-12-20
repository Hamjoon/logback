package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converter_setNext_Test {

    private DummyConverter head;

    private DummyConverter tail;

    /**
     * Simple concrete implementation of {@link Converter} for testing purposes.
     */
    private static class DummyConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to avoid state leakage.
        head = new DummyConverter();
        tail = new DummyConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard references – helps GC in long test suites.
        head = null;
        tail = null;
    }

    @Test
    @DisplayName("setNext should link two converters when next is not already set")
    void setNext_linksConvertersSuccessfully() {
        // given
        // head and tail are freshly created in @BeforeEach
        // when
        head.setNext(tail);
        // then
        assertSame(tail, head.getNext(), "The next converter should be the one that was set via setNext");
    }

    @Test
    @DisplayName("setNext should throw IllegalStateException when called twice")
    void setNext_throwsWhenAlreadySet() {
        // given
        head.setNext(tail);
        DummyConverter another = new DummyConverter();
        // when / then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> head.setNext(another), "Calling setNext a second time must fail with IllegalStateException");
        assertEquals("Next converter has been already set", exception.getMessage(), "Exception message should match the contract");
    }

    @Test
    @DisplayName("setNext should accept null and store it as the next converter")
    void setNext_allowsNullArgument() {
        // given: a fresh head converter (next == null)
        // when: we explicitly pass null
        head.setNext(null);
        // then: getNext() must return null and no exception is thrown
        assertNull(head.getNext(), "When null is supplied to setNext, getNext() should return null");
    }
}