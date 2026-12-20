package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getSaxEventInterpretationContext_Test {

    @Mock
    Context // mock of the Logback context
    mockContext;

    @Mock
    RuleStore // mock of the rule store
    mockRuleStore;

    // a real, empty element path
    private ElementPath elementPath;

    // an empty list of events
    private List<SaxEvent> saxEvents;

    // system under test
    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // empty path
        elementPath = new ElementPath();
        // no events
        saxEvents = new ArrayList<>();
        // Build the interpreter – this also creates the SaxEventInterpretationContext.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, saxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
    }

    @Test
    @DisplayName("getSaxEventInterpretationContext() returns a non‑null context")
    void returnsNonNullContext() {
        SaxEventInterpretationContext ctx = interpreter.getSaxEventInterpretationContext();
        assertNotNull(ctx, "The interpretation context should never be null");
    }

    @Test
    @DisplayName("Multiple calls return the same SaxEventInterpretationContext instance")
    void returnsSameInstanceOnRepeatedCalls() {
        SaxEventInterpretationContext first = interpreter.getSaxEventInterpretationContext();
        SaxEventInterpretationContext second = interpreter.getSaxEventInterpretationContext();
        assertSame(first, second, "Subsequent calls must return the identical instance");
    }

    @Test
    @DisplayName("Getter returns null when the internal field is forced to null via reflection")
    void returnsNullWhenFieldCorruptedToNull() throws Exception {
        Field field = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        field.setAccessible(true);
        field.set(interpreter, null);
        SaxEventInterpretationContext result = interpreter.getSaxEventInterpretationContext();
        assertNull(result, "When the internal field is null, the getter should return null");
    }

    @Test
    @DisplayName("Getter returns a different instance after the field is replaced via reflection")
    void returnsReplacedInstanceViaReflection() throws Exception {
        // create a second (real) context using the required constructor
        SaxEventInterpretationContext newContext = new SaxEventInterpretationContext(mockContext, interpreter);
        Field field = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        field.setAccessible(true);
        field.set(interpreter, newContext);
        SaxEventInterpretationContext result = interpreter.getSaxEventInterpretationContext();
        assertSame(newContext, result, "After reflection replacement the getter must return the newly injected instance");
    }

    @Test
    @DisplayName("Changes made to the returned context are visible on subsequent retrievals")
    void mutabilityCheck() {
        SaxEventInterpretationContext ctx = interpreter.getSaxEventInterpretationContext();
        try {
            Field stackField = SaxEventInterpretationContext.class.getDeclaredField("objectStack");
            stackField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Object> stack = (List<Object>) stackField.get(ctx);
            assertNotNull(stack, "objectStack should be initialised");
            stack.add("test-element");
            SaxEventInterpretationContext again = interpreter.getSaxEventInterpretationContext();
            @SuppressWarnings("unchecked")
            List<Object> stackAgain = (List<Object>) stackField.get(again);
            assertEquals(1, stackAgain.size());
            assertEquals("test-element", stackAgain.get(0));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on SaxEventInterpretationContext failed: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Calling the getter does not invoke any other methods on interpreter or context")
    void noSideEffectsOnGetter() {
        // spy on interpreter first
        SaxEventInterpreter spyInterpreter = Mockito.spy(new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, saxEvents));
        // then spy on a context that references the spied interpreter
        SaxEventInterpretationContext spyContext = Mockito.spy(new SaxEventInterpretationContext(mockContext, spyInterpreter));
        // inject the spy context into the spy interpreter
        try {
            Field field = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
            field.setAccessible(true);
            field.set(spyInterpreter, spyContext);
        } catch (Exception e) {
            fail("Failed to inject spy context: " + e.getMessage());
        }
        SaxEventInterpretationContext returned = spyInterpreter.getSaxEventInterpretationContext();
        assertSame(spyContext, returned);
        Mockito.verifyNoMoreInteractions(spyInterpreter);
        Mockito.verifyNoMoreInteractions(spyContext);
    }

    @Test
    @DisplayName("Concurrent calls all return the identical SaxEventInterpretationContext instance")
    void concurrentAccessReturnsSameInstance() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<SaxEventInterpretationContext> results = ConcurrentHashMap.newKeySet();
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    SaxEventInterpretationContext ctx = interpreter.getSaxEventInterpretationContext();
                    results.add(ctx);
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        assertTrue(errors.isEmpty(), "Exceptions occurred during concurrent execution: " + errors);
        assertEquals(1, results.size(), "All concurrent calls should return the same SaxEventInterpretationContext instance");
    }
}