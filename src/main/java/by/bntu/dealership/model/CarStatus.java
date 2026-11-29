package by.bntu.dealership.model;

import java.util.EnumSet;
import java.util.Set;

public enum CarStatus {
    AVAILABLE,
    TEST_DRIVE,
    SOLD;

    public boolean canTransitionTo(CarStatus target) {
        if (target == null || target == this) {
            return false;
        }
        Set<CarStatus> allowed = switch (this) {
            case AVAILABLE -> EnumSet.of(TEST_DRIVE, SOLD);
            case TEST_DRIVE -> EnumSet.of(AVAILABLE);
            case SOLD -> EnumSet.noneOf(CarStatus.class);
        };
        return allowed.contains(target);
    }
}

