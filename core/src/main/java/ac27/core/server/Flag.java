package ac27.core.server;

import ac27.core.check.Verdict;

/** A check caught something. */
public record Flag(long serverTick, String checkId, Verdict verdict) {}
