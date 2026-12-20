package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class SSLContextFactoryBean_setKeyManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

//     private MockKeyManagerFactoryFactoryBean mockKeyManagerFactory;

    /**
     * Simple subclass of {@link KeyManagerFactoryFactoryBean} used to verify that
     * {@code setKeyManagerFactory} accepts subclasses and stores the exact runtime type.
     */
    static class SubKeyManagerFactoryFactoryBean extends KeyManagerFactoryFactoryBean {
        // No additional behaviour; existence is enough for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean and a mock key‑manager‑factory bean for each test.
        factoryBean = new SSLContextFactoryBean();
        mockKeyManagerFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps the garbage collector in long test runs.
        factoryBean = null;
        mockKeyManagerFactory = null;
    }

    /**
     * Supplies the different single‑assignment inputs required by the JSON test cases.
     */
    static Stream<Arguments> singleAssignmentProvider() {
        // 1. a plain new instance
        KeyManagerFactoryFactoryBean plain = new KeyManagerFactoryFactoryBean();
        // 2. a Mockito mock
        KeyManagerFactoryFactoryBean mock = Mockito.mock(KeyManagerFactoryFactoryBean.class);
        // 3. a fully configured instance (provider & algorithm)
        KeyManagerFactoryFactoryBean configured = new KeyManagerFactoryFactoryBean();
        // Assuming the real bean has these setters – they are part of the public API.
        // If they do not exist, this block silently ignores the reflection failure.
        try {
            configured.getClass().getMethod("setProvider", String.class).invoke(configured, "MyProvider");
            configured.getClass().getMethod("setAlgorithm", String.class).invoke(configured, "MyAlg");
        } catch (Exception ignored) {
            // No‑op
        }
        // 4. a subclass instance
        KeyManagerFactoryFactoryBean subclass = new SubKeyManagerFactoryFactoryBean();
        return Stream.of(Arguments.of("Non‑null plain instance", plain), Arguments.of("Mockito mock instance", mock), Arguments.of("Configured instance with provider/algorithm", configured), Arguments.of("Subclass instance", subclass));
    }

    @Test
    void setKeyManagerFactory_assignsInstanceCorrectly() {
        // GIVEN – a fresh SSLContextFactoryBean and a mock KeyManagerFactoryFactoryBean
        // (already prepared in @BeforeEach)
        // WHEN – the key‑manager‑factory is set
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        // THEN – the getter must return the same instance that was supplied
        assertNotNull(factoryBean.getKeyManagerFactory(), "The key manager factory should not be null after being set.");
        assertSame(mockKeyManagerFactory, factoryBean.getKeyManagerFactory(), "The getter should return the exact instance that was passed to the setter.");
    }

    @Test
    void setKeyManagerFactory_allowsNullAssignment() {
        // GIVEN – a factory bean with a previously set key manager factory
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        assertNotNull(factoryBean.getKeyManagerFactory(), "Pre‑condition: the key manager factory must be set.");
        // WHEN – the key manager factory is set to null
        factoryBean.setKeyManagerFactory(null);
        // THEN – the getter should now return null
        assertNull(factoryBean.getKeyManagerFactory(), "The getter should return null after the setter is invoked with null.");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for simple single‑assignment scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("singleAssignmentProvider")
    void setKeyManagerFactory_singleAssignment(String description, KeyManagerFactoryFactoryBean inputBean) {
        // GIVEN – a fresh factory bean (provided by @BeforeEach)
        // WHEN – the bean is set
        factoryBean.setKeyManagerFactory(inputBean);
        // THEN – the getter returns exactly the same reference
        assertSame(inputBean, factoryBean.getKeyManagerFactory(), "Getter should return the same instance that was set.");
    }

    /* --------------------------------------------------------------
     *  Tests that involve multiple invocations of the setter
     * -------------------------------------------------------------- */
    @Test
    void setKeyManagerFactory_overwritesPreviousInstance() {
        // GIVEN – two distinct factories
        KeyManagerFactoryFactoryBean firstFactory = new KeyManagerFactoryFactoryBean();
        KeyManagerFactoryFactoryBean secondFactory = new KeyManagerFactoryFactoryBean();
        // WHEN – set first, then second
        factoryBean.setKeyManagerFactory(firstFactory);
        factoryBean.setKeyManagerFactory(secondFactory);
        // THEN – getter returns the second (most recent) instance
        assertSame(secondFactory, factoryBean.getKeyManagerFactory(), "The getter should return the most recently set instance.");
    }

    @Test
    void setKeyManagerFactory_reassignSameInstanceHasNoSideEffect() {
        // GIVEN – a single shared instance
        KeyManagerFactoryFactoryBean sharedFactory = new KeyManagerFactoryFactoryBean();
        // WHEN – set it twice
        factoryBean.setKeyManagerFactory(sharedFactory);
        factoryBean.setKeyManagerFactory(sharedFactory);
        // THEN – getter still returns the same instance
        assertSame(sharedFactory, factoryBean.getKeyManagerFactory(), "Re‑assigning the same instance should not change the stored reference.");
    }
}