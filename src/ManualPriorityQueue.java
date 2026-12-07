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
  Incident highest = queue[0];

        for (int i = 0; i < size - 1; i++) {
            queue[i] = queue[i + 1];
        }

        queue[size - 1] = null;
        size--;

        return highest;
    }

    // View next incident
    public Incident peek() {

        if (isEmpty()) {
            return null;
        }

        return queue[0];
    }

    // Check if queue is empty
    public boolean isEmpty() {
        return size == 0;
    }

    // Get queue size
    public int getSize() {
        return size;
    }
}
