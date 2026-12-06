public class ManualPriorityQueue {

    private Incident[] queue;
    private int size;

    public ManualPriorityQueue(int capacity) {

        queue = new Incident[capacity];
        size = 0;
    }
