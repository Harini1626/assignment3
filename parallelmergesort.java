package hariniassignment3;
import java.util.Arrays;
import java.util.concurrent.*;

public class sorted {
    private static final int THREAD_COUNT = 4;
    private static final ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

    public static void parallelMergeSort(int[] array) throws InterruptedException, BrokenBarrierException {
        int length = array.length;
        int chunkSize = length / THREAD_COUNT;
        CyclicBarrier barrier = new CyclicBarrier(THREAD_COUNT + 1);

        // Step 1: Sort chunks in parallel
        for (int i = 0; i < THREAD_COUNT; i++) {
            int start = i * chunkSize;
            int end = (i == THREAD_COUNT - 1) ? length : start + chunkSize;
            executor.submit(() -> {
                Arrays.sort(array, start, end);
                try {
                    barrier.await(); // Wait for all threads to finish sorting
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        barrier.await(); // Main thread waits for sorting to complete

        // Step 2: Merge chunks iteratively
        int step = chunkSize;
        while (step < length) {
            for (int i = 0; i < length; i += 2 * step) {
                int mid = i + step;
                int end = Math.min(i + 2 * step, length);
                if (mid < end) {
                    merge(array, i, mid, end);
                }
            }
            step *= 2;
        }

        executor.shutdown();
    }

    private static void merge(int[] array, int left, int mid, int right) {
        int[] temp = new int[right - left];
        int i = left, j = mid, k = 0;

        while (i < mid && j < right) {
            temp[k++] = (array[i] <= array[j]) ? array[i++] : array[j++];
        }
        while (i < mid) temp[k++] = array[i++];
        while (j < right) temp[k++] = array[j++];

        System.arraycopy(temp, 0, array, left, temp.length);
    }

    public static void main(String[] args) throws InterruptedException, BrokenBarrierException {
    	 System.out.println("HARINI S");
    	 System.out.println("2117240070107");
    	int[] array = {9, 3, 7, 1, 6, 2, 8, 5};
        System.out.println("Original: " + Arrays.toString(array));

        parallelMergeSort(array);

        System.out.println("Sorted:   " + Arrays.toString(array));
    }
}
