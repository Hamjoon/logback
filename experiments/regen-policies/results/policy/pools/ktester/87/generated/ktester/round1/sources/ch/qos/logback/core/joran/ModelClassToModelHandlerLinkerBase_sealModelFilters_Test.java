import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.processor.DefaultProcessor;
// import ch.qos.logback.core.model.processor.Filter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelClassToModelHandlerLinkerBase_sealModelFilters_Test {

    @Mock
    Context mockContext;

    @Mock
    DefaultProcessor mockProcessor;

    @Mock
//     Filter mockPhaseOneFilter;

    @Mock
//     Filter mockPhaseTwoFilter;

    ModelClassToModelHandlerLinkerBase linker;

//     class ConcreteSimpleFilter implements Filter {

        private boolean deniedAll = false;

        private boolean allowedAll = false;

//         @Override
//         public void denyAll() {
//             deniedAll = true;
//         }

//         @Override
//         public void allowAll() {
//             allowedAll = true;
//         }

        public boolean isDeniedAll() {
            return deniedAll;
        }

        public boolean isAllowedAll() {
            return allowedAll;
        }
    }

    /**
     * Simple {@link Filter} implementation used by a few tests.
     */
//     class SimpleFilter implements Filter {

        private boolean deniedAll = false;

        private boolean allowedAll = false;

//         @Override
//         public void denyAll() {
//             deniedAll = true;
//         }

//         @Override
//         public void allowAll() {
//             allowedAll = true;
//         }

        public boolean isDeniedAll() {
            return deniedAll;
        }

        public boolean isAllowedAll() {
            return allowedAll;
        }
    }

    /**
     * Another concrete {@link Filter} implementation used by some tests.
     */
//     class ConcreteSimpleFilter implements Filter {

        private boolean deniedAll = false;

        private boolean allowedAll = false;

        @Override
        public void denyAll() {
            deniedAll = true;
        }

        @Override
        public void allowAll() {
            allowedAll = true;
        }

        public boolean isDeniedAll() {
            return deniedAll;
        }

        public boolean isAllowedAll() {
            return allowedAll;
        }
    }

//     class ConcreteSimpleFilter implements Filter {

        private boolean deniedAll = false;

        private boolean allowedAll = false;

        @Override
        public void denyAll() {
            deniedAll = true;
        }

        @Override
        public void allowAll() {
            allowedAll = true;
        }

        public boolean isDeniedAll() {
            return deniedAll;
        }

        public boolean isAllowedAll() {
            return allowedAll;
        }
    }

    /**
     * A simple concrete {@link Filter} implementation used by a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test. The production class does not expose a public
        // constructor with a Context argument, therefore we use the default constructor
        // and inject the mock context via reflection.
//         linker = new ModelClassToModelHandlerLinkerBase();
        Field ctxField = ModelClassToModelHandlerLinkerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(linker, mockContext);
        // Stub the processor to return the mocked filters.
        when(mockProcessor.getPhaseOneFilter()).thenReturn(mockPhaseOneFilter);
        when(mockProcessor.getPhaseTwoFilter()).thenReturn(mockPhaseTwoFilter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(mockProcessor, mockPhaseOneFilter, mockPhaseTwoFilter);
    }

//     @Test
//     void sealModelFilters_shouldDenyAllOnPhaseOneAndAllowAllOnPhaseTwo() {
//         // WHEN
//         linker.sealModelFilters(mockProcessor);
//         // THEN – verify correct interactions
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockProcessor).getPhaseTwoFilter();
//         verify(mockPhaseOneFilter, times(1)).denyAll();
//         verify(mockPhaseTwoFilter, times(1)).allowAll();
//         // Ensure no unexpected interactions occurred.
//         verifyNoMoreInteractions(mockProcessor, mockPhaseOneFilter, mockPhaseTwoFilter);
//     }

    /**
     * Null arguments **
     */
//     @Test
//     void sealModelFilters_nullProcessor_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> linker.sealModelFilters(null), "Expected NPE when DefaultProcessor is null");
//     }

//     @Test
//     void sealModelFilters_nullPhaseOneFilter_throwsNullPointerException() {
//         when(mockProcessor.getPhaseOneFilter()).thenReturn(null);
//         // PhaseTwo filter is still a mock – we only care about the NPE from the first call.
//         assertThrows(NullPointerException.class, () -> linker.sealModelFilters(mockProcessor), "Expected NPE when phase‑one filter is null");
//         // Verify that getPhaseTwoFilter() is never invoked because the first line already fails.
//         verify(mockProcessor, never()).getPhaseTwoFilter();
//     }

//     @Test
//     void sealModelFilters_nullPhaseTwoFilter_throwsNullPointerException() {
//         when(mockProcessor.getPhaseTwoFilter()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> linker.sealModelFilters(mockProcessor), "Expected NPE when phase‑two filter is null");
//         // PhaseOne filter should have been retrieved and denyAll() called.
//         verify(mockPhaseOneFilter).denyAll();
//     }

    /**
     * Exceptions from filter methods **
     */
