public class ManualPriorityQueue {

    private Incident[] queue;
    private int size;

    public ManualPriorityQueue(int capacity) {

        queue = new Incident[capacity];
        size = 0;
    }
     public boolean enqueue(Incident incident) {

        if (size == queue.length) {
            return false;
        }
  int position = size;

        while (position > 0 &&
               queue[position - 1].getPriority()
               > incident.getPriority()) {

            queue[position] = queue[position - 1];
            position--;
        }
          queue[position] = incident;
        size++;

        return true;
    }
 public Incident dequeue() {

        if (isEmpty()) {
            return null;
        }
