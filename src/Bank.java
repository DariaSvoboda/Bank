import java.util.Random;

class Account {
    private int balance = 0;
    private final Object lock = new Object();

    public void popolnenie(int summa) {
        synchronized (lock) {
            balance += summa;
            System.out.println("Пополнение: +" + summa + " руб. Баланс: " + balance + " руб.");
            lock.notifyAll();
        }
    }

    public void sniatie(int summa) throws InterruptedException {
        synchronized (lock) {
            System.out.println("Пытаемся снять " + summa + " руб");

            while (balance < summa) {
                System.out.println("Недостаточно средств. Ожидаем пополнения.");
                lock.wait();
            }

            balance -= summa;
            System.out.println("Снятие: -" + summa + " руб. Баланс: " + balance + " руб.");
        }
    }

    public int getBalance() {
        synchronized (lock) {
            return balance;
        }
    }
}

class PopolnenieThread extends Thread {
    private Account account;
    private Random random = new Random();

    public PopolnenieThread(Account account) {
        this.account = account;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                int amount = random.nextInt(100) + 1;
                account.popolnenie(amount);
                Thread.sleep(500);
            }
        } catch (InterruptedException e) {
            System.out.println("Поток пополнения остановлен");
        }
    }
}

public class Bank {
    public static void main(String[] args) {
        Account account = new Account();

        PopolnenieThread popolnenieThread = new PopolnenieThread(account);
        popolnenieThread.start();

        try {
            Thread.sleep(1000);

            int vivodsum = 250;
            account.sniatie(vivodsum);

            System.out.println("Окончательный баланс: " + account.getBalance() + " руб.");

            popolnenieThread.join();

        } catch (InterruptedException e) {
            System.out.println("Главный поток остановлен");
        }

    }
}