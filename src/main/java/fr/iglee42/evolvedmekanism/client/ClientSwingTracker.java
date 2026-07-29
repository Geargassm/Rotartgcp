package fr.iglee42.evolvedmekanism.client;

import net.minecraft.world.InteractionHand;

public final class ClientSwingTracker {

    private static final long SERVER_ECHO_WINDOW_NANOS = 5_000_000_000L;
    private static final int MAX_PENDING_SWINGS = 8;
    private static final int MAX_DUPLICATE_SERVER_ECHOES = 2;

    private static final PendingSwings MAIN_HAND_SWINGS = new PendingSwings();
    private static final PendingSwings OFF_HAND_SWINGS = new PendingSwings();
    private static boolean applyingServerSwing;

    private ClientSwingTracker() {
    }

    public static void recordLocalSwing(InteractionHand hand) {
        pendingSwings(hand).record(System.nanoTime());
    }

    public static boolean consumeServerEcho(InteractionHand hand) {
        return pendingSwings(hand).consume(System.nanoTime());
    }

    public static boolean isApplyingServerSwing() {
        return applyingServerSwing;
    }

    public static void beginServerSwing() {
        applyingServerSwing = true;
    }

    public static void endServerSwing() {
        applyingServerSwing = false;
    }

    private static PendingSwings pendingSwings(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? MAIN_HAND_SWINGS : OFF_HAND_SWINGS;
    }

    private static final class PendingSwings {

        private final long[] timestamps = new long[MAX_PENDING_SWINGS];
        private int head;
        private int size;
        private long lastConsumedTimestamp;
        private int duplicateEchoesRemaining;

        private void record(long now) {
            discardExpired(now);
            if (size == MAX_PENDING_SWINGS) {
                removeFirst();
            }
            timestamps[(head + size) % MAX_PENDING_SWINGS] = now;
            size++;
        }

        private boolean consume(long now) {
            discardExpired(now);
            if (size > 0) {
                lastConsumedTimestamp = timestamps[head];
                duplicateEchoesRemaining = MAX_DUPLICATE_SERVER_ECHOES;
                removeFirst();
                return true;
            }
            if (duplicateEchoesRemaining > 0 && isWithinWindow(now, lastConsumedTimestamp)) {
                duplicateEchoesRemaining--;
                return true;
            }
            duplicateEchoesRemaining = 0;
            return false;
        }

        private void discardExpired(long now) {
            while (size > 0) {
                if (isWithinWindow(now, timestamps[head])) {
                    return;
                }
                removeFirst();
            }
        }

        private boolean isWithinWindow(long now, long timestamp) {
            long elapsed = now - timestamp;
            return elapsed >= 0L && elapsed <= SERVER_ECHO_WINDOW_NANOS;
        }

        private void removeFirst() {
            head = (head + 1) % MAX_PENDING_SWINGS;
            size--;
        }
    }
}
