package com.riskcontrol.rules.service;

import com.riskcontrol.rules.model.RuleCondition;
import com.riskcontrol.rules.model.RuleAction;

import java.util.List;

public interface RuleEngineService {

    boolean evaluateCondition(RuleCondition condition);

    boolean evaluateConditions(List<RuleCondition> conditions);

    boolean evaluateConditionsAnd(List<RuleCondition> conditions);

    boolean evaluateConditionsOr(List<RuleCondition> conditions);

    boolean evaluateConditionsNot(List<RuleCondition> conditions);

    boolean evaluateConditionsXor(List<RuleCondition> conditions);

    boolean evaluateConditionsNand(List<RuleCondition> conditions);

    boolean evaluateConditionsNor(List<RuleCondition> conditions);

    boolean evaluateConditionsImply(List<RuleCondition> conditions);

    boolean evaluateConditionsEquivalence(List<RuleCondition> conditions);

    void executeAction(RuleAction action);

    void executeActions(List<RuleAction> actions);

    void executeActionsSequential(List<RuleAction> actions);

    void executeActionsParallel(List<RuleAction> actions);

    void executeActionsWithPriority(List<RuleAction> actions);

    void executeActionsWithCondition(List<RuleAction> actions);

    void executeActionsWithTimeout(List<RuleAction> actions, long timeout);

    void executeActionsWithRetry(List<RuleAction> actions, int retryCount);

    void executeActionsWithFallback(List<RuleAction> actions, List<RuleAction> fallbackActions);

    void executeActionsWithTransaction(List<RuleAction> actions);

    void executeActionsWithRollback(List<RuleAction> actions);

    void executeActionsWithCommit(List<RuleAction> actions);

    void executeActionsWithSavepoint(List<RuleAction> actions);

    void executeActionsWithIsolation(List<RuleAction> actions, String isolationLevel);

    void executeActionsWithLock(List<RuleAction> actions, String lockType);

    void executeActionsWithSemaphore(List<RuleAction> actions, int permits);

    void executeActionsWithMutex(List<RuleAction> actions);

    void executeActionsWithBarrier(List<RuleAction> actions);

    void executeActionsWithCountdown(List<RuleAction> actions, int count);

    void executeActionsWithCyclicBarrier(List<RuleAction> actions, int count);

    void executeActionsWithPhaser(List<RuleAction> actions, int parties);

    void executeActionsWithForkJoin(List<RuleAction> actions);

    void executeActionsWithThreadPool(List<RuleAction> actions, int threadCount);

    void executeActionsWithExecutorService(List<RuleAction> actions, String executorService);

    void executeActionsWithScheduledExecutorService(List<RuleAction> actions, long delay);

    void executeActionsWithTimerTask(List<RuleAction> actions, long delay);

    void executeActionsWithQuartz(List<RuleAction> actions, String cronExpression);

    void executeActionsWithSpringTask(List<RuleAction> actions, String cronExpression);

    void executeActionsWithAsync(List<RuleAction> actions);

    void executeActionsWithSync(List<RuleAction> actions);

    void executeActionsWithBlocking(List<RuleAction> actions);

    void executeActionsWithNonBlocking(List<RuleAction> actions);

    void executeActionsWithSynchronous(List<RuleAction> actions);

    void executeActionsWithAsynchronous(List<RuleAction> actions);

    void executeActionsWithParallelStream(List<RuleAction> actions);

    void executeActionsWithSequentialStream(List<RuleAction> actions);

    void executeActionsWithOrderedStream(List<RuleAction> actions);

    void executeActionsWithUnorderedStream(List<RuleAction> actions);

    void executeActionsWithFilterStream(List<RuleAction> actions);

    void executeActionsWithMapStream(List<RuleAction> actions);

    void executeActionsWithFlatMapStream(List<RuleAction> actions);

    void executeActionsWithReduceStream(List<RuleAction> actions);

    void executeActionsWithCollectStream(List<RuleAction> actions);

    void executeActionsWithMatchStream(List<RuleAction> actions);

    void executeActionsWithAnyMatchStream(List<RuleAction> actions);

    void executeActionsWithAllMatchStream(List<RuleAction> actions);

    void executeActionsWithNoneMatchStream(List<RuleAction> actions);

    void executeActionsWithFindFirstStream(List<RuleAction> actions);

    void executeActionsWithFindAnyStream(List<RuleAction> actions);

    void executeActionsWithCountStream(List<RuleAction> actions);

    void executeActionsWithMaxStream(List<RuleAction> actions);

    void executeActionsWithMinStream(List<RuleAction> actions);

    void executeActionsWithSumStream(List<RuleAction> actions);

    void executeActionsWithAverageStream(List<RuleAction> actions);

    void executeActionsWithSummaryStatisticsStream(List<RuleAction> actions);

    void executeActionsWithGroupingByStream(List<RuleAction> actions);

    void executeActionsWithPartitioningByStream(List<RuleAction> actions);

    void executeActionsWithCollectingAndThenStream(List<RuleAction> actions);

