package GreedyAlgorithm;

import java.util.Collections;
import java.util.HashSet;
import java.util.PriorityQueue;

public class MakeAllOdd {

    public static int minOperations(int[] arr) {
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int x : arr) pq.add(x);

        HashSet<Integer> processed = new HashSet<>();
        int ops = 0;

        while (true) {
            int max = pq.peek();

            // if max is odd, check if all are odd
            if ((max & 1) == 1) break;

            // remove and process only if this value wasn't processed before
            pq.poll();
            if (!processed.contains(max)) {
                processed.add(max);
                ops++;
                pq.add(max / 2);
            }
        }
        return ops;
    }

    public static void main(String[] args) {
        int[] arr = {1, 2, 8, 8};
        System.out.println(minOperations(arr)); // 3
    }
}

