package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.List;
import java.util.stream.Stream;
import java.security.KeyStore;
import java.util.ArrayList;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setTrustStore_Test {

    /**
     * Pattern used by {@link MockContextAware} to log trust‑store configuration.
     */
    private static final String TRUST_STORE_MESSAGE_PATTERN = "trust store of type '.*?' provider '.*?': .*";

    private SSLContextFactoryBean factoryBean;

    private MockKeyStoreFactoryBean trustStore;

    private MockContextAware context;

    /**
     * Minimal {@link ContextAware} implementation that records {@code info}
     * messages so that the test can verify logging output.
     */
    static class MockContextAware extends ContextAwareBase {

        private final List<String> infoMessages = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg);
        }

        /**
         * Returns {@code true} if any recorded info message matches the given
         * regular expression.
         */
        boolean hasInfoMatching(String regex) {
            return infoMessages.stream().anyMatch(msg -> msg.matches(regex));
        }
    }

    /**
     * Stub {@link KeyStoreFactoryBean} that records whether {@code createKeyStore}
     * has been invoked.
     */
    static class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private boolean keyStoreCreated = false;

        @Override
        public KeyStore createKeyStore() {
            keyStoreCreated = true;
            // Return a minimal, empty keystore so that SSLContextFactoryBean can work.
            try {
                KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
                ks.load(null, null);
                return ks;
            } catch (Exception e) {
                // Wrap any unexpected exception in an unchecked one to satisfy the
                // method signature that does not declare checked exceptions.
                throw new IllegalStateException("Unable to create mock KeyStore", e);
            }
        }

        boolean isKeyStoreCreated() {
            return keyStoreCreated;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh factory bean and mocks for every test.
        factoryBean = new SSLContextFactoryBean();
        trustStore = new MockKeyStoreFactoryBean();
        // The location is not used by the stub but we keep the call to mirror the
        // original test suite.
        trustStore.setLocation("classpath:logback-test.keystore");
        context = new MockContextAware();
    }

    private static Stream<Arguments> provideSingleSetScenarios() {
        return Stream.of(// non‑null instance
        Arguments.of(new KeyStoreFactoryBean(), new KeyStoreFactoryBean()), // null clears the field
        Arguments.of(null, null)).map(arg -> {
            KeyStoreFactoryBean input = (KeyStoreFactoryBean) arg.get()[0];
            KeyStoreFactoryBean expected = (KeyStoreFactoryBean) arg.get()[1];
            if (input != null && expected == null) {
                // expected should be the same instance that was passed in
                expected = input;
            }
            return Arguments.of(input, expected);
        });
    }

    private static Stream<Arguments> provideMultiStepScenarios() {
        // Helper instances used across several scenarios.
        KeyStoreFactoryBean firstBean = new KeyStoreFactoryBean();
        KeyStoreFactoryBean secondBean = new KeyStoreFactoryBean();
        KeyStoreFactoryBean sameBean = new KeyStoreFactoryBean();
        KeyStoreFactoryBean anonymousBean = new KeyStoreFactoryBean() {
        };
        KeyStoreFactoryBean mockBean = Mockito.mock(KeyStoreFactoryBean.class);
        return Stream.of(// 1️⃣ Baseline – a freshly created bean stored once.
        Arguments.of(List.of(new KeyStoreFactoryBean()), new KeyStoreFactoryBean()), // 2️⃣ Replacement – second call overwrites the first.
        Arguments.of(List.of(firstBean, secondBean), secondBean), // 3️⃣ Same instance set twice – should remain unchanged.
        Arguments.of(List.of(sameBean, sameBean), sameBean), // 4️⃣ Anonymous subclass instance.
        Arguments.of(List.of(anonymousBean), anonymousBean), // 5️⃣ Mockito mock instance.
        Arguments.of(List.of(mockBean), mockBean), // 6️⃣ Null → non‑null transition.
        Arguments.of(List.of(null, new KeyStoreFactoryBean()), new KeyStoreFactoryBean()), // 7️⃣ Non‑null → null transition.
        Arguments.of(List.of(new KeyStoreFactoryBean(), null), null)).map(arg -> {
            @SuppressWarnings("unchecked")
            List<KeyStoreFactoryBean> steps = (List<KeyStoreFactoryBean>) arg.get()[0];
            KeyStoreFactoryBean expected = (KeyStoreFactoryBean) arg.get()[1];
            // If the expected placeholder is a freshly constructed instance that does
            // not appear in the steps list, replace it with the actual last non‑null
            // element from the steps list to guarantee reference equality.
            if (expected != null && !steps.contains(expected)) {
                for (int i = steps.size() - 1; i >= 0; i--) {
                    if (steps.get(i) != null) {
                        expected = steps.get(i);
                        break;
                    }
                }
            }
            return Arguments.of(steps, expected);
        });
    }

    @Test
    void setTrustStore_isPropagatedToCreatedSSLContext() throws Exception {
        // GIVEN – the trust store mock is prepared (done in @BeforeEach)
        // WHEN – the method under test is invoked
        factoryBean.setTrustStore(trustStore);
        // AND – an SSLContext is created using the factory bean
        Assertions.assertNotNull(factoryBean.createContext(context), "SSLContext should be created even when only trust store is configured");
        // THEN – the mock trust store must have been asked to create its KeyStore
        Assertions.assertTrue(trustStore.isKeyStoreCreated(), "The trust store factory should have been invoked to create a KeyStore");
        // AND – the context should contain a log entry that references the trust store
        Assertions.assertTrue(context.hasInfoMatching(TRUST_STORE_MESSAGE_PATTERN), "Context should contain an informational message about the trust store");
    }

    /**
     * Verifies that a single call to {@code setTrustStore} stores the given
     * instance (including {@code null}) and that {@code getTrustStore} returns
     * exactly the same reference.
     */
    @ParameterizedTest(name = "[{index}] setTrustStore({0}) → getTrustStore() == {1}")
    @MethodSource("provideSingleSetScenarios")
    void setTrustStore_singleAssignment_returnsExpected(KeyStoreFactoryBean input, KeyStoreFactoryBean expected) {
        // WHEN
        factoryBean.setTrustStore(input);
        // THEN
        Assertions.assertSame(expected, factoryBean.getTrustStore(), "Getter should return the exact instance supplied to setter");
    }

    /**
     * Executes a sequence of {@code setTrustStore} calls and checks that the
     * final value returned by {@code getTrustStore} matches the expectation.
     *
     * The test data cover:
     * <ul>
     *   <li>baseline single assignment</li>
     *   <li>replacement of a previous value</li>
     *   <li>re‑assigning the same instance</li>
     *   <li>storing an anonymous subclass</li>
     *   <li>storing a Mockito mock</li>
     *   <li>transition from {@code null} → non‑null</li>
     *   <li>transition from non‑null → {@code null}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] steps={0} → final getter == {1}")
    @MethodSource("provideMultiStepScenarios")
    void setTrustStore_multipleAssignments_returnsExpected(List<KeyStoreFactoryBean> steps, KeyStoreFactoryBean expected) {
        // Apply each step in order.
        for (KeyStoreFactoryBean step : steps) {
            factoryBean.setTrustStore(step);
        }
        // Verify the final state.
        Assertions.assertSame(expected, factoryBean.getTrustStore(), "After the sequence of setTrustStore calls the getter should return the expected instance");
    }
}
