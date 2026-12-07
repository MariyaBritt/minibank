import java.util.ArrayList;
import java.util.List;

public class Account {

    private long balance;
    private final List<String> history = new ArrayList<>();

    public long getBalance() {
        return balance;
    }

    public List<String> getHistory() {
        return history;
    }

    // суммы везде в копейках, поэтому long, а не double
    public void deposit(long amount) {
        balance = balance + amount;
        history.add("DEPOSIT " + amount);
    }

    public void transferOut(long amount) {
        balance = balance - amount;
        history.add("TRANSFER_OUT " + amount);
    }

    public void transferIn(long amount) {
        balance = balance + amount;
        history.add("TRANSFER_IN " + amount);
    }
}
