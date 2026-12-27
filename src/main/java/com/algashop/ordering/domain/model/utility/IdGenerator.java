package com.algashop.ordering.domain.model.utility;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedEpochRandomGenerator;
import io.hypersistence.tsid.TSID;

import java.util.UUID;

public final class IdGenerator {

    private static final TimeBasedEpochRandomGenerator TIME_BASED_EPOCH_RANDOM_GENERATOR =
            Generators.timeBasedEpochRandomGenerator();

    private static final TSID.Factory TSID_FACTORY = TSID.Factory.INSTANCE;

    private IdGenerator() {}

    public static UUID generateTimeBasedUUID() {
        return TIME_BASED_EPOCH_RANDOM_GENERATOR.generate();
    }

    public static TSID generateTSID() {
        return TSID_FACTORY.generate();
    }
}
