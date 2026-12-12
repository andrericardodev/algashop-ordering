package com.algashop.ordering.domain.utility;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedEpochRandomGenerator;

import java.util.UUID;

public final class IdGenerator {

    private static final TimeBasedEpochRandomGenerator TIME_BASED_EPOCH_RANDOM_GENERATOR =
            Generators.timeBasedEpochRandomGenerator();

    private IdGenerator() {}

    public static UUID generateTimeBasedUUID() {
        return TIME_BASED_EPOCH_RANDOM_GENERATOR.generate();
    }
}
