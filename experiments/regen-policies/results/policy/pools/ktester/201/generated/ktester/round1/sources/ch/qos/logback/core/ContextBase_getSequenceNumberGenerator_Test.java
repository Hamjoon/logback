package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
// added
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class ContextBase_getSequenceNumberGenerator_Test {

    private ContextBase context;

    @Mock
    private SequenceNumberGenerator mockGenerator;

    /**
     * Simple stub implementation of {@link SequenceNumberGenerator} used in tests.
     *
     * <p>The real interface only defines {@code nextSequenceNumber()}, which we
     * implement trivially because the tests only need an instance, not its behavior.</p>
     *
     * <p>It extends {@link ContextAwareBase} so that all methods required by the
     * {@link ch.qos.logback.core.spi.ContextAware} super‑interface are provided,
     * satisfying the compiler.</p>
     */
    private static class DummySequenceNumberGenerator extends ContextAwareBase implements SequenceNumberGenerator {

        private long counter = 0L;

        @Override
        public long nextSequenceNumber() {
            return ++counter;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required when using @Mock without a runner)
        MockitoAnnotations.openMocks(this);
        // Fresh ContextBase instance for each test to guarantee isolation.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference to help GC; not strictly necessary but keeps the pattern.
        context = null;
    }

    /**
     * Supplies the three scenarios described in the JSON test case definition.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideGetSequenceNumberGeneratorCases() {
        // Dummy implementation used for the “non‑null” case.
        SequenceNumberGenerator dummyGenerator = new DummySequenceNumberGenerator();
        return Stream.of(// 1. Default state – no generator set, expect null.
        Arguments.of(// description
        "Default state: no SequenceNumberGenerator has been set", // do not call setSequenceNumberGenerator
        false, // value ignored
        null, // expected result
        null), // 2. Non‑null generator injected – expect the same instance back.
        Arguments.of("After setting a non‑null SequenceNumberGenerator, getter returns the same instance", // call setSequenceNumberGenerator
        true, dummyGenerator, dummyGenerator), // 3. Explicitly set to null – expect null.
        Arguments.of("Setting the generator to null overwrites any previous value", // call setSequenceNumberGenerator
        true, // set to null
        null, null));
    }

    @Test
    void getSequenceNumberGenerator_returnsNullByDefault() {
        // Given a newly created ContextBase (setup in @BeforeEach)
        // When retrieving the generator
        SequenceNumberGenerator result = context.getSequenceNumberGenerator();
        // Then it should be null because no generator has been set yet.
        assertNull(result, "Expected null SequenceNumberGenerator for a fresh ContextBase");
    }

    @Test
    void getSequenceNumberGenerator_returnsInjectedGenerator() {
        // Given a ContextBase with a mocked SequenceNumberGenerator injected
        context.setSequenceNumberGenerator(mockGenerator);
        // When retrieving the generator
        SequenceNumberGenerator result = context.getSequenceNumberGenerator();
        // Then the same instance that was set should be returned.
        assertSame(mockGenerator, result, "Expected the same SequenceNumberGenerator instance that was injected via setSequenceNumberGenerator");
    }

    @Test
    void setSequenceNumberGenerator_allowsNullAssignment() {
        // Given a ContextBase where we explicitly set the generator to null
        context.setSequenceNumberGenerator(null);
        // When retrieving the generator
        SequenceNumberGenerator result = context.getSequenceNumberGenerator();
        // Then the result should be null.
        assertNull(result, "Expected null after explicitly setting SequenceNumberGenerator to null");
    }

    /**
     * Parameterized test covering all cases for {@code getSequenceNumberGenerator()}.
     *
     * @param description a short textual description of the scenario (used as test name)
     * @param setGenerator whether {@link ContextBase#setSequenceNumberGenerator}
     *                     should be invoked before the getter call
     * @param generatorToSet the value to pass to {@code setSequenceNumberGenerator}
     *                       (ignored when {@code setGenerator} is {@code false})
     * @param expected the expected result from {@code getSequenceNumberGenerator()}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideGetSequenceNumberGeneratorCases")
    void getSequenceNumberGenerator_cases(String description, boolean setGenerator, SequenceNumberGenerator generatorToSet, SequenceNumberGenerator expected) {
        // Arrange: optionally inject a generator according to the test case.
        if (setGenerator) {
            context.setSequenceNumberGenerator(generatorToSet);
        }
        // Act: retrieve the generator.
        SequenceNumberGenerator actual = context.getSequenceNumberGenerator();
        // Assert: the returned instance matches the expectation.
        assertSame(expected, actual, () -> "Failed case: " + description);
    }
}
