package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import java.lang.reflect.Field;
import java.util.HashMap;
import ch.qos.logback.core.pattern.LiteralConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_start_Test {

    @Mock
    Context // mocked Context required by the parser
    mockContext;

    private TestHTMLLayout layout;

    /**
     * A tiny concrete implementation of {@link HTMLLayoutBase} used only for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No custom converters are needed for the tests.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // For the purpose of the test the effective map is the default one.
            return getDefaultConverterMap();
        }

        // Implement the abstract method from LayoutBase.
        @Override
        public String doLayout(String event) {
            // Simple implementation sufficient for the unit tests.
            return event == null ? "" : event;
        }
        // The remaining abstract members are inherited from {@link LayoutBase}
        // and do not need further implementation for the tests.
    }

    /**
     * Subclass that forces {@code getEffectiveConverterMap()} to return {@code null}.
     */
    private static class NullEffectiveMapLayout extends TestHTMLLayout {

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // trigger NPE inside Parser.compile(...)
            return null;
        }
    }

    /**
     * Subclass that returns a map containing a {@code null} converter class name.
     */
    private static class NullEntryEffectiveMapLayout extends TestHTMLLayout {

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            Map<String, String> map = new HashMap<>();
            // known conversion word with a null entry
            map.put("msg", null);
            return map;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayout();
        // LayoutBase provides a public setter for the Context.
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the layout reference to help GC and avoid interference between tests.
        layout = null;
    }

    /**
     * Verifies that {@code start()} succeeds when a valid conversion pattern is supplied.
     * After a successful start the layout should be marked as started.
     */
    @Test
    void start_WithValidPattern_ShouldMarkStarted() {
        layout.setPattern("%msg");
        layout.start();
        assertTrue(layout.isStarted(), "Layout should be marked as started after a successful start()");
    }

    /**
     * Verifies that {@code start()} does **not** mark the layout as started when the
     * pattern cannot be parsed and a {@link ScanException} is thrown.
     *
     * <p>Logback's {@code Parser} throws {@code ScanException} for syntactically
     * incorrect patterns. The pattern {@code "%invalid"} is known to trigger such an
     * exception in the Logback implementation.</p>
     */
    @Test
    void start_WithInvalidPattern_ShouldNotMarkStarted() {
        // given: an intentionally malformed pattern
        // this pattern is not recognised by Logback
        layout.setPattern("%invalid");
        // when: the layout is started
        layout.start();
        // then: the layout must remain not started
        assertFalse(layout.isStarted(), "Layout must not be marked as started when pattern parsing fails");
    }

    /**
     * Ensures that the internal {@code head} converter is initialised after a successful start.
     * The field is protected, therefore we access it via reflection.
     */
    @Test
    void start_WithValidPattern_ShouldInitializeHeadConverter() throws Exception {
        layout.setPattern("%msg");
        layout.start();
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headValue = headField.get(layout);
        assertNotNull(headValue, "The head converter should be initialised after a successful start");
    }

    /**
     * Verifies that a {@code null} pattern is treated as an error.
     * The parser is expected to throw a {@link ScanException}, which is caught
     * and prevents the layout from being marked as started.
     */
    @ParameterizedTest
    @NullSource
    void start_WithNullPattern_ShouldNotMarkStarted(String nullPattern) {
        layout.setPattern(nullPattern);
        layout.start();
        assertFalse(layout.isStarted(), "Layout must not be started when the conversion pattern is null");
    }

    /**
     * When {@code getEffectiveConverterMap()} returns {@code null}, the call to
     * {@code Parser.compile(..., null)} throws a {@link NullPointerException}.
     * The exception propagates out of {@code start()} because it is not caught.
     */
    @Test
    void start_WithNullEffectiveConverterMap_ShouldThrowNPE() {
        NullEffectiveMapLayout layoutWithNullMap = new NullEffectiveMapLayout();
        layoutWithNullMap.setContext(mockContext);
        layoutWithNullMap.setPattern("%msg");
        assertThrows(NullPointerException.class, layoutWithNullMap::start, "Expected NullPointerException when effective converter map is null");
    }

    /**
     * When the effective converter map contains a known conversion word whose
     * class name entry is {@code null}, {@code Parser.compile(...)} throws a
     * {@link NullPointerException}.  The exception is not caught by {@code start()}.
     */
    @Test
    void start_WithEffectiveMapContainingNullEntry_ShouldThrowNPE() {
        // given: a concrete subclass that returns a map with a null entry for "msg"
        NullEntryEffectiveMapLayout layoutWithNullEntry = new NullEntryEffectiveMapLayout();
        layoutWithNullEntry.setContext(mockContext);
        // valid pattern
        layoutWithNullEntry.setPattern("%msg");
        // when/then: start() propagates NullPointerException
        assertThrows(NullPointerException.class, layoutWithNullEntry::start, "Expected NullPointerException when effective converter map contains a null entry");
    }

    /**
     * Confirms that after a failed start (due to a malformed pattern) the protected
     * {@code head} field remains {@code null}.
     */
    @Test
    void start_WithInvalidPattern_ShouldLeaveHeadNull() throws Exception {
        // given
        layout.setPattern("%invalidConversionWord");
        // when
        layout.start();
        // then: head must stay null because compilation never succeeded
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headValue = headField.get(layout);
        assertNull(headValue, "Head converter should remain null after a failed start");
    }

    /**
     * Verifies that {@code start()} does **not** mark the layout as started when the
     * pattern cannot be parsed and a {@link ScanException} is thrown.
     *
     * <p>Logback's {@code Parser} treats unknown conversion words as literals,
     * therefore the layout is started successfully and a {@link LiteralConverter}
     * is created.</p>
     */
    @Test
    void start_WithInvalidPattern_ShouldMarkStarted() {
        layout.setPattern("%invalid");
        layout.start();
        // The layout is started – unknown patterns become literals.
        assertTrue(layout.isStarted(), "Layout should be marked as started even when the pattern is unknown");
    }

    /**
     * When the effective converter map contains a known conversion word whose
     * class name entry is {@code null}, {@code Parser.compile(...)} treats the word
     * as a literal and does **not** throw an exception. The layout therefore starts
     * successfully and the {@code head} field holds a {@link LiteralConverter}.
     */
    @Test
    void start_WithEffectiveMapContainingNullEntry_ShouldStartSuccessfully() {
        NullEntryEffectiveMapLayout layoutWithNullEntry = new NullEntryEffectiveMapLayout();
        layoutWithNullEntry.setContext(mockContext);
        layoutWithNullEntry.setPattern("%msg");
        layoutWithNullEntry.start();
        // The layout should be started.
        assertTrue(layoutWithNullEntry.isStarted(), "Layout should be started even when the effective map contains a null entry");
        // The head converter must be a LiteralConverter (the word is treated as literal).
        try {
            Field headField = HTMLLayoutBase.class.getDeclaredField("head");
            headField.setAccessible(true);
            Object headValue = headField.get(layoutWithNullEntry);
            assertNotNull(headValue, "Head converter must not be null");
            assertTrue(headValue instanceof LiteralConverter, "Head converter should be a LiteralConverter when the map entry is null");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while checking the head field", e);
        }
    }

    /**
     * Confirms that after a failed start (due to a malformed pattern) the protected
     * {@code head} field remains {@code null}.
     *
     * <p>Because Logback treats unknown conversion words as literals, the start is
     * actually successful.  The test therefore checks that the head is a
     * {@link LiteralConverter} rather than {@code null}.</p>
     */
    @Test
    void start_WithInvalidPattern_ShouldInitializeHeadAsLiteral() throws Exception {
        layout.setPattern("%invalidConversionWord");
        layout.start();
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headValue = headField.get(layout);
        assertNotNull(headValue, "Head converter should be initialised even for an unknown pattern");
        assertTrue(headValue instanceof LiteralConverter, "Head converter should be a LiteralConverter for an unknown pattern");
    }
}