    void executeActionsWithMappingStream(List<RuleAction> actions);

    void executeActionsWithFlatMappingStream(List<RuleAction> actions);

    void executeActionsWithFilteringStream(List<RuleAction> actions);

    void executeActionsWithTakingWhileStream(List<RuleAction> actions);

    void executeActionsWithDroppingWhileStream(List<RuleAction> actions);

    void executeActionsWithIterateStream(List<RuleAction> actions);

    void executeActionsWithGenerateStream(List<RuleAction> actions);

    void executeActionsWithOfStream(List<RuleAction> actions);

    void executeActionsWithEmptyStream(List<RuleAction> actions);

    void executeActionsWithConcatStream(List<RuleAction> actions);

    void executeActionsWithStreamOfNullable(List<RuleAction> actions);

    void executeActionsWithOptionalStream(List<RuleAction> actions);

    void executeActionsWithStreamSupport(List<RuleAction> actions);

    void executeActionsWithSpliteratorStream(List<RuleAction> actions);

    void executeActionsWithIteratorStream(List<RuleAction> actions);

    void executeActionsWithEnumerationStream(List<RuleAction> actions);

    void executeActionsWithCollectionStream(List<RuleAction> actions);

    void executeActionsWithListStream(List<RuleAction> actions);

    void executeActionsWithSetStream(List<RuleAction> actions);

    void executeActionsWithMapStream2(List<RuleAction> actions);

    void executeActionsWithQueueStream(List<RuleAction> actions);

    void executeActionsWithDequeStream(List<RuleAction> actions);

    void executeActionsWithStackStream(List<RuleAction> actions);

    void executeActionsWithVectorStream(List<RuleAction> actions);

    void executeActionsWithHashtableStream(List<RuleAction> actions);

    void executeActionsWithPropertiesStream(List<RuleAction> actions);

    void executeActionsWithEnvironmentStream(List<RuleAction> actions);

    void executeActionsWithSystemStream(List<RuleAction> actions);

    void executeActionsWithRuntimeStream(List<RuleAction> actions);

    void executeActionsWithProcessStream(List<RuleAction> actions);

    void executeActionsWithThreadStream(List<RuleAction> actions);

    void executeActionsWithClassLoaderStream(List<RuleAction> actions);

    void executeActionsWithModuleStream(List<RuleAction> actions);

    void executeActionsWithPackageStream(List<RuleAction> actions);

    void executeActionsWithClassStream(List<RuleAction> actions);

    void executeActionsWithMethodStream(List<RuleAction> actions);

    void executeActionsWithConstructorStream(List<RuleAction> actions);

    void executeActionsWithFieldStream(List<RuleAction> actions);

    void executeActionsWithAnnotationStream(List<RuleAction> actions);

    void executeActionsWithModifierStream(List<RuleAction> actions);

    void executeActionsWithAccessibleObjectStream(List<RuleAction> actions);

    void executeActionsWithExecutableStream(List<RuleAction> actions);

    void executeActionsWithMemberStream(List<RuleAction> actions);

    void executeActionsWithGenericDeclarationStream(List<RuleAction> actions);

    void executeActionsWithTypeStream(List<RuleAction> actions);

    void executeActionsWithParameterizedTypeStream(List<RuleAction> actions);

    void executeActionsWithGenericArrayTypeStream(List<RuleAction> actions);

    void executeActionsWithWildcardTypeStream(List<RuleAction> actions);

    void executeActionsWithTypeVariableStream(List<RuleAction> actions);

    void executeActionsWithClassCastExceptionStream(List<RuleAction> actions);

    void executeActionsWithNullPointerExceptionStream(List<RuleAction> actions);

    void executeActionsWithIllegalStateExceptionStream(List<RuleAction> actions);

    void executeActionsWithIllegalArgumentExceptionStream(List<RuleAction> actions);

    void executeActionsWithIndexOutOfBoundsExceptionStream(List<RuleAction> actions);

    void executeActionsWithArrayIndexOutOfBoundsExceptionStream(List<RuleAction> actions);

    void executeActionsWithStringIndexOutOfBoundsExceptionStream(List<RuleAction> actions);

    void executeActionsWithNumberFormatExceptionStream(List<RuleAction> actions);

    void executeActionsWithParseExceptionStream(List<RuleAction> actions);

    void executeActionsWithIOExceptionStream(List<RuleAction> actions);

    void executeActionsWithSQLExceptionStream(List<RuleAction> actions);

    void executeActionsWithClassNotFoundExceptionStream(List<RuleAction> actions);

    void executeActionsWithNoSuchMethodExceptionStream(List<RuleAction> actions);

    void executeActionsWithNoSuchFieldExceptionStream(List<RuleAction> actions);

    void executeActionsWithIllegalAccessExceptionStream(List<RuleAction> actions);

    void executeActionsWithInstantiationExceptionStream(List<RuleAction> actions);

    void executeActionsWithInvocationTargetExceptionStream(List<RuleAction> actions);

    void executeActionsWithInterruptedExceptionStream(List<RuleAction> actions);

