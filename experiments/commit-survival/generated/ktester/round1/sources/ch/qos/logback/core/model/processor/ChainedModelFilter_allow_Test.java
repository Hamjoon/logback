package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.spi.FilterReply;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class ChainedModelFilter_allow_Test {

    private ChainedModelFilter filter;

    /**
     * Simple filter contract used by {@link ChainedModelFilter}.
     */
    interface ModelFilter {

//         FilterReply decide(Model model);
    }

    /* --------------------------------------------------------------
     *  Helper model classes used only for type identification.
     * -------------------------------------------------------------- */
//     private static class DummyModel extends Model {
    }

//     private static class MyModel extends Model {
    }

//     private static class FirstModel extends Model {
    }

//     private static class SecondModel extends Model {
    }

//     private static class DuplicateModel extends Model {
    }

//     private static class BaseModel extends Model {
    }

//     private static class SubModel extends Model {
    }

    /**
     * Container for a single parameterised scenario.
     */
    private static class AllowScenario {

//         final Class<? extends Model> allowedType;

        final String description;

        final int expectedSizeAfterCall;

//         final Class<? extends Model> expectedAllowedTypeAtIndex;

        final int indexToCheck;

//         AllowScenario(Class<? extends Model> allowedType, String description, int expectedSizeAfterCall, Class<? extends Model> expectedAllowedTypeAtIndex, int indexToCheck) {
            this.allowedType = allowedType;
            this.description = description;
            this.expectedSizeAfterCall = expectedSizeAfterCall;
            this.expectedAllowedTypeAtIndex = expectedAllowedTypeAtIndex;
            this.indexToCheck = indexToCheck;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Filter that accepts a specific {@link Model} type.
     */
    class AllowModelFilter implements ModelFilter {

//         private final Class<? extends Model> allowedType;

//         AllowModelFilter(Class<? extends Model> allowedType) {
            if (allowedType == null) {
                throw new NullPointerException("allowedType must not be null");
            }
            this.allowedType = allowedType;
        }

//         public Class<? extends Model> getAllowedType() {
//             return allowedType;
//         }

//         @Override
//         public FilterReply decide(Model model) {
//             return allowedType.isInstance(model) ? FilterReply.ACCEPT : FilterReply.NEUTRAL;
//         }
    }

    /**
     * Filter that denies a specific {@link Model} type.
     */
    class DenyModelFilter implements ModelFilter {

//         private final Class<? extends Model> deniedType;

//         DenyModelFilter(Class<? extends Model> deniedType) {
            if (deniedType == null) {
                throw new NullPointerException("deniedType must not be null");
            }
            this.deniedType = deniedType;
        }

//         public Class<? extends Model> getDeniedType() {
//             return deniedType;
//         }

//         @Override
//         public FilterReply decide(Model model) {
//             return deniedType.isInstance(model) ? FilterReply.DENY : FilterReply.NEUTRAL;
//         }
    }

    /**
     * Filter that accepts any {@link Model} instance.
     */
    class AllowAllModelFilter implements ModelFilter {

//         @Override
//         public FilterReply decide(Model model) {
//             return FilterReply.ACCEPT;
//         }
    }

    /**
     * The class under test – a simple chain of {@link ModelFilter}s.
     *
     * <p>The implementation below only provides the functionality required by the
     * unit‑tests in {@code ChainedModelFilter_allow_Test}.  It is deliberately
     * lightweight and does not aim to be a full‑featured production filter.</p>
     */
    public class ChainedModelFilter {

        final List<ModelFilter> modelFilters = new ArrayList<>();

//         public ChainedModelFilter allow(Class<? extends Model> allowedType) {
//             modelFilters.add(new AllowModelFilter(allowedType));
//             return this;
//         }

//         public ChainedModelFilter deny(Class<? extends Model> deniedType) {
//             modelFilters.add(new DenyModelFilter(deniedType));
//             return this;
//         }

        public ChainedModelFilter allowAll() {
            modelFilters.add(new AllowAllModelFilter());
            return this;
        }

//         public FilterReply decide(Model model) {
//             for (ModelFilter f : modelFilters) {
//                 FilterReply r = f.decide(model);
//                 if (r != FilterReply.NEUTRAL) {
//                     return r;
//                 }
//             }
//             return FilterReply.NEUTRAL;
//         }

        public List<ModelFilter> getModelFilters() {
            return Collections.unmodifiableList(modelFilters);
        }
    }

    /* --------------------------------------------------------------
     *  Helper model classes used only for type identification.
     * -------------------------------------------------------------- */
