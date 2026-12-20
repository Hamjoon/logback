package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_setNext_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private TestConverter subject;

    /**
     * A second converter used as the “next” element in the chain.
     */
    private TestConverter nextConverter;

    /**
     * A simple concrete implementation of {@link Converter} used in the tests.
     */
    private static class TestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            // trivial implementation – not relevant for setNext tests
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh subject and a candidate for the next link before every test.
        subject = new TestConverter();
        nextConverter = new TestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test reuse.
        subject = null;
        nextConverter = null;
    }

    /**
     * Supplies the arguments for {@link #setNext_throwsWhenAlreadySet(Object)}.
     *
     * @return a stream containing a non‑null converter and a null reference
     */
    private static Stream<Object> alreadySetArguments() {
        return // another non‑null converter
        Stream.// another non‑null converter
        of(// explicit null
        new TestConverter(), null);
    }

    @Test
    @DisplayName("setNext should assign the next converter when none is set")
    void setNext_assignsWhenNull() {
        // GIVEN: a fresh Converter instance (subject) with no next set (default state)
        // WHEN: we set a next converter
        subject.setNext(nextConverter);
        // THEN: getNext should return the same instance that was passed
        assertSame(nextConverter, subject.getNext(), "The next converter should be stored and retrievable via getNext()");
    }

    @Test
    @DisplayName("setNext should throw IllegalStateException if next is already set")
    void setNext_throwsWhenAlreadySet() {
        // GIVEN: a Converter that already has a next converter linked
        subject.setNext(nextConverter);
        // WHEN / THEN: attempting to set another next (null or another instance) must fail
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> subject.setNext(null), "Calling setNext when a next converter is already present should throw IllegalStateException");
        assertEquals("Next converter has been already set", thrown.getMessage(), "Exception message should match the contract defined in Converter#setNext");
    }
}