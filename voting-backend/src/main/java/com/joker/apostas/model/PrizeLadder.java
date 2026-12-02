package com.joker.apostas.model;

import java.util.Set;

/**
 * The Joker prize ladder: the only values a user may bet on, and the only
 * values an admin may publish as the final result of a contest.
 */
public final class PrizeLadder {

    public static final Set<Integer> VALUES = Set.of(0, 200, 500, 1000, 3000, 10000, 50000);

    private PrizeLadder() {}

    public static boolean isValid(Integer prize) {
        return prize != null && VALUES.contains(prize);
    }
}