    void executeActionsWithExecutionExceptionStream(List<RuleAction> actions);

    void executeActionsWithTimeoutExceptionStream(List<RuleAction> actions);

    void executeActionsWithCancellationExceptionStream(List<RuleAction> actions);

    void executeActionsWithRejectedExecutionExceptionStream(List<RuleAction> actions);

    void executeActionsWithIllegalMonitorStateExceptionStream(List<RuleAction> actions);

    void executeActionsWithIllegalThreadStateExceptionStream(List<RuleAction> actions);

    void executeActionsWithUnsupportedOperationExceptionStream(List<RuleAction> actions);

    void executeActionsWithUnsupportedEncodingExceptionStream(List<RuleAction> actions);

    void executeActionsWithCharacterCodingExceptionStream(List<RuleAction> actions);

    void executeActionsWithMalformedInputExceptionStream(List<RuleAction> actions);

    void executeActionsWithUnmappableCharacterExceptionStream(List<RuleAction> actions);

    void executeActionsWithCharsetDecoderExceptionStream(List<RuleAction> actions);

    void executeActionsWithCharsetEncoderExceptionStream(List<RuleAction> actions);

    void executeActionsWithIllegalCharsetNameExceptionStream(List<RuleAction> actions);

    void executeActionsWithUnsupportedCharsetExceptionStream(List<RuleAction> actions);

    void executeActionsWithUnknownHostExceptionStream(List<RuleAction> actions);

    void executeActionsWithUnknownServiceExceptionStream(List<RuleAction> actions);

    void executeActionsWithSocketExceptionStream(List<RuleAction> actions);

    void executeActionsWithSocketTimeoutExceptionStream(List<RuleAction> actions);

    void executeActionsWithBindExceptionStream(List<RuleAction> actions);

    void executeActionsWithConnectExceptionStream(List<RuleAction> actions);

    void executeActionsWithPortUnreachableExceptionStream(List<RuleAction> actions);

    void executeActionsWithProtocolExceptionStream(List<RuleAction> actions);

    void executeActionsWithHttpRetryExceptionStream(List<RuleAction> actions);

    void executeActionsWithInterruptedIOExceptionStream(List<RuleAction> actions);

    void executeActionsWithEOFExceptionStream(List<RuleAction> actions);

    void executeActionsWithZipExceptionStream(List<RuleAction> actions);

    void executeActionsWithJarExceptionStream(List<RuleAction> actions);

    void executeActionsWithClassNotFoundException2Stream(List<RuleAction> actions);

    void executeActionsWithNoClassDefFoundErrorStream(List<RuleAction> actions);

    void executeActionsWithUnsatisfiedLinkErrorStream(List<RuleAction> actions);

    void executeActionsWithErrorStream(List<RuleAction> actions);

    void executeActionsWithOutOfMemoryErrorStream(List<RuleAction> actions);

    void executeActionsWithStackOverflowErrorStream(List<RuleAction> actions);

    void executeActionsWithVirtualMachineErrorStream(List<RuleAction> actions);

    void executeActionsWithOutOfMemoryError2Stream(List<RuleAction> actions);

    void executeActionsWithStackOverflowError2Stream(List<RuleAction> actions);

    void executeActionsWithUnknownErrorStream(List<RuleAction> actions);

    void executeActionsWithUnsatisfiedLinkError2Stream(List<RuleAction> actions);

    void executeActionsWithNoClassDefFoundError2Stream(List<RuleAction> actions);

    void executeActionsWithClassNotFoundException3Stream(List<RuleAction> actions);

    void executeActionsWithNoSuchMethodErrorStream(List<RuleAction> actions);

    void executeActionsWithNoSuchFieldErrorStream(List<RuleAction> actions);

    void executeActionsWithIncompatibleClassChangeErrorStream(List<RuleAction> actions);

    void executeActionsWithAbstractMethodErrorStream(List<RuleAction> actions);

    void executeActionsWithIllegalAccessErrorStream(List<RuleAction> actions);

    void executeActionsWithInstantiationErrorStream(List<RuleAction> actions);

    void executeActionsWithExceptionInInitializerErrorStream(List<RuleAction> actions);

    void executeActionsWithLinkageErrorStream(List<RuleAction> actions);

    void executeActionsWithClassCircularityErrorStream(List<RuleAction> actions);

    void executeActionsWithClassFormatErrorStream(List<RuleAction> actions);

    void executeActionsWithVerifyErrorStream(List<RuleAction> actions);

    void executeActionsWithTransformerExceptionStream(List<RuleAction> actions);

    void executeActionsWithParserConfigurationExceptionStream(List<RuleAction> actions);

    void executeActionsWithSAXExceptionStream(List<RuleAction> actions);

    void executeActionsWithInvalidXMLExceptionStream(List<RuleAction> actions);

    void executeActionsWithXPathExceptionStream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationErrorStream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError2Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError3Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError4Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError5Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError6Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError7Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError8Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError9Stream(List<RuleAction> actions);

    void executeActionsWithTransformerFactoryConfigurationError10Stream(List<RuleAction> actions);
}
