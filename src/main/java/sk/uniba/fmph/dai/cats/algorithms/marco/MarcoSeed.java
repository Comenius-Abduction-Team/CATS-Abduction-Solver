package sk.uniba.fmph.dai.cats.algorithms.marco;

import java.util.*;

/** Tracks which subsets of {0..n-1} are still unexplored. */
final class SeedMap {
    private final int n;
    private final List<BitSet> mus = new ArrayList<>();            // clause: some var false
    private final List<BitSet> mssComplements = new ArrayList<>(); // clause: some var true
    private boolean exhausted = false;

    SeedMap(int n) { this.n = n; }

    void blockSupersetsOf(BitSet m) { mus.add((BitSet) m.clone()); }

    void blockSubsetsOf(BitSet mss) {
        BitSet c = new BitSet(n);
        c.set(0, n);
        c.andNot(mss);
        if (c.isEmpty()) exhausted = true; else mssComplements.add(c);
    }

    /** Returns an unexplored subset (preferring large ones), or null when everything is explored. */
    BitSet nextSeed() {
        if (exhausted) return null;
        int[] a = new int[n];
        Arrays.fill(a, -1);
        int[] r = solve(a);
        if (r == null) return null;
        BitSet seed = new BitSet(n);
        for (int i = 0; i < n; i++) if (r[i] == 1) seed.set(i);
        return seed;
    }

    private int[] solve(int[] a) {
        a = a.clone();
        if (!propagate(a)) return null;
        int v = -1;
        for (int i = 0; i < n; i++) if (a[i] == -1) { v = i; break; }
        if (v < 0) return a;
        for (int val : new int[]{1, 0}) {            // try "in the set" first -> large seeds
            int[] b = a.clone();
            b[v] = val;
            int[] r = solve(b);
            if (r != null) return r;
        }
        return null;
    }

    private boolean propagate(int[] a) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (BitSet m : mus) {
                int r = unit(m, a, 0);
                if (r == -2) return false;
                if (r >= 0) { a[r] = 0; changed = true; }
            }
            for (BitSet c : mssComplements) {
                int r = unit(c, a, 1);
                if (r == -2) return false;
                if (r >= 0) { a[r] = 1; changed = true; }
            }
        }
        return true;
    }

    /** Clause: at least one var in `vars` must equal `want`. -1 = nothing to do, -2 = conflict, >=0 = forced var. */
    private int unit(BitSet vars, int[] a, int want) {
        int free = -1, count = 0;
        for (int i = vars.nextSetBit(0); i >= 0; i = vars.nextSetBit(i + 1)) {
            if (a[i] == want) return -1;
            if (a[i] == -1) { count++; free = i; }
        }
        if (count == 0) return -2;
        return count == 1 ? free : -1;
    }
}