//     @Test
//     void sealModelFilters_phaseOneDenyAllThrows_propagatesException() {
//         RuntimeException denyEx = new RuntimeException("deny failed");
//         doThrow(denyEx).when(mockPhaseOneFilter).denyAll();
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.sealModelFilters(mockProcessor), "Expected exception from phase‑one denyAll to propagate");
//         assertSame(denyEx, thrown);
//         // PhaseTwo filter must never be accessed.
//         verify(mockProcessor, never()).getPhaseTwoFilter();
//     }

//     @Test
//     void sealModelFilters_phaseTwoAllowAllThrows_propagatesException() {
//         IllegalStateException allowEx = new IllegalStateException("allow failed");
//         doThrow(allowEx).when(mockPhaseTwoFilter).allowAll();
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> linker.sealModelFilters(mockProcessor), "Expected exception from phase‑two allowAll to propagate");
//         assertSame(allowEx, thrown);
//         // PhaseOne denyAll should have succeeded.
//         verify(mockPhaseOneFilter).denyAll();
//     }

    /**
     * Idempotent calls **
     */
//     @Test
//     void sealModelFilters_calledTwice_invokesFiltersTwiceEach() {
//         // first call
//         linker.sealModelFilters(mockProcessor);
//         // second call
//         linker.sealModelFilters(mockProcessor);
//         verify(mockPhaseOneFilter, times(2)).denyAll();
//         verify(mockPhaseTwoFilter, times(2)).allowAll();
//     }

    /**
     * Real filter implementation **
     */
//     @Test
//     void sealModelFilters_withConcreteFilters_stateIsChanged() {
//         // Simple concrete Filter implementation used for this test.
//         class ConcreteSimpleFilter implements Filter {
// 
//             private boolean deniedAll = false;
// 
//             private boolean allowedAll = false;
// 
//             @Override
//             public void denyAll() {
//                 deniedAll = true;
//             }
// 
//             @Override
//             public void allowAll() {
//                 allowedAll = true;
//             }
// 
//             public boolean isDeniedAll() {
//                 return deniedAll;
//             }
// 
//             public boolean isAllowedAll() {
//                 return allowedAll;
//             }
//         }
//         ConcreteSimpleFilter phaseOne = new ConcreteSimpleFilter();
//         ConcreteSimpleFilter phaseTwo = new ConcreteSimpleFilter();
//         // Concrete DefaultProcessor that returns our SimpleFilter instances.
//         DefaultProcessor realProcessor = new DefaultProcessor() {
// 
//             @Override
//             public Filter getPhaseOneFilter() {
//                 return phaseOne;
//             }
// 
//             @Override
//             public Filter getPhaseTwoFilter() {
//                 return phaseTwo;
//             }
//         };
//         // WHEN
//         linker.sealModelFilters(realProcessor);
//         // THEN – internal state must reflect the calls.
//         assertTrue(phaseOne.isDeniedAll(), "Phase‑one filter should be in deny‑all state");
//         assertTrue(phaseTwo.isAllowedAll(), "Phase‑two filter should be in allow‑all state");
//     }

    /**
     * Exceptions during filter retrieval **
     */
//     @Test
//     void sealModelFilters_phaseOneFilterRetrievalThrows_propagatesExceptionAndSkipsPhaseTwo() {
//         RuntimeException retrievalEx = new RuntimeException("phaseOne retrieval failed");
//         when(mockProcessor.getPhaseOneFilter()).thenThrow(retrievalEx);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.sealModelFilters(mockProcessor), "Expected exception from getPhaseOneFilter to propagate");
//         assertSame(retrievalEx, thrown);
//         // Verify that getPhaseTwoFilter() was never called.
//         verify(mockProcessor, never()).getPhaseTwoFilter();
//     }

//     @Test
//     void sealModelFilters_phaseTwoFilterRetrievalThrows_propagatesExceptionAfterPhaseOneSuccess() {
//         IllegalStateException retrievalEx = new IllegalStateException("phaseTwo retrieval failed");
//         when(mockProcessor.getPhaseTwoFilter()).thenThrow(retrievalEx);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> linker.sealModelFilters(mockProcessor), "Expected exception from getPhaseTwoFilter to propagate");
//         assertSame(retrievalEx, thrown);
//         // PhaseOne filter should have been retrieved and denyAll() called.
//         verify(mockPhaseOneFilter).denyAll();
//         // allowAll() must not be called because retrieval failed.
//         verify(mockPhaseTwoFilter, never()).allowAll();
//     }

//     @Test
//     void sealModelFilters_phaseTwoFilterReturnsNullAfterPhaseOneSuccess_throwsNullPointerException() {
//         when(mockProcessor.getPhaseTwoFilter()).thenReturn(null);
//         // PhaseOne filter works fine.
//         assertThrows(NullPointerException.class, () -> linker.sealModelFilters(mockProcessor), "Expected NPE when phase‑two filter is null after successful phase‑one operation");
//         verify(mockPhaseOneFilter).denyAll();
//     }
}