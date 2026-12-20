package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ElseAction_buildCurrentModel_Test {

    // Mocks for the constructor of SaxEventInterpretationContext
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // Mock for the Attributes passed to the method under test
    @Mock
    Attributes mockAttributes;

    // Instance under test
    ElseAction elseAction;

    // Shared interpretation context used in each test
    SaxEventInterpretationContext interpretationContext;

    // represents an "empty" Attributes object
    @Mock
    Attributes mockAttributesEmpty;

    // used for Unicode/whitespace name test
    @Mock
    Attributes mockAttributesSpecial;

    // first distinct Attributes mock
    @Mock
    Attributes mockAttributes1;

    // second distinct Attributes mock
    @Mock
    Attributes mockAttributes2;

    /**
     * An {@link Attributes} implementation that throws on any method call.
     */
    private static class ThrowingAttributes implements Attributes {

        private final RuntimeException ex = new RuntimeException("Attributes method should not be called");

        @Override
        public int getLength() {
            throw ex;
        }

        @Override
        public String getURI(int index) {
            throw ex;
        }

        @Override
        public String getLocalName(int index) {
            throw ex;
        }

        @Override
        public String getQName(int index) {
            throw ex;
        }

        @Override
        public String getType(int index) {
            throw ex;
        }

        @Override
        public String getValue(int index) {
            throw ex;
        }

        @Override
        public int getIndex(String uri, String localName) {
            throw ex;
        }

        @Override
        public int getIndex(String qName) {
            throw ex;
        }

        @Override
        public String getType(String uri, String localName) {
            throw ex;
        }

        @Override
        public String getType(String qName) {
            throw ex;
        }

        @Override
        public String getValue(String uri, String localName) {
            throw ex;
        }

        @Override
        public String getValue(String qName) {
            throw ex;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action under test
        elseAction = new ElseAction();
        // Build a fresh interpretation context for each test
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(mockContext, mockInterpreter, mockAttributes, mockAttributesEmpty, mockAttributesSpecial, mockAttributes1, mockAttributes2);
    }

    /**
     * Provides a stream of argument triples for the “typical” and “null” cases.
     */
    private static Stream<Arguments> typicalAndNullArguments() {
        return Stream.of(// typical non‑null arguments
        Arguments.of("else", mock(Attributes.class), false), // all arguments null – the method should still succeed
        Arguments.of(null, null, false));
    }

    @Test
    void buildCurrentModel_returnsElseModelInstance() {
        // GIVEN
        // name is irrelevant for the current implementation
        String elementName = "else";
        // WHEN
        Model result = elseAction.buildCurrentModel(interpretationContext, elementName, mockAttributes);
        // THEN
        assertNotNull(result, "The returned model should not be null");
        assertTrue(result instanceof ElseModel, "The returned model should be an instance of ElseModel");
    }

    @Test
    void buildCurrentModel_doesNotInteractWithInterpretationContextOrAttributes() {
        // GIVEN
        String elementName = "else";
        // WHEN
        elseAction.buildCurrentModel(interpretationContext, elementName, mockAttributes);
        // THEN
        // Verify that the method does not call any methods on the supplied context or attributes.
        // This is a behavioural contract of the current implementation.
        verifyNoInteractions(mockContext, mockInterpreter, mockAttributes);
    }

    @ParameterizedTest(name = "buildCurrentModel with name=''{0}'' and attributes={1}")
    @MethodSource("typicalAndNullArguments")
    void buildCurrentModel_returnsNonNullElseModel_forVariousInputs(String name, Attributes attrs, boolean expectException) {
        // The method is not expected to throw under any circumstance.
        assertDoesNotThrow(() -> {
            Model result = elseAction.buildCurrentModel(interpretationContext, name, attrs);
            assertNotNull(result, "Result must be non‑null");
            assertTrue(result instanceof ElseModel, "Result must be an ElseModel");
        });
    }

    @Test
    void buildCurrentModel_returnsDistinctInstances_forDifferentParameters() {
        // First call with a set of parameters
        Model first = elseAction.buildCurrentModel(interpretationContext, "else1", mockAttributes1);
        // Second call with a different set of parameters
        Model second = elseAction.buildCurrentModel(interpretationContext, "else2", mockAttributes2);
        assertNotSame(first, second, "Each invocation should create a new ElseModel instance");
    }

    @Test
    void buildCurrentModel_returnsDistinctInstances_forIdenticalParameters() {
        // Two successive calls with exactly the same arguments
        Model first = elseAction.buildCurrentModel(interpretationContext, "elseRepeated", mockAttributes);
        Model second = elseAction.buildCurrentModel(interpretationContext, "elseRepeated", mockAttributes);
        assertNotSame(first, second, "Even identical arguments must yield distinct ElseModel objects");
    }

    @Test
    void buildCurrentModel_handlesEmptyElementName_andEmptyAttributes() {
        // GIVEN
        String emptyName = "";
        // mockAttributesEmpty is a plain mock – it does nothing
        Model result = elseAction.buildCurrentModel(interpretationContext, emptyName, mockAttributesEmpty);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof ElseModel);
        verifyNoInteractions(mockAttributesEmpty);
    }

    @Test
    void buildCurrentModel_ignoresUnicodeAndWhitespaceInName() {
        // GIVEN a name containing whitespace and Unicode symbols
        String unicodeName = "else-☃-test";
        Model result = elseAction.buildCurrentModel(interpretationContext, unicodeName, mockAttributesSpecial);
        assertNotNull(result);
        assertTrue(result instanceof ElseModel);
        // The method must not touch the attributes object
        verifyNoInteractions(mockAttributesSpecial);
    }

    @Test
    void buildCurrentModel_ignoresAttributesThatThrowOnAccess() {
        // GIVEN an Attributes implementation that throws on any method call
        Attributes throwingAttributes = new ThrowingAttributes();
        // WHEN / THEN – the method must not propagate the exception
        assertDoesNotThrow(() -> {
            Model result = elseAction.buildCurrentModel(interpretationContext, "else", throwingAttributes);
            assertNotNull(result);
            assertTrue(result instanceof ElseModel);
        });
    }

    @Test
    void buildCurrentModel_doesNotInteractWithSpyInterpretationContext() {
        // Create a real context and then spy it
        SaxEventInterpretationContext realContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        SaxEventInterpretationContext spyContext = spy(realContext);
        // WHEN
        elseAction.buildCurrentModel(spyContext, "else", mockAttributes);
        // THEN – verify that no method on the spy was invoked
        verifyNoInteractions(spyContext);
    }

    @Test
    void buildCurrentModel_isThreadSafe_andProducesDistinctInstancesPerThread() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Model>> futures = new ArrayList<>();
        // Submit tasks that wait on the latch so they start roughly at the same time
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                // synchronize start
                startLatch.await();
                return elseAction.buildCurrentModel(interpretationContext, "else", mockAttributes);
            }));
        }
        // Release all threads
        startLatch.countDown();
        // Collect results
        List<Model> results = new ArrayList<>();
        for (Future<Model> f : futures) {
            Model m = f.get(5, TimeUnit.SECONDS);
            assertNotNull(m, "Each thread must receive a non‑null model");
            results.add(m);
        }
        // Ensure every returned instance is distinct
        for (int i = 0; i < results.size(); i++) {
            for (int j = i + 1; j < results.size(); j++) {
                assertNotSame(results.get(i), results.get(j), "Models from different threads must not be the same instance");
            }
        }
        executor.shutdownNow();
    }
}