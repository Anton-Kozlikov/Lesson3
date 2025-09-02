package edu.t1;

public class Main {
    public static void main(String[] args) {
        MyThreadPool pool = new MyThreadPool(11);

        for (int i = 0; i < 11; i++) {
            pool.execute(new Task("Task" + i));
            if (i == 7) {
                try {
                    pool.awaitTermination();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        pool.shutdown();

        // Попробуем запустить новую задачу после остановки пула
        System.out.println("--------------------------");
        System.out.println("Trying to add a Task99");
        pool.execute(new Task("Task99"));
    }
}