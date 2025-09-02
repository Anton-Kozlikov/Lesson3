package edu.t1;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class MyThreadPool {
    private final LinkedList<Runnable> taskQueue;
    private final List<WorkerThread> workerThreads;
    private final Object lock = new Object();
    private volatile boolean isShutdown;
    private CountDownLatch latch = new CountDownLatch(0);

    public MyThreadPool (int capacity) {
        taskQueue = new LinkedList<>();
        workerThreads = new ArrayList<>();
        isShutdown = false;

        for (int i = 0; i < capacity; i++) {
            WorkerThread worker = new WorkerThread("Thread" + i, taskQueue);
            workerThreads.add(worker);
            System.out.println("Run Thread --> " + worker.getName());
            worker.start();
        }
    }

    public void execute (Runnable task) {
        try {
            if (isShutdown) {
                throw new IllegalStateException("POOL STOPPED!");
            } else {
                synchronized (lock) {
                    taskQueue.addLast(task);
                    System.out.println(Thread.currentThread().getName() + ": " + task + " added");
                    lock.notifyAll();
                }
                latch = new CountDownLatch((int) (latch.getCount() + 1));
            }
        } catch (IllegalStateException e) {
            Thread.currentThread().interrupt();
            System.out.println(e.getMessage());
        }
    }

    class WorkerThread extends Thread {
        private final LinkedList<Runnable> taskQueue;

        public WorkerThread (String name, LinkedList<Runnable> taskQueue) {
            super(name);
            this.taskQueue = taskQueue;
        }
        @Override
        public void run(){
            while (true) {
                Runnable task;
                try {
                    synchronized (lock) {
                        while (taskQueue.isEmpty() && !isShutdown) {
                            System.out.println(Thread.currentThread().getName() + ": wait task");
                            lock.wait();
                        }
                        task = taskQueue.removeFirst();
                        task.run();
                        latch.countDown();
                    }
                    if (isShutdown && taskQueue.isEmpty()) {
                        break; // завершаем поток,если пул остановлен
                    }
                    System.out.println(Thread.currentThread().getName() + "--> RUN task --> " + task);
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public void shutdown() {
        synchronized (taskQueue) {
            isShutdown = true;
            taskQueue.notifyAll(); // Уведомляем все рабочие потоки
        }

        for (WorkerThread worker : workerThreads) {
            worker.interrupt(); // Прерываем потоки
        }
    }

    public void awaitTermination() throws InterruptedException {
        latch.await();
    }
}