package concurrency;

public class RunnableExample {

    public static void main(String[] args) {

        Runnable counter = () -> {
            var id = Thread.currentThread().threadId();
            for (int i = 0; i != 10; i++) {
                System.out.printf("%s:%d ", id, i);
            }
        };

        new Thread(counter).start();

        System.out.println("\nLeaving Main Thread");
    }
}

