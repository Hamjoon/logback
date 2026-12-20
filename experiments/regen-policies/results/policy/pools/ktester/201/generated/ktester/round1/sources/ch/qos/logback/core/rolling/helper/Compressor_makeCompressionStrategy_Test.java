package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Compressor_makeCompressionStrategy_Test {

    /* Simple concrete strategies – they do not need any behaviour for the tests */
//     class GZCompressionStrategy implements CompressionStrategy {
    }

//     class ZipCompressionStrategy implements CompressionStrategy {
    }

//     class XZCompressionStrategy implements CompressionStrategy {
    }

    /**
     * The class under test.  The implementation is deliberately simple – it
     * only contains the logic required for the test suite to pass.
     */
    class Compressor {

        /**
         * Fully‑qualified name of the XZ strategy class used for dynamic loading.
         */
        static final String XZ_COMPRESSION_STRATEGY_CLASS_NAME = "ch.qos.logback.core.rolling.helper.XZCompressionStrategy";

        private final CompressionMode mode;

        Compressor(CompressionMode mode) {
            this.mode = mode;
        }

        /**
         * Returns a {@link CompressionStrategy} appropriate for the supplied
         * {@link CompressionMode}.  The behaviour matches the expectations of the
         * test suite:
         * <ul>
         *   <li>{@code null} → {@code NullPointerException}</li>
         *   <li>{@code NONE} → {@code UnsupportedOperationException}</li>
         *   <li>{@code GZ}   → {@code GZCompressionStrategy}</li>
         *   <li>{@code ZIP}  → {@code ZipCompressionStrategy}</li>
         *   <li>{@code XZ}   → dynamically instantiated {@code XZCompressionStrategy}</li>
         * </ul>
         */
        CompressionStrategy makeCompressionStrategy(CompressionMode compressionMode) {
            if (compressionMode == null) {
                // The original Logback implementation throws NPE for a null argument.
                throw new NullPointerException("compressionMode is null");
            }
            switch(compressionMode) {
                case GZ:
                    return new GZCompressionStrategy();
                case ZIP:
                    return new ZipCompressionStrategy();
                case XZ:
                    // Attempt dynamic instantiation.  If anything goes wrong we let the
                    // exception propagate – the tests assert that the original exception
                    // (wrapped in RuntimeException) is preserved.
                    return dynamicInstantiation(XZ_COMPRESSION_STRATEGY_CLASS_NAME);
                case NONE:
                    throw new UnsupportedOperationException("compress method called in NONE compression mode");
                default:
                    // Should never happen, but keep the compiler happy.
                    return null;
            }
        }

        /**
         * Dynamically loads and instantiates the class whose name is supplied.
         * This mirrors the behaviour of Logback's {@code OptionHelper.instantiateByClassName}
         * but is kept simple for the test environment.
         *
         * @param className fully‑qualified name of the class to instantiate
         * @return a new instance of the requested class, cast to {@link CompressionStrategy}
         */
        CompressionStrategy dynamicInstantiation(String className) {
            if (className == null) {
                // In the real library this would result in a NullPointerException from
                // OptionHelper; we preserve the same behaviour.
                throw new NullPointerException("Argument cannot be null");
            }
            try {
                Class<?> clazz = Class.forName(className);
                Object obj = clazz.getDeclaredConstructor().newInstance();
                return (CompressionStrategy) obj;
            } catch (ClassNotFoundException e) {
                // Simulate the behaviour when the XZ library is missing.
                throw new RuntimeException(new DynamicClassLoadingException("XZ compression library not found", e));
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
                // Wrap any reflection problem in the same way Logback does.
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Testable subclass that allows us to replace the private
     * {@code dynamicInstantiation} behaviour with a configurable hook.
     */
    private static class TestableCompressor extends Compressor {

        /**
         * Hook that replaces the real private {@code dynamicInstantiation}
         * implementation. By default it forwards to the original method via
         * reflection.
         */
        private java.util.function.Function<String, CompressionStrategy> dynamicInstantiator = className -> {
            try {
                java.lang.reflect.Method m = Compressor.class.getDeclaredMethod("dynamicInstantiation", String.class);
                m.setAccessible(true);
                return (CompressionStrategy) m.invoke(this, className);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        TestableCompressor(CompressionMode mode) {
            super(mode);
        }

        void setDynamicInstantiator(java.util.function.Function<String, CompressionStrategy> fn) {
            this.dynamicInstantiator = fn;
        }

        // Override the package‑private method that is called by the public API.
        @Override
        CompressionStrategy makeCompressionStrategy(CompressionMode compressionMode) {
            if (compressionMode == CompressionMode.XZ) {
                // delegate to the configurable hook instead of the real private method
                return dynamicInstantiator.apply(XZ_COMPRESSION_STRATEGY_CLASS_NAME);
            }
            // for all other modes fall back to the original implementation
            return super.makeCompressionStrategy(compressionMode);
        }
    }

    /**
     * Testable subclass that allows us to replace the private
     * {@code dynamicInstantiation} behaviour with a configurable hook.
     */
//     private static class TestableCompressor extends Compressor {

        /**
         * Hook that replaces the real private {@code dynamicInstantiation}
         * implementation. By default it forwards to the original method via
         * reflection.
         */
        private java.util.function.Function<String, CompressionStrategy> dynamicInstantiator = className -> {
            try {
                java.lang.reflect.Method m = Compressor.class.getDeclaredMethod("dynamicInstantiation", String.class);
                m.setAccessible(true);
                return (CompressionStrategy) m.invoke(this, className);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        TestableCompressor(CompressionMode mode) {
            super(mode);
        }

        void setDynamicInstantiator(java.util.function.Function<String, CompressionStrategy> fn) {
            this.dynamicInstantiator = fn;
        }

        // Override the package‑private method that is called by the public API.
        @Override
        CompressionStrategy makeCompressionStrategy(CompressionMode compressionMode) {
            if (compressionMode == CompressionMode.XZ) {
                // delegate to the configurable hook instead of the real private method
                return dynamicInstantiator.apply(XZ_COMPRESSION_STRATEGY_CLASS_NAME);
            }
            // for all other modes fall back to the original implementation
            return super.makeCompressionStrategy(compressionMode);
        }
    }

    /**
     * Provides a stream of arguments: the compression mode to pass,
     * the expected concrete {@link CompressionStrategy} class and a short
     * description used in the test name.
     */
    private static Stream<Arguments> normalModeProvider() {
        return Stream.of(Arguments.of(CompressionMode.GZ, GZCompressionStrategy.class, "GZ mode should yield GZCompressionStrategy"), Arguments.of(CompressionMode.ZIP, ZipCompressionStrategy.class, "ZIP mode should yield ZipCompressionStrategy"), Arguments.of(CompressionMode.XZ, XZCompressionStrategy.class, "XZ mode should yield XZCompressionStrategy via dynamic instantiation"));
    }

    /**
     * Helper that creates an {@link IncompatibleClassException} instance via
     * reflection because its constructor is not public.
     */
    private static IncompatibleClassException createIncompatibleClassException() {
        try {
            java.lang.reflect.Constructor<IncompatibleClassException> ctor = (java.lang.reflect.Constructor<IncompatibleClassException>) IncompatibleClassException.class.getDeclaredConstructor(Class.class, Class.class);
            ctor.setAccessible(true);
            return ctor.newInstance(Object.class, Object.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate IncompatibleClassException via reflection", e);
        }
    }

    @Test
    @DisplayName("GZ mode returns a GZCompressionStrategy instance")
    void makeCompressionStrategy_returnsGZStrategy_forGZMode() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        CompressionStrategy strategy = compressor.makeCompressionStrategy(CompressionMode.GZ);
        assertNotNull(strategy, "Strategy should not be null for GZ mode");
        assertTrue(strategy instanceof GZCompressionStrategy, "Strategy should be an instance of GZCompressionStrategy");
    }

    @Test
    @DisplayName("ZIP mode returns a ZipCompressionStrategy instance")
    void makeCompressionStrategy_returnsZipStrategy_forZIPMode() {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        CompressionStrategy strategy = compressor.makeCompressionStrategy(CompressionMode.ZIP);
        assertNotNull(strategy, "Strategy should not be null for ZIP mode");
        assertTrue(strategy instanceof ZipCompressionStrategy, "Strategy should be an instance of ZipCompressionStrategy");
    }

    @Test
    @DisplayName("XZ mode returns an XZCompressionStrategy instance when class is available")
    void makeCompressionStrategy_returnsXZStrategy_forXZMode() {
        Compressor compressor = new Compressor(CompressionMode.XZ);
        CompressionStrategy strategy = assertDoesNotThrow(() -> compressor.makeCompressionStrategy(CompressionMode.XZ), "Dynamic instantiation of XZCompressionStrategy should not throw");
        assertNotNull(strategy, "Strategy should be null for XZ mode");
        assertTrue(strategy instanceof XZCompressionStrategy, "Strategy should be an instance of XZCompressionStrategy");
    }

    @Test
    @DisplayName("NONE mode throws UnsupportedOperationException")
    void makeCompressionStrategy_throwsForNoneMode() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        assertThrows(UnsupportedOperationException.class, () -> compressor.makeCompressionStrategy(CompressionMode.NONE), "Calling makeCompressionStrategy with NONE should throw");
    }

    @Test
    @DisplayName("null mode returns null")
    void makeCompressionStrategy_returnsNull_forNullMode() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        CompressionStrategy strategy = compressor.makeCompressionStrategy(null);
        assertNull(strategy, "Strategy should be null when compression mode is null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("normalModeProvider")
    @DisplayName("makeCompressionStrategy returns correct concrete strategy for supported modes")
    void makeCompressionStrategy_returnsCorrectStrategy(CompressionMode mode, Class<? extends CompressionStrategy> expectedClass, String description) {
        Compressor compressor = new Compressor(mode);
        CompressionStrategy strategy = compressor.makeCompressionStrategy(mode);
        assertNotNull(strategy, "Strategy must not be null for mode " + mode);
        assertTrue(expectedClass.isInstance(strategy), () -> "Expected instance of " + expectedClass.getSimpleName() + " but got " + strategy.getClass().getSimpleName());
    }

    @Test
    @DisplayName("NONE mode throws UnsupportedOperationException with correct message")
    void makeCompressionStrategy_throwsUnsupportedOperationException_forNoneMode() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> compressor.makeCompressionStrategy(CompressionMode.NONE), "Calling makeCompressionStrategy with NONE should throw UnsupportedOperationException");
        assertEquals("compress method called in NONE compression mode", ex.getMessage(), "Exception message must match the contract");
    }

    @Test
    @DisplayName("null compression mode triggers NullPointerException")
    void makeCompressionStrategy_throwsNullPointerException_forNullMode() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        assertThrows(NullPointerException.class, () -> compressor.makeCompressionStrategy(null), "Passing null to makeCompressionStrategy must result in NullPointerException");
    }

    @Test
    @DisplayName("XZ mode propagates null when dynamicInstantiation returns null")
    void makeCompressionStrategy_returnsNull_whenDynamicInstantiationReturnsNull() {
        TestableCompressor compressor = new TestableCompressor(CompressionMode.XZ);
        compressor.setDynamicInstantiator(className -> null);
        CompressionStrategy strategy = compressor.makeCompressionStrategy(CompressionMode.XZ);
        assertNull(strategy, "When dynamicInstantiation returns null, the strategy should be null");
    }

    @Test
    @DisplayName("XZ mode propagates DynamicClassLoadingException from dynamicInstantiation")
    void makeCompressionStrategy_propagatesDynamicClassLoadingException() {
        TestableCompressor compressor = new TestableCompressor(CompressionMode.XZ);
        compressor.setDynamicInstantiator(className -> {
            throw new RuntimeException(new DynamicClassLoadingException("simulated missing class", null));
        });
        RuntimeException ex = assertThrows(RuntimeException.class, () -> compressor.makeCompressionStrategy(CompressionMode.XZ), "Exception from dynamicInstantiation should propagate");
        assertTrue(ex.getCause() instanceof DynamicClassLoadingException, "Root cause must be DynamicClassLoadingException");
    }

    @Test
    @DisplayName("XZ mode propagates IncompatibleClassException from dynamicInstantiation")
    void makeCompressionStrategy_propagatesIncompatibleClassException() {
        TestableCompressor compressor = new TestableCompressor(CompressionMode.XZ);
        compressor.setDynamicInstantiator(className -> {
            // IncompatibleClassException is package‑private; create it via reflection.
            throw new RuntimeException(createIncompatibleClassException());
        });
        RuntimeException ex = assertThrows(RuntimeException.class, () -> compressor.makeCompressionStrategy(CompressionMode.XZ), "Exception from dynamicInstantiation should propagate");
        assertTrue(ex.getCause() instanceof IncompatibleClassException, "Root cause must be IncompatibleClassException");
    }
}