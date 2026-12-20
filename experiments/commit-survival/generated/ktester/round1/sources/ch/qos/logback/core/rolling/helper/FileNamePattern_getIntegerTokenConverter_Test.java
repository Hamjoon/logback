package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_getIntegerTokenConverter_Test {

    private Context context;

    /**
     * Minimal concrete {@link Converter} implementation that can be linked
     * via {@code setNext()}.
     */
    private static class DummyConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }
        // No need to override getNext() / setNext() – they are final in the
        // base class and already provide the required chaining behaviour.
    }

    /**
     * Subclass of {@link IntegerTokenConverter} used to verify that
     * {@code instanceof IntegerTokenConverter} also matches subclasses.
     */
    private static class MyIntegerTokenConverter extends IntegerTokenConverter {
        // No extra behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test to avoid cross‑test interference.
        context = new ContextBase();
    }

    /**
     * Verify that {@code getIntegerTokenConverter()} returns a non‑null
     * {@link IntegerTokenConverter} when the pattern contains the %i token.
     */
    @Test
    void shouldReturnIntegerTokenConverterWhenPatternContainsIntegerToken() {
        FileNamePattern fnp = new FileNamePattern("foo-%i.log", context);
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull(itc, "IntegerTokenConverter should be present for pattern containing %i");
        assertTrue(itc instanceof IntegerTokenConverter, "Returned object must be an instance of IntegerTokenConverter");
    }

    /**
     * Verify that {@code getIntegerTokenConverter()} returns {@code null}
     * when the pattern does not contain any integer token.
     */
    @Test
    void shouldReturnNullWhenPatternDoesNotContainIntegerToken() {
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}.log", context);
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNull(itc, "IntegerTokenConverter should be null when pattern lacks %i");
    }

    /**
     * When the pattern contains more than one integer token, the method should
     * still return the first {@link IntegerTokenConverter} found in the chain.
     */
    @Test
    void shouldReturnFirstIntegerTokenConverterWhenMultipleIntegerTokensPresent() {
        FileNamePattern fnp = new FileNamePattern("%i-%i-%i.log", context);
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull(itc, "IntegerTokenConverter should be found when multiple %i tokens exist");
        // The returned converter should be the first one in the chain; we can
        // indirectly verify this by checking the conversion result.
        String result = fnp.convertInt(7);
        assertEquals("7-7-7.log", result, "All %i tokens are replaced using the same IntegerTokenConverter instance");
    }

    @Test
    @DisplayName("headTokenConverter is null → should return null")
    void headTokenConverterNull_returnsNull() {
        FileNamePattern fnp = new FileNamePattern("", context);
        // Directly set the package‑private field to null.
        fnp.headTokenConverter = null;
        assertNull(fnp.getIntegerTokenConverter(), "When headTokenConverter is null the method must return null");
    }

    @Test
    @DisplayName("headTokenConverter itself is an IntegerTokenConverter")
    void headIsIntegerTokenConverter_returnsHead() {
        FileNamePattern fnp = new FileNamePattern("", context);
        IntegerTokenConverter itc = new IntegerTokenConverter();
        fnp.headTokenConverter = itc;
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        assertNotNull(result, "Result must not be null");
        assertSame(itc, result, "The head IntegerTokenConverter should be returned");
    }

    @Test
    @DisplayName("second token is an IntegerTokenConverter")
    void secondTokenIsIntegerTokenConverter_returnsSecond() {
        FileNamePattern fnp = new FileNamePattern("", context);
        DummyConverter first = new DummyConverter();
        IntegerTokenConverter second = new IntegerTokenConverter();
        first.setNext(second);
        fnp.headTokenConverter = first;
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        assertNotNull(result, "Result must not be null");
        assertSame(second, result, "The second IntegerTokenConverter should be returned");
    }

    @Test
    @DisplayName("chain without any IntegerTokenConverter → returns null")
    void chainWithoutIntegerTokenConverter_returnsNull() {
        FileNamePattern fnp = new FileNamePattern("", context);
        DummyConverter first = new DummyConverter();
        DummyConverter second = new DummyConverter();
        DummyConverter third = new DummyConverter();
        first.setNext(second);
        second.setNext(third);
        fnp.headTokenConverter = first;
        assertNull(fnp.getIntegerTokenConverter(), "When no IntegerTokenConverter exists the method must return null");
    }

    @Test
    @DisplayName("head and next are both IntegerTokenConverters → returns head")
    void multipleIntegerTokens_returnsFirst() {
        FileNamePattern fnp = new FileNamePattern("", context);
        IntegerTokenConverter head = new IntegerTokenConverter();
        IntegerTokenConverter next = new IntegerTokenConverter();
        head.setNext(next);
        fnp.headTokenConverter = head;
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        assertSame(head, result, "The first IntegerTokenConverter in the chain must be returned");
    }

    @Test
    @DisplayName("third token is IntegerTokenConverter in a three‑element chain")
    void thirdTokenIsIntegerTokenConverter_returnsThird() {
        FileNamePattern fnp = new FileNamePattern("", context);
        LiteralConverter first = new LiteralConverter("first");
        LiteralConverter second = new LiteralConverter("second");
        IntegerTokenConverter third = new IntegerTokenConverter();
        first.setNext(second);
        second.setNext(third);
        fnp.headTokenConverter = first;
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        assertSame(third, result, "The IntegerTokenConverter at position three must be returned");
    }

    @Test
    @DisplayName("subclass of IntegerTokenConverter is recognised")
    void subclassOfIntegerTokenConverter_isReturned() {
        FileNamePattern fnp = new FileNamePattern("", context);
        MyIntegerTokenConverter custom = new MyIntegerTokenConverter();
        fnp.headTokenConverter = custom;
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        assertNotNull(result, "Result must not be null");
        assertSame(custom, result, "The subclass instance should be returned");
    }

    @Test
    @DisplayName("single non‑integer token (LiteralConverter) → returns null")
    void singleNonIntegerToken_returnsNull() {
        FileNamePattern fnp = new FileNamePattern("", context);
        LiteralConverter literal = new LiteralConverter("only");
        fnp.headTokenConverter = literal;
        assertNull(fnp.getIntegerTokenConverter(), "A chain consisting of only a non‑integer token must yield null");
    }

    @Test
    @DisplayName("self‑referencing IntegerTokenConverter does not cause infinite loop")
    void selfReferencingIntegerTokenConverter_returnsHead() {
        FileNamePattern fnp = new FileNamePattern("", context);
        IntegerTokenConverter itc = new IntegerTokenConverter();
        // create a self‑loop
        itc.setNext(itc);
        fnp.headTokenConverter = itc;
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        assertSame(itc, result, "The method should return the head token before following the loop");
    }

    @Test
    @DisplayName("getNext throws RuntimeException → exception propagates")
    void getNextThrowsRuntimeException_propagates() {
        // Mock a Converter that throws when getNext() is invoked.
        Converter<Object> throwingConverter = mock(Converter.class);
        when(throwingConverter.getNext()).thenThrow(new RuntimeException("next failed"));
        // head is a non‑integer converter, so the method will call getNext().
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.headTokenConverter = throwingConverter;
        RuntimeException ex = assertThrows(RuntimeException.class, fnp::getIntegerTokenConverter, "The RuntimeException from getNext() must be propagated");
        assertEquals("next failed", ex.getMessage());
    }

    @Test
    @DisplayName("mid‑chain getNext throws RuntimeException → exception propagates")
    void midChainGetNextThrows_propagates() {
        // First token: a harmless dummy.
        DummyConverter first = new DummyConverter();
        // Second token: mock that throws on getNext().
        Converter<Object> second = mock(Converter.class);
        when(second.getNext()).thenThrow(new RuntimeException("mid chain failure"));
        // Third token: an IntegerTokenConverter (won't be reached).
        IntegerTokenConverter third = new IntegerTokenConverter();
        // Wire the chain: first -> second -> third
        first.setNext(second);
        // We don't need to set second's next because the exception is thrown
        // before it would be consulted.
        // (If we wanted to, we could stub second.getNext() after the exception,
        // but it is unnecessary for this test.)
        FileNamePattern fnp = new FileNamePattern("", context);
        fnp.headTokenConverter = first;
        RuntimeException ex = assertThrows(RuntimeException.class, fnp::getIntegerTokenConverter, "Exception from the middle of the chain must be propagated");
        assertEquals("mid chain failure", ex.getMessage());
    }
}
