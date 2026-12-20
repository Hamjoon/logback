package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_setDocumentLocator_Test {

    private static Context staticContext;

    private SaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a shared Context instance for all tests.
        staticContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh recorder for each test to avoid state leakage.
        recorder = new SaxEventRecorder(staticContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but clarifies intent.
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up static resources.
        staticContext = null;
    }

    private static Stream<Arguments> provideLocatorSequences() {
        Locator a = mock(Locator.class);
        Locator b = mock(Locator.class);
        Locator c = mock(Locator.class);
        // Sequence cases mirroring the JSON groups.
        return Stream.of(// single non‑null
        Arguments.of(List.of(a), a), // single null
        Arguments.of(List.of((Locator) null), null), // overwrite non‑null -> non‑null
        Arguments.of(List.of(a, b), b), // overwrite with same instance
        Arguments.of(List.of(c, c), c), // non‑null then null
        Arguments.of(List.of(a, null), null), // null then non‑null
        Arguments.of(List.of(null, b), b));
    }

    @Test
    void setDocumentLocator_assignsLocator() {
        // given
        Locator locator = mock(Locator.class);
        // when
        recorder.setDocumentLocator(locator);
        // then
        assertSame(locator, recorder.getLocator(), "The locator set via setDocumentLocator should be returned by getLocator");
    }

    @Test
    void setDocumentLocator_overwritesPreviousLocator() {
        // given
        Locator first = mock(Locator.class);
        Locator second = mock(Locator.class);
        recorder.setDocumentLocator(first);
        assertSame(first, recorder.getLocator());
        // when
        recorder.setDocumentLocator(second);
        // then
        assertSame(second, recorder.getLocator(), "A subsequent call to setDocumentLocator should replace the previous locator");
    }

    @Test
    void setDocumentLocator_nullClearsLocator() {
        // given
        Locator locator = mock(Locator.class);
        recorder.setDocumentLocator(locator);
        assertNotNull(recorder.getLocator());
        // when
        recorder.setDocumentLocator(null);
        // then
        assertNull(recorder.getLocator(), "Passing null to setDocumentLocator should result in a null locator");
    }

    /**
     * Verify that calling setDocumentLocator does not tamper with unrelated
     * internal state such as the {@code saxEventList}.
     */
    @Test
    void setDocumentLocator_preservesOtherState() {
        // given
        Locator locator = mock(Locator.class);
        List<SaxEvent> before = recorder.getSaxEventList();
        // when
        recorder.setDocumentLocator(locator);
        // then
        assertSame(locator, recorder.getLocator(), "Locator should be stored correctly");
        // The list object itself should stay the same and stay empty.
        assertSame(before, recorder.getSaxEventList(), "The saxEventList reference must not be replaced");
        assertTrue(recorder.getSaxEventList().isEmpty(), "The saxEventList should remain empty after setting a locator");
    }

    /**
     * Calling setDocumentLocator twice with the *same* instance must leave the
     * internal reference unchanged (idempotent behaviour).
     */
    @Test
    void setDocumentLocator_idempotentSameInstance() {
        // given
        Locator locator = mock(Locator.class);
        recorder.setDocumentLocator(locator);
        assertSame(locator, recorder.getLocator());
        // when
        // same instance again
        recorder.setDocumentLocator(locator);
        // then
        assertSame(locator, recorder.getLocator(), "Repeated setting with the identical instance must keep the same reference");
    }

    /**
     * Ensure that a null locator clears a previously stored non‑null locator.
     */
    @Test
    void setDocumentLocator_nullAfterNonNull() {
        // given
        Locator nonNull = mock(Locator.class);
        recorder.setDocumentLocator(nonNull);
        assertSame(nonNull, recorder.getLocator());
        // when
        recorder.setDocumentLocator(null);
        // then
        assertNull(recorder.getLocator(), "After setting null, the stored locator must be cleared");
    }

    /**
     * Ensure that a non‑null locator can be stored after a previous null call.
     */
    @Test
    void setDocumentLocator_nonNullAfterNull() {
        // given
        recorder.setDocumentLocator(null);
        assertNull(recorder.getLocator());
        Locator later = mock(Locator.class);
        // when
        recorder.setDocumentLocator(later);
        // then
        assertSame(later, recorder.getLocator(), "A non‑null locator set after a null should be stored correctly");
    }

    @ParameterizedTest(name = "{index}: setDocumentLocator({0}) => expectedLocator={1}")
    @MethodSource("provideLocatorSequences")
    void setDocumentLocator_sequenceTest(List<Locator> sequence, Locator expectedFinalLocator) {
        // Apply each locator in the provided sequence.
        for (Locator loc : sequence) {
            recorder.setDocumentLocator(loc);
        }
        // Verify the final state matches expectation.
        assertSame(expectedFinalLocator, recorder.getLocator(), "Final locator after sequence does not match expected");
    }
}