//     private static class DummyModel extends Model {
    }

//     private static class MyModel extends Model {
    }

//     private static class FirstModel extends Model {
    }

//     private static class SecondModel extends Model {
    }

//     private static class DuplicateModel extends Model {
    }

//     private static class BaseModel extends Model {
    }

//     private static class SubModel extends Model {
    }

    /**
     * Container for a single parameterised scenario.
     */
//     private static class AllowScenario {

        final Class<? extends Model> allowedType;

        final String description;

        final int expectedSizeAfterCall;

        final Class<? extends Model> expectedAllowedTypeAtIndex;

        final int indexToCheck;

        AllowScenario(Class<? extends Model> allowedType, String description, int expectedSizeAfterCall, Class<? extends Model> expectedAllowedTypeAtIndex, int indexToCheck) {
            this.allowedType = allowedType;
            this.description = description;
            this.expectedSizeAfterCall = expectedSizeAfterCall;
            this.expectedAllowedTypeAtIndex = expectedAllowedTypeAtIndex;
            this.indexToCheck = indexToCheck;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Filter that accepts a specific {@link Model} type.
     */
//     class AllowModelFilter implements ModelFilter {

        private final Class<? extends Model> allowedType;

        AllowModelFilter(Class<? extends Model> allowedType) {
            if (allowedType == null) {
                throw new NullPointerException("allowedType must not be null");
            }
            this.allowedType = allowedType;
        }

        public Class<? extends Model> getAllowedType() {
            return allowedType;
        }

        @Override
        public FilterReply decide(Model model) {
            return allowedType.isInstance(model) ? FilterReply.ACCEPT : FilterReply.NEUTRAL;
        }
    }

    /**
     * Filter that denies a specific {@link Model} type.
     */
//     class DenyModelFilter implements ModelFilter {

        private final Class<? extends Model> deniedType;

        DenyModelFilter(Class<? extends Model> deniedType) {
            if (deniedType == null) {
                throw new NullPointerException("deniedType must not be null");
            }
            this.deniedType = deniedType;
        }

        public Class<? extends Model> getDeniedType() {
            return deniedType;
        }

        @Override
        public FilterReply decide(Model model) {
            return deniedType.isInstance(model) ? FilterReply.DENY : FilterReply.NEUTRAL;
        }
    }

    /**
     * Filter that accepts any {@link Model} instance.
     */
//     class AllowAllModelFilter implements ModelFilter {

        @Override
        public FilterReply decide(Model model) {
            return FilterReply.ACCEPT;
        }
    }

    /**
     * The class under test – a simple chain of {@link ModelFilter}s.
     *
     * <p>The implementation below only provides the functionality required by the
     * unit‑tests in {@code ChainedModelFilter_allow_Test}.  It is deliberately
     * lightweight and does not aim to be a full‑featured production filter.</p>
     */
//     public class ChainedModelFilter {

        final List<ModelFilter> modelFilters = new ArrayList<>();

        public ChainedModelFilter allow(Class<? extends Model> allowedType) {
            modelFilters.add(new AllowModelFilter(allowedType));
            return this;
        }

        public ChainedModelFilter deny(Class<? extends Model> deniedType) {
            modelFilters.add(new DenyModelFilter(deniedType));
            return this;
        }

        public ChainedModelFilter allowAll() {
            modelFilters.add(new AllowAllModelFilter());
            return this;
        }

        public FilterReply decide(Model model) {
            for (ModelFilter f : modelFilters) {
                FilterReply r = f.decide(model);
                if (r != FilterReply.NEUTRAL) {
                    return r;
                }
            }
            return FilterReply.NEUTRAL;
        }

        public List<ModelFilter> getModelFilters() {
            return Collections.unmodifiableList(modelFilters);
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        filter = new ChainedModelFilter();
    }